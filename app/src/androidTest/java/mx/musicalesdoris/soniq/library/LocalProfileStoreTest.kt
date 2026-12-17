package mx.musicalesdoris.soniq.library

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.profile.ProfileAvatarEdit
import mx.musicalesdoris.soniq.library.sections.profile.ProfileAvatarState
import mx.musicalesdoris.soniq.library.sections.profile.limitProfileName
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerThemeID
import mx.musicalesdoris.soniq.themes.ThemeStore
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalProfileStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val app = AppContainer.from(context)

    @Test fun restoresSoniqAndTheLocalAvatarAfterAndroidRestart() = runBlocking<Unit> {
        val phase = InstrumentationRegistry.getArguments().getString("soniqThemeReboot")
        assumeTrue(phase == "write" || phase == "verify")
        val previousName = File(context.cacheDir, "stage53-profile-name.txt")
        val previousAvatar = File(context.cacheDir, "stage53-profile-avatar.png")
        val fixtureName = "Perfil de prueba 5.3"
        val fixtureColor = Color.rgb(28, 154, 139)
        if (phase == "write") {
            val before = app.profile.profile.first()
            previousName.writeText(before.name)
            val original = before.avatar
            if (original == null) previousAvatar.delete() else {
                previousAvatar.outputStream().use { original.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            val avatar = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
            try {
                avatar.eraseColor(fixtureColor)
                app.profile.saveAvatar(fixtureName, ProfileAvatarEdit.Replace(avatar))
                assertTrue(app.themes.select(PlayerThemeID.soniq))
                assertEquals(PlayerThemeID.soniq.id, app.preferences.selectedThemeID.first())
            } finally {
                avatar.recycle()
            }
        } else {
            try {
                assertEquals(PlayerThemeID.soniq, app.themes.selectedID.first())
                assertEquals(PlayerThemeID.soniq.id, app.preferences.selectedThemeID.first())
                val restored = app.profile.profile.first()
                assertEquals(fixtureName, restored.name)
                val avatar = requireNotNull(restored.avatar)
                assertEquals(512, avatar.width)
                assertEquals(512, avatar.height)
                val pixel = avatar.getPixel(256, 256)
                assertEquals(Color.green(fixtureColor).toDouble(), Color.green(pixel).toDouble(), 3.0)
                assertEquals(Color.blue(fixtureColor).toDouble(), Color.blue(pixel).toDouble(), 3.0)
                println("TH-01 después de reiniciar: SONIQ persistido y perfil con avatar privado 512 × 512 restaurado")
            } finally {
                val backup = if (previousAvatar.isFile) BitmapFactory.decodeFile(previousAvatar.path) else null
                if (previousName.isFile) {
                    val edit = backup?.let { ProfileAvatarEdit.Replace(it) } ?: ProfileAvatarEdit.Remove
                    app.profile.saveAvatar(previousName.readText(), edit)
                }
                backup?.recycle()
                previousName.delete()
                previousAvatar.delete()
            }
        }
    }

    @Test fun profilePreservesGraphemesAndARejectedNameDoesNotChangeTheSavedProfile() = runBlocking {
        val previous = app.profile.profile.first()
        val graphemes = listOf("e\u0301", "🇲🇽", "👩🏽‍🎨")
        val fullName = graphemes.joinToString("").repeat(20)
        assertEquals(fullName, limitProfileName(fullName + graphemes.first()))
        try {
            app.profile.saveName("  " + fullName + "más  ")
            val reopened = LocalProfileStore(context, app.preferences)
            assertEquals(fullName, reopened.profile.first().name)
            try {
                reopened.saveName(" \n ")
                fail("El perfil aceptó un nombre vacío")
            } catch (_: IllegalArgumentException) {
                assertEquals(fullName, reopened.profile.first().name)
            }
        } finally {
            app.profile.saveName(previous.name)
        }
    }

    @Test fun profileCropsRotatedPhotoAndSavesReplacesAndRemovesThePrivateSquare() = runBlocking {
        val originalProfile = app.profile.profile.first()
        val input = File.createTempFile("perfil-rotado-", ".jpg", context.cacheDir)
        val landscape = Bitmap.createBitmap(240, 120, Bitmap.Config.ARGB_8888)
        val paint = Paint()
        Canvas(landscape).apply {
            drawColor(Color.GREEN)
            paint.color = Color.RED
            drawRect(60f, 0f, 120f, 120f, paint)
            paint.color = Color.BLUE
            drawRect(120f, 0f, 180f, 120f, paint)
        }
        try {
            input.outputStream().use { landscape.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            ExifInterface(input.path).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }
            val square = app.profile.prepareAvatar(Uri.fromFile(input))
            assertEquals(512, square.width)
            assertEquals(512, square.height)
            assertTrue(Color.red(square.getPixel(100, 50)) > 200)
            assertTrue(Color.blue(square.getPixel(100, 460)) > 200)
            app.profile.saveAvatar("Recorte SONIQ", ProfileAvatarEdit.Replace(square))
            val firstFile = app.preferences.localProfile.first().avatar
            val reopened = LocalProfileStore(context, app.preferences)
            assertEquals("Recorte SONIQ", reopened.profile.first().name)
            assertEquals(512, requireNotNull(reopened.profile.first().avatar).height)

            square.eraseColor(Color.YELLOW)
            reopened.saveAvatar("Recorte SONIQ", ProfileAvatarEdit.Replace(square))
            val directory = File(context.filesDir, "profile")
            val currentFile = requireNotNull(app.preferences.localProfile.first().avatar)
            assertNotEquals(firstFile, currentFile)
            assertFalse(File(directory, requireNotNull(firstFile)).exists())
            assertTrue(Color.green(requireNotNull(reopened.profile.first().avatar).getPixel(30, 30)) > 200)
            reopened.saveAvatar("Recorte SONIQ", ProfileAvatarEdit.Remove)
            assertFalse(File(directory, currentFile).exists())
            assertNull(reopened.profile.first().avatar)
            assertTrue(input.exists())
        } finally {
            val edited = originalProfile.avatar?.let { ProfileAvatarEdit.Replace(it) } ?: ProfileAvatarEdit.Remove
            app.profile.saveAvatar(originalProfile.name, edited)
            landscape.recycle()
            input.delete()
        }
    }

    @Test fun coldPhotoEmitsResolvingThenReadyAndReusesTheDecodedBitmap() = runBlocking<Unit> {
        val before = app.profile.profile.first()
        val image = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        try {
            image.eraseColor(Color.MAGENTA)
            app.profile.saveAvatar("Avatar 6.1 B.1", ProfileAvatarEdit.Replace(image))
            val store = LocalProfileStore(context, app.preferences)
            val cold = store.profileState.take(2).toList()
            assertEquals(ProfileAvatarState.Resolving, cold.first().avatarState)
            val resolved = requireNotNull(cold.last().avatar)
            repeat(20) {
                val cached = store.profileState.first()
                assertSame(resolved, cached.avatar)
            }
            val filename = requireNotNull(app.preferences.localProfile.first().avatar)
            File(context.filesDir, "profile/$filename").writeText("archivo inválido de prueba")
            val invalid = LocalProfileStore(context, app.preferences).profileState.take(2).toList()
            assertEquals(ProfileAvatarState.Resolving, invalid.first().avatarState)
            assertEquals(ProfileAvatarState.Invalid, invalid.last().avatarState)
            app.profile.saveAvatar(before.name, ProfileAvatarEdit.Remove)
            assertEquals(ProfileAvatarState.Missing, store.profileState.first().avatarState)
        } finally {
            val edit = before.avatar?.let { ProfileAvatarEdit.Replace(it) } ?: ProfileAvatarEdit.Remove
            app.profile.saveAvatar(before.name, edit)
            image.recycle()
        }
    }

    @Test fun selectionDefaultsToSoniqAndRejectsIncompleteVariants() = runBlocking {
        val prior = app.preferences.selectedThemeID.first()
        val store = ThemeStore(app.preferences)
        try {
            app.preferences.selectTheme(PlayerThemeID.neon.id)
            assertEquals(PlayerThemeID.soniq, store.selectedID.first())
            assertFalse(store.select(PlayerThemeID.neon))
            assertFalse(store.select(PlayerThemeID.aurora))
            assertEquals(PlayerThemeID.neon.id, app.preferences.selectedThemeID.first())
            assertTrue(store.select(PlayerThemeID.soniq))
            assertEquals(PlayerThemeID.soniq.id, app.preferences.selectedThemeID.first())
            assertEquals(PlayerThemeID.soniq, ThemeStore(app.preferences).selectedTheme.first().id)
            val theme = store.selectedTheme.first()
            assertTrue(LibraryComponent.entries.all { store.variant(it, theme) == ComponentVariantID.soniq })
        } finally {
            app.preferences.selectTheme(prior ?: PlayerThemeID.soniq.id)
        }
    }
}
