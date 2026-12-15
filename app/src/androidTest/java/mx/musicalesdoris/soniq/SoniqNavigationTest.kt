package mx.musicalesdoris.soniq

import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import mx.musicalesdoris.soniq.platform.AppContainer
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SoniqNavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val automation = instrumentation.uiAutomation

    @Test fun opensSevenSectionsAndReturnsFromDetailsWithTheSameMiniPlayer() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val library = AppContainer.from(instrumentation.targetContext).library
        val fixture = library.snapshot().single { it.title == "Horizonte FLAC" }
        val list = requireNotNull(library.createPlaylist("Biblioteca de navegación", "", null))
        try {
            assertTrue(library.addSongs(list, listOf(fixture.id)))
            ActivityScenario.launch(MainActivity::class.java).use {
                await("Colección completa")
                val initialMini = miniPlayerBounds()
                openTab("Favoritos", "Tus canciones")
                openTab("Listas", "Tus listas")
                click("Biblioteca de navegación")
                await("Canciones de la lista")
                click("Listas")
                openTab("Álbumes", "Tus álbumes")
                click(requireNotNull(fixture.albumTitle))
                await("Canciones del álbum")
                click("Álbumes")
                openTab("Artistas", "Tus artistas")
                click(requireNotNull(fixture.artistName))
                await("Álbumes del artista")
                click(requireNotNull(fixture.albumTitle))
                await("Canciones del álbum")
                click("Artistas")
                await("Álbumes del artista")
                click("Artistas")
                openTab("Géneros", "Tus géneros")
                click(requireNotNull(fixture.genreName))
                await("Canciones del género")
                click("Géneros")
                openTab("Carpetas", "Tus carpetas")
                click(requireNotNull(fixture.sourceFolder).label)
                await("Canciones de la carpeta")
                val mini = miniPlayerBounds()
                val contentTop = Rect().also(await("Canciones de la carpeta")::getBoundsInScreen).top
                val songOptions = "Opciones de " + fixture.title
                if (automation.rootInActiveWindow?.let { search(it) { node -> node.matches(songOptions) } } == null) {
                    val x = mini.centerX()
                    val y = mini.top - 40
                    input("swipe $x $y $x $contentTop 430")
                }
                val lastRow = Rect().also { await(songOptions).getBoundsInScreen(it) }
                assertTrue(lastRow.bottom < mini.top)
                assertTrue(initialMini == miniPlayerBounds())
                click("Carpetas")
                await("Tus carpetas")
            }
        } finally {
            library.deletePlaylist(list)
        }
    }

    private fun openTab(label: String, heading: String) {
        repeat(4) {
            val bar = waitFor { it.className == "android.widget.HorizontalScrollView" }
            val bounds = Rect().also(bar::getBoundsInScreen)
            val tab = search(bar) { it.matches(label) }
            val tabBounds = Rect().also { rect -> tab?.getBoundsInScreen(rect) }
            val inset = bounds.width() / 7
            if (tab == null || tabBounds.centerX() > bounds.right - inset / 2) {
                val left = bounds.left + inset
                val right = bounds.right - inset
                val y = bounds.centerY()
                input("swipe $right $y $left $y 450")
            } else {
                input("tap ${tabBounds.centerX()} ${tabBounds.centerY()}")
            }
            val settle = SystemClock.uptimeMillis() + 1_500
            while (SystemClock.uptimeMillis() < settle) {
                val root = automation.rootInActiveWindow
                if (root != null && search(root) { it.matches(heading) } != null) return
                SystemClock.sleep(120)
            }
        }
        await(heading)
    }

    private fun input(command: String) {
        val descriptor = automation.executeShellCommand("input $command")
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
        SystemClock.sleep(170)
    }

    private fun miniPlayerBounds() = Rect().also(await("Abrir reproductor")::getBoundsInScreen)
    private fun await(label: String) = waitFor(label) { it.matches(label) }
    private fun click(label: String) = click(await(label))

    private fun click(node: AccessibilityNodeInfo) {
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        val bounds = Rect().also((target ?: node)::getBoundsInScreen)
        assertTrue("El control no tiene superficie táctil", !bounds.isEmpty)
        input("tap ${bounds.centerX()} ${bounds.centerY()}")
    }

    private fun AccessibilityNodeInfo.matches(label: String) =
        label == text?.toString() || label == contentDescription?.toString()

    private fun waitFor(label: String = "barra horizontal", predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val end = SystemClock.uptimeMillis() + 8_000
        while (SystemClock.uptimeMillis() < end) {
            automation.rootInActiveWindow?.let { search(it, predicate) }?.let { return it }
            SystemClock.sleep(60)
        }
        error("Elemento ausente: $label")
    }

    private fun search(node: AccessibilityNodeInfo, predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        if (node.isVisibleToUser && predicate(node)) return node
        for (index in 0 until node.childCount) {
            node.getChild(index)?.let { search(it, predicate) }?.let { return it }
        }
        return null
    }
}
