package mx.musicalesdoris.soniq.library.sections.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.icu.text.BreakIterator
import android.net.Uri
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.media.ProfilePhotoAccess
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences

internal data class LocalProfile(val name: String = "Mi perfil", val avatarState: ProfileAvatarState = ProfileAvatarState.Missing) {
    val avatar: Bitmap? get() = (avatarState as? ProfileAvatarState.Ready)?.bitmap
}

internal sealed interface ProfileAvatarState {
    data object Resolving : ProfileAvatarState
    data object Missing : ProfileAvatarState
    data object Invalid : ProfileAvatarState
    data class Ready(val bitmap: Bitmap) : ProfileAvatarState
}

internal sealed interface ProfileAvatarEdit {
    data object Keep : ProfileAvatarEdit
    data object Remove : ProfileAvatarEdit
    data class Replace(val square: Bitmap) : ProfileAvatarEdit
}

internal class LocalProfileStore(context: Context, private val preferences: SoniqPreferences) {
    private val directory = File(context.filesDir, "profile")
    private val photos = ProfilePhotoAccess(context.contentResolver)
    private val mutations = Mutex()

    private var decodedAvatar: Pair<String, ProfileAvatarState>? = null

    val profileState = preferences.localProfile.transform { saved ->
        val name = saved.name ?: LocalProfile().name
        val filename = saved.avatar
        val state = mutations.withLock {
            if (filename == null) {
                decodedAvatar = null
                ProfileAvatarState.Missing
            } else {
                decodedAvatar?.takeIf { it.first == filename }?.second ?: run {
                    emit(LocalProfile(name, ProfileAvatarState.Resolving))
                    val decoded = avatarFile(filename)?.let { BitmapFactory.decodeFile(it.path) }
                    val resolved = decoded?.let(ProfileAvatarState::Ready) ?: ProfileAvatarState.Invalid
                    decodedAvatar = filename to resolved
                    resolved
                }
            }
        }
        emit(LocalProfile(name, state))
    }.flowOn(Dispatchers.IO)

    val profile = profileState.filter { it.avatarState != ProfileAvatarState.Resolving }

    suspend fun prepareAvatar(uri: Uri): Bitmap = photos.square(uri)

    suspend fun saveName(name: String) = save(name, ProfileAvatarEdit.Keep)

    suspend fun saveAvatar(name: String, avatar: ProfileAvatarEdit) = save(name, avatar)

    private suspend fun save(name: String, avatar: ProfileAvatarEdit) {
        val cleaned = limitProfileName(name.trim()).takeIf(String::isNotBlank)
            ?: throw IllegalArgumentException("Nombre vacío")
        mutations.withLock {
            // DataStore publishes both references only after the new JPEG is complete.
            withContext(Dispatchers.IO + NonCancellable) {
                val staged = (avatar as? ProfileAvatarEdit.Replace)?.let { writeAvatar(it.square) }
                val previous = try {
                    preferences.saveLocalProfile(cleaned, avatar != ProfileAvatarEdit.Keep, staged)
                } catch (error: Exception) {
                    staged?.let(::avatarFile)?.delete()
                    throw error
                }
                if (avatar != ProfileAvatarEdit.Keep) {
                    decodedAvatar = null
                    previous?.let(::avatarFile)?.delete()
                }
            }
        }
    }

    private fun writeAvatar(square: Bitmap): String {
        require(square.width == ProfilePhotoAccess.edge && square.height == ProfilePhotoAccess.edge)
        if (!directory.isDirectory && !directory.mkdirs()) throw IOException("No se pudo abrir la carpeta del perfil")
        val name = "${UUID.randomUUID()}.jpg"
        val file = AtomicFile(File(directory, name))
        val stream = file.startWrite()
        try {
            if (!square.compress(Bitmap.CompressFormat.JPEG, 85, stream)) throw IOException("No se pudo guardar la foto")
            file.finishWrite(stream)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
        return name
    }

    private fun avatarFile(name: String): File? = name.takeIf(avatarFilename::matches)?.let { File(directory, it) }

    companion object {
        private val avatarFilename = Regex("[0-9a-f-]{36}\\.jpg")
    }
}

internal fun limitProfileName(value: String): String {
    val characters = BreakIterator.getCharacterInstance(Locale.ROOT).apply { setText(value) }
    repeat(60) { if (characters.next() == BreakIterator.DONE) return value }
    return value.substring(0, characters.current())
}
