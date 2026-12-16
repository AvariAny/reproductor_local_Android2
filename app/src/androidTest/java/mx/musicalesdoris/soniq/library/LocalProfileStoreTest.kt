package mx.musicalesdoris.soniq.library

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.profile.ProfileAvatarEdit
import mx.musicalesdoris.soniq.library.sections.profile.limitProfileName
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerThemeID
import mx.musicalesdoris.soniq.themes.ThemeStore
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalProfileStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val app = AppContainer.from(context)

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
