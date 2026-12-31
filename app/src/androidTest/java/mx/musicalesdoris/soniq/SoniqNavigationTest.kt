package mx.musicalesdoris.soniq

import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import android.graphics.RectF
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.annotation.OptIn
import androidx.core.os.BundleCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.profile.ProfileAvatarEdit
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.player.audio.AudioPlayerService
import mx.musicalesdoris.soniq.player.audio.NowPlayingController
import mx.musicalesdoris.soniq.themes.PlayerThemeID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SoniqNavigationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val automation = instrumentation.uiAutomation

    @Before fun prepareUiFixture() = runBlocking {
        val arguments = InstrumentationRegistry.getArguments()
        if (arguments.getString("soniqPlayback") == "true" || arguments.getString("soniqTree") == "true") {
            prepareSoniqUiFixture()
        }
    }

    @Test
    @OptIn(UnstableApi::class)
    fun operationalThemesPreserveActiveSessionAndOpenLyrics() = runBlocking<Unit> {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(args.getString("soniqPlayback") == "true")
        val context = instrumentation.targetContext
        val app = AppContainer.from(context)
        val savedTheme = app.preferences.selectedThemeID.first()
        val savedProfile = app.preferences.localProfile.first()
        val before = app.library.snapshot()
        val track = args.getString("soniqStage9Track") ?: "Tono MP3 SONIQ"
        val tone = before.single { it.title == track }
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java)))
            .buildAsync()
        val controller = future.get(15, TimeUnit.SECONDS)

        suspend fun verifyTrack(playing: Boolean): Long = withContext(Dispatchers.Main) {
            assertEquals(tone.id, controller.currentMediaItem?.mediaId)
            assertEquals(playing, controller.isPlaying)
            controller.currentPosition
        }
        suspend fun queueState() = withContext(Dispatchers.Main) {
            val extras = controller.sessionExtras
            extras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.toList() to extras.getString(NowPlayingController.CONTEXT)
        }
        suspend fun choose(name: String, id: PlayerThemeID) {
            click("Configuración")
            click("Perfil")
            click(waitFor("Temas") { it.text?.toString()?.startsWith("Temas") == true }, preferSemantic = true)
            await("Elige un tema")
            click(await(name), preferSemantic = true)
            waitFor("Tema seleccionado: $name") { node ->
                (node.isSelected || node.isCheckable && node.isChecked) &&
                    search(node) { it.matches(name) } != null
            }
            assertEquals(id.id, app.preferences.selectedThemeID.first())
            assertEquals(id, app.themes.selectedID.first())
            click("Cerrar")
            click("Volver a la biblioteca")
        }
        fun capture(name: String) {
            if (args.getString("soniqEvidence") != "true") return
            instrumentation.waitForIdleSync()
            val screenshot = requireNotNull(automation.takeScreenshot())
            try {
                File(context.cacheDir, name).outputStream().use { screenshot.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                screenshot.recycle()
            }
        }
        try {
            app.themes.select(PlayerThemeID.soniq)
            withSoniqActivity {
                awaitFullCollection()
                val result = withContext(Dispatchers.Main) {
                    controller.sendCustomCommand(NowPlayingController.selectCommand, Bundle().apply {
                        putString(NowPlayingController.SONG_ID, tone.id)
                    })
                }
                assertEquals(SessionResult.RESULT_SUCCESS, result.get(10, TimeUnit.SECONDS).resultCode)
                assertTrue(withTimeoutOrNull(8_000) {
                    while (!withContext(Dispatchers.Main) { controller.isPlaying && controller.currentMediaItem?.mediaId == tone.id }) delay(40)
                    true
                } == true)
                val queue = queueState()
                assertTrue(queue.first?.contains(tone.id) == true)
                capture("stage9-soniq-library.png")
                for ((name, id) in listOf("Neón" to PlayerThemeID.neon, "Aurora" to PlayerThemeID.aurora)) {
                    val origin = verifyTrack(true)
                    val started = SystemClock.elapsedRealtime()
                    choose(name, id)
                    await("Tus canciones")
                    val position = verifyTrack(true)
                    val elapsed = SystemClock.elapsedRealtime() - started
                    assertTrue("Posición continua en $name: ${position - origin} ms en $elapsed ms",
                        position >= origin && kotlin.math.abs(position - origin - elapsed) < 1_500)
                    assertEquals(queue, queueState())
                    assertEquals(before, app.library.snapshot())
                    assertEquals(savedProfile, app.preferences.localProfile.first())
                    capture("stage9-${id.id}-library.png")
                    click(awaitMiniPlayer(), preferSemantic = true)
                    await("Cerrar reproductor")
                    capture("stage9-${id.id}-player.png")
                    val entry = if (args.getString("soniqStage9HasLyrics") == "true") "Letras sincronizadas" else context.getString(R.string.lyrics_add_lrc)
                    clickInScrollableCollection(entry)
                    val lyricLabel = args.getString("soniqStage9Lyric")
                    await(context.getString(R.string.lyrics_title))
                    if (lyricLabel != null) await(lyricLabel)
                    capture("stage9-${id.id}-lyrics.png")
                    click("Cerrar")
                    input("keyevent KEYCODE_BACK")
                    await("Tus canciones")
                    assertEquals(queue, queueState())
                    println("TH-01 $name · ${origin}→${position} ms · cola ${queue.first}")
                }
                val pausedAt = 2_000L
                withContext(Dispatchers.Main) {
                    controller.pause()
                    controller.seekTo(pausedAt)
                }
                assertTrue(withTimeoutOrNull(5_000) {
                    while (!withContext(Dispatchers.Main) {
                            !controller.isPlaying && !controller.playWhenReady && controller.currentPosition == pausedAt
                        }) delay(40)
                    true
                } == true)
                choose("SONIQ", PlayerThemeID.soniq)
                assertEquals(pausedAt, verifyTrack(false))
                assertEquals(queue, queueState())
                assertEquals(before, app.library.snapshot())
                println("TH-01 pausa conservada en $pausedAt ms al volver a SONIQ")
            }
        } finally {
            withContext(Dispatchers.Main) {
                controller.pause()
                MediaController.releaseFuture(future)
            }
            app.preferences.selectTheme(savedTheme ?: PlayerThemeID.soniq.id)
        }
    }

    @Test fun alternateThemesUseTheSameLibraryAndAllSevenSections() = runBlocking<Unit> {
        val args = InstrumentationRegistry.getArguments()
        val title = args.getString("soniqStage9Track")
        assumeTrue(title != null)
        val context = instrumentation.targetContext
        val app = AppContainer.from(context)
        val savedTheme = app.preferences.selectedThemeID.first()
        val catalog = LibraryQueries(app.library.snapshot())
        val track = catalog.songs.single { it.title == title }
        val album = catalog.albums.first { it.artist != null }
        val artist = requireNotNull(album.artist)
        val genre = catalog.genres.first { it.songs.any { song -> song.id in album.songs.map(Song::id) } }
        val folder = catalog.folders.first { group -> group.songs.any { it.id == track.id } }
        val playlistName = "SONIQ Etapa 9 navegación"
        val playlistId = requireNotNull(app.library.createPlaylist(playlistName, "", null))
        try {
            assertTrue(app.library.addSongs(playlistId, listOf(track.id)))
            for (theme in listOf(PlayerThemeID.neon, PlayerThemeID.aurora)) {
                app.themes.select(theme)
                withSoniqActivity {
                    await("Tus canciones")
                    awaitMiniPlayer()
                    if (theme == PlayerThemeID.neon && !track.isFavorite) {
                        clickInScrollableCollection("Opciones de ${track.title}")
                        click(context.getString(R.string.add_favorite))
                    }
                    openTab("Favoritos", "Tus favoritos")
                    inScrollableCollection(track.title)
                    openTab("Listas", "Tus listas")
                    clickInScrollableCollection(playlistName)
                    await("Agregar canciones")
                    inScrollableCollection(track.title)
                    input("keyevent KEYCODE_BACK")
                    openTab("Álbumes", "Tus álbumes")
                    clickInScrollableCollection(album.title)
                    await("Canciones del álbum")
                    input("keyevent KEYCODE_BACK")
                    openTab("Artistas", "Tus artistas")
                    clickInScrollableCollection(artist)
                    await("Álbumes")
                    input("keyevent KEYCODE_BACK")
                    openTab("Géneros", "Tus géneros")
                    clickInScrollableCollection(genre.name)
                    await("Canciones del género")
                    input("keyevent KEYCODE_BACK")
                    openTab("Carpetas", "Tus carpetas")
                    clickInScrollableCollection(folder.source.label)
                    await("Canciones de la carpeta")
                    awaitMiniPlayer()
                }
                assertTrue(app.library.snapshot().single { it.id == track.id }.isFavorite)
                assertEquals(listOf(track.id), app.library.playlists.first().single { it.id == playlistId }.songIDs)
            }
        } finally {
            if (app.library.snapshot().single { it.id == track.id }.isFavorite != track.isFavorite) {
                app.library.toggleFavorite(track.id)
            }
            app.library.deletePlaylist(playlistId)
            app.preferences.selectTheme(savedTheme ?: PlayerThemeID.soniq.id)
        }
    }

    @Test
    @OptIn(UnstableApi::class)
    fun profileThemesAndEqualizerKeepTheActiveSessionAndMiniPlayer() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val context = instrumentation.targetContext
        val library = AppContainer.from(context).library
        val tone = library.snapshot().single { it.title == "Tono MP3 SONIQ" }
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java)))
            .buildAsync()
        val controller = future.get(15, TimeUnit.SECONDS)
        try {
            withSoniqActivity {
                awaitFullCollection()
                val result = withContext(Dispatchers.Main) {
                    controller.sendCustomCommand(NowPlayingController.selectCommand, Bundle().apply {
                        putString(NowPlayingController.SONG_ID, tone.id)
                    })
                }
                assertEquals(SessionResult.RESULT_SUCCESS, result.get(10, TimeUnit.SECONDS).resultCode)
                val queue = withContext(Dispatchers.Main) {
                    controller.sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.toList()
                }
                suspend fun verifySession() {
                    assertTrue(withTimeoutOrNull(8_000) {
                        while (!withContext(Dispatchers.Main) {
                                controller.currentMediaItem?.mediaId == tone.id && controller.isPlaying &&
                                    controller.sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS) == queue
                            }) delay(40)
                        true
                    } == true)
                }
                verifySession()
                val mini = miniPlayerBounds()
                click("Configuración")
                click("Perfil")
                await("Tu espacio")
                assertEquals(mini, miniPlayerBounds())
                verifySession()
                click(waitFor("Temas") { it.text?.toString()?.startsWith("Temas") == true })
                await("Elige un tema")
                verifySession()
                click(await("Cerrar"), preferSemantic = true)
                await("Tu espacio")
                assertEquals(mini, miniPlayerBounds())
                verifySession()
                click("Volver a la biblioteca")
                click("Configuración")
                click("Ecualizador")
                await("Los controles de audio estarán disponibles en una próxima versión.")
                verifySession()
                click("Cerrar")
                awaitFullCollection()
                println("PR-02 · perfil, selector y ecualizador preservaron la pista activa, el orden y el minirreproductor")
            }
        } finally {
            withContext(Dispatchers.Main) {
                controller.pause()
                MediaController.releaseFuture(future)
            }
        }
    }

    @Test fun opensSevenSectionsAndReturnsFromDetailsWithTheSameMiniPlayer() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val library = AppContainer.from(instrumentation.targetContext).library
        val snapshot = LibraryQueries(library.snapshot())
        val fixture = snapshot.songs.single { it.title == "Horizonte FLAC" }
        // A recovered single document may have no verifiable parent, unlike a track from the SAF tree.
        val navigableFolders = snapshot.folders.filter { folder -> folder.songs.any(Song::isAvailable) }
        val folder = requireNotNull(navigableFolders.firstOrNull { it.source.label == "SONIQ-51" }
            ?: navigableFolders.firstOrNull()) { "El entorno necesita una carpeta con pistas disponibles" }
        val folderSong = folder.songs.last(Song::isAvailable)
        val list = requireNotNull(library.createPlaylist("Biblioteca de navegación", "", null))
        try {
            assertTrue(library.addSongs(list, listOf(fixture.id)))
            withSoniqActivity {
                awaitFullCollection()
                val initialMini = miniPlayerBounds()
                openTab("Favoritos", "Tus canciones")
                openTab("Listas", "Tus listas")
                click("Biblioteca de navegación")
                await("Canciones de la lista")
                click("Listas")
                openTab("Álbumes", "Tus álbumes")
                clickInScrollableCollection(requireNotNull(fixture.albumTitle))
                inScrollableCollection("Canciones del álbum")
                click("Álbumes")
                openTab("Artistas", "Tus artistas")
                click(requireNotNull(fixture.artistName))
                await("Álbumes del artista")
                clickInScrollableCollection(requireNotNull(fixture.albumTitle))
                inScrollableCollection("Canciones del álbum")
                click("Artistas")
                await("Álbumes del artista")
                click("Artistas")
                openTab("Géneros", "Tus géneros")
                click(requireNotNull(fixture.genreName))
                await("Canciones del género")
                click("Géneros")
                openTab("Carpetas", "Tus carpetas")
                val folderLabel = folder.source.label
                clickInScrollableCollection(folderLabel)
                await("Canciones de la carpeta")
                val mini = miniPlayerBounds()
                val contentTop = Rect().also(await("Canciones de la carpeta")::getBoundsInScreen).top
                val songOptions = "Opciones de " + folderSong.title
                if (SoniqUiEvidence.appRoot()?.let { search(it) { node -> node.matches(songOptions) } } == null) {
                    val x = mini.centerX()
                    val y = mini.top - 40
                    input("swipe $x $y $x $contentTop 430")
                }
                val lastRow = Rect().also { await(songOptions).getBoundsInScreen(it) }
                assertTrue(lastRow.bottom < mini.top)
                assertTrue(initialMini == miniPlayerBounds())
                click("Carpetas")
                // Returning keeps the scroll position of the folder list.
                await(folderLabel)
            }
        } finally {
            library.deletePlaylist(list)
        }
    }

    @Test
    @OptIn(UnstableApi::class)
    fun genreAndFolderTransportAndRowsUseTheSameOrder() = runBlocking<Unit> {
        val arguments = InstrumentationRegistry.getArguments()
        assumeTrue("Requires the isolated SAF tree", arguments.getString("soniqTree") == "true")
        val context = instrumentation.targetContext
        val catalog = LibraryQueries(AppContainer.from(context).library.songs.first())
        val folder = catalog.folders.single { it.source.label == "SONIQ-51" }
        val genre = catalog.genres.single { it.name == "Electrónica" }
        val collections = listOf(
            Triple("Géneros", genre.name, genre.songs),
            Triple("Carpetas", folder.source.label, folder.songs)
        )
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java)))
            .buildAsync()
        val controller = future.get(15, TimeUnit.SECONDS)
        suspend fun assertQueue(title: String, ordered: List<Song>, current: String?, shuffled: Boolean, control: String) {
            val ids = ordered.filter(Song::isAvailable).map(Song::id)
            var actual = ""
            val observed = withTimeoutOrNull(8_000) {
                while (!withContext(Dispatchers.Main) {
                        val extras = controller.sessionExtras
                        val selected = controller.currentMediaItem?.mediaId
                        val contextTitle = extras.getString(NowPlayingController.CONTEXT)
                        val queue = extras.getStringArrayList(NowPlayingController.QUEUE_IDS)
                        val shuffle = controller.shuffleModeEnabled
                        actual = "$contextTitle · ${queue?.take(6)} (${queue?.size} IDs) · pista $selected · aleatorio $shuffle"
                        val correctOrder = if (shuffled) queue?.size == ids.size && queue.toSet() == ids.toSet() else queue == ids
                        contextTitle == title && correctOrder && shuffle == shuffled &&
                            (if (current != null) selected == current else selected == queue?.firstOrNull())
                    }) delay(40)
                true
            }
            assertTrue("NV-02 $control · esperado $title, $ids, pista $current, aleatorio $shuffled · observado $actual",
                observed == true)
            println("NV-02 $control · $actual")
            withContext(Dispatchers.Main) { controller.pause() }
        }
        try {
            withSoniqActivity {
                awaitFullCollection()
                awaitMiniPlayer()
                for ((section, title, songs) in collections) {
                    val sectionHeading = if (section == "Géneros") "Tus géneros" else "Tus carpetas"
                    openTab(section, sectionHeading)
                    clickInScrollableCollection(title)
                    await("Ordenar del más antiguo al más reciente")
                    for (newest in listOf(true, false)) {
                        if (!newest) {
                            click(await("Ordenar del más antiguo al más reciente"), preferSemantic = true)
                            await("Ordenar del más reciente al más antiguo")
                        }
                        val visibleOrder = if (newest) songs.sortedByDescending(Song::importedAt) else songs.sortedBy(Song::importedAt)
                        val eligible = visibleOrder.filter(Song::isAvailable)
                        assertTrue("El fixture debe distinguir las dos direcciones", eligible.size > 1)
                        tapVisibleLabel("Reproducir")
                        assertQueue(title, visibleOrder, eligible.first().id, false, "botón")
                        tapVisibleLabel("Aleatorio")
                        assertQueue(title, visibleOrder, null, true, "botón aleatorio")
                        val row = eligible.first { candidate -> songs.count { it.title == candidate.title } == 1 }
                        tapVisibleLabel(row.title)
                        assertQueue(title, visibleOrder, row.id, false, "fila")
                    }
                    click(section)
                    await(sectionHeading)
                }
            }
        } finally {
            withContext(Dispatchers.Main) { MediaController.releaseFuture(future) }
        }
    }

    @Test fun mainHeaderKeepsItsBoundsAcrossSectionsAndLongPlaylistDetail() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val library = AppContainer.from(instrumentation.targetContext).library
        val title = "Lista con un título largo para la cabecera de SONIQ Android"
        val playlist = requireNotNull(library.createPlaylist(title, "", null))
        try {
            withSoniqActivity {
                awaitFullCollection()
                val expected = Rect().also(await("Configuración")::getBoundsInScreen)
                fun verify(label: String) {
                    val bounds = Rect().also(await(label)::getBoundsInScreen)
                    assertEquals("Geometría de cabecera en $label", expected, bounds)
                    println("HEADER-511 $label $bounds")
                }
                for ((tab, heading) in listOf(
                    "Favoritos" to "Tus canciones", "Listas" to "Tus listas",
                    "Álbumes" to "Tus álbumes", "Artistas" to "Tus artistas",
                    "Géneros" to "Tus géneros", "Carpetas" to "Tus carpetas"
                )) {
                    openTab(tab, heading)
                    verify("Configuración")
                    if (tab == "Listas") {
                        clickInScrollableCollection(title)
                        verify("Opciones de la lista")
                        click("Listas")
                        await(heading)
                        verify("Configuración")
                    }
                }
            }
        } finally {
            library.deletePlaylist(playlist)
        }
    }

    @Test fun headerAndTabFollowTheVisiblePageBeforeTheFingerLifts() = runBlocking<Unit> {
        withSoniqActivity { scenario ->
            awaitFullCollection()
            val settings = boundsOf(await("Configuración"))
            val page = boundsOf(tagged(SoniqUiTags.LIBRARY_PAGER))
            val y = page.top + page.height() * 2 / 3
            fun header(label: String) = waitFor("Cabecera $label durante el arrastre") {
                it.matches(label) && boundsOf(it).centerY() in settings.top..settings.bottom
            }
            fun selected(label: String) = waitFor("Pestaña seleccionada $label durante el arrastre") {
                it.isSelected && (it.matches(label) || search(it) { child -> child.matches(label) } != null)
            }

            header("Canciones")
            holdTouch(scenario, page.right - page.width() / 8, y) { move ->
                move(page.left + page.width() / 5, y)
                await("Tus canciones")
                header("Favoritos")
                selected("Favoritos")
                val nearMidpoint = page.right - page.width() / 8 - page.width() * 53 / 100
                move(nearMidpoint, y)
                header("Favoritos")
                selected("Favoritos")
                move(page.right - page.width() / 7, y)
                header("Canciones")
                selected("Canciones")
            }
            awaitFullCollection()
            header("Canciones")
            selected("Canciones")
            assertEquals(settings, boundsOf(await("Configuración")))
        }
    }

    @Test fun fullPlayerFollowsTheHeldFingerWhileMiniPlayerStaysAnchored() = runBlocking<Unit> {
        withSoniqActivity { scenario ->
            awaitFullCollection()
            val mini = miniPlayerBounds()
            val x = mini.centerX()
            val startY = mini.centerY()
            val travel = mini.height()
            holdTouch(scenario, x, startY) { move ->
                move(x, startY - travel)
                assertEquals("El minirreproductor debe seguir anclado durante el gesto", mini, miniPlayerBounds())
                val firstEdge = requireNotNull(playerHandleTop(startY - travel * 2, mini.bottom + travel)) {
                    "La superficie del reproductor debe aparecer al sostener el arrastre"
                }
                move(x, startY - travel * 2)
                val secondEdge = requireNotNull(playerHandleTop(startY - travel * 3, firstEdge)) {
                    "La superficie del reproductor debe subir cuando avanza el dedo"
                }
                assertEquals("El borde de la superficie debe seguir al dedo ($firstEdge → $secondEdge)",
                    travel.toFloat(), (firstEdge - secondEdge).toFloat(), 4f)
            }
            assertTrue("La superficie debe regresar al borde inferior al cancelar", withTimeoutOrNull(4_000) {
                while (playerHandleTop(startY - travel * 3, mini.bottom + travel) != null) delay(60)
                true
            } == true)
            assertEquals(mini, miniPlayerBounds())
            click(awaitMiniPlayer())
            tagged(SoniqUiTags.PLAYER_ARTWORK)
            input("keyevent 4")
            assertEquals(mini, miniPlayerBounds())
        }
    }

    private fun holdTouch(
        scenario: ActivityScenario<MainActivity>, startX: Int, startY: Int,
        actions: (move: (Int, Int) -> Unit) -> Unit
    ) {
        lateinit var activity: MainActivity
        scenario.onActivity { activity = it }
        val downTime = SystemClock.uptimeMillis()
        fun inject(action: Int, x: Int, y: Int) {
            val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x.toFloat(), y.toFloat(), 0)
            try {
                event.source = InputDevice.SOURCE_TOUCHSCREEN
                instrumentation.runOnMainSync { activity.dispatchTouchEvent(event) }
            } finally {
                event.recycle()
            }
        }
        var x = startX
        var y = startY
        inject(MotionEvent.ACTION_DOWN, x, y)
        try {
            actions { targetX, targetY ->
                val steps = 12
                val fromX = x
                val fromY = y
                for (step in 1..steps) {
                    x = fromX + (targetX - fromX) * step / steps
                    y = fromY + (targetY - fromY) * step / steps
                    inject(MotionEvent.ACTION_MOVE, x, y)
                    SystemClock.sleep(24)
                }
                // Give the device time to render the final pointer position before sampling the frame.
                SystemClock.sleep(100)
            }
        } finally {
            inject(MotionEvent.ACTION_CANCEL, x, y)
        }
    }

    private fun playerHandleTop(fromY: Int, untilY: Int): Int? {
        val image = requireNotNull(automation.takeScreenshot())
        try {
            val center = image.width / 2
            val halfSample = image.width / 35
            val handle = Color.rgb(164, 180, 194)
            return (fromY.coerceAtLeast(0) until untilY.coerceAtMost(image.height) - 2).firstOrNull { y ->
                (y..y + 2).all { row ->
                    image.getPixel(center - halfSample, row) == handle &&
                        image.getPixel(center, row) == handle && image.getPixel(center + halfSample, row) == handle
                }
            }
        } finally {
            image.recycle()
        }
    }

    @Test fun pagerKeepsTheMiniPlayerAndSynchronizesButtonsAcrossTenRoundTrips() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        withSoniqActivity {
            val songsHeadingLeft = boundsOf(awaitFullCollection()).left
            fun awaitSettledSongs() = waitFor("Canciones asentada horizontalmente") {
                SoniqUiEvidence.hasTag(it, SoniqUiTags.FULL_COLLECTION) && boundsOf(it).left == songsHeadingLeft
            }
            val initialMini = miniPlayerBounds()
            val tabs = listOf("Canciones", "Favoritos", "Listas", "Álbumes", "Artistas", "Géneros", "Carpetas")
            val page = boundsOf(tagged(SoniqUiTags.LIBRARY_PAGER))
            val y = page.top + page.height() * 2 / 3
            val left = page.left + page.width() / 6
            val right = page.right - page.width() / 6
            fun swipe(forward: Boolean) {
                if (forward) input("swipe $right $y $left $y 230") else input("swipe $left $y $right $y 230")
            }
            fun selected(label: String) {
                waitFor("Pestaña seleccionada: $label") { node ->
                    node.isSelected && (node.matches(label) || search(node) { it.matches(label) } != null)
                }
                assertEquals(initialMini, miniPlayerBounds())
            }
            swipe(false)
            selected(tabs.first())
            val x = page.centerX()
            input("swipe $x $y ${x + 20} ${page.top + page.height() / 3} 380")
            selected(tabs.first())
            input("swipe $x $y ${x - 30} $y 350")
            selected(tabs.first())
            repeat(10) { trip ->
                tabs.drop(1).forEachIndexed { index, label ->
                    swipe(true)
                    selected(label)
                    if (trip == 0) stageScreenshot("pager-${index + 1}")
                }
                swipe(true)
                selected(tabs.last())
                tabs.asReversed().drop(1).forEach { label -> swipe(false); selected(label) }
            }
            fun firstSong(expected: Rect? = null) = waitFor("Fila del tono MP3 en su posición original") {
                if (!it.matches("Tono MP3 SONIQ")) false
                else {
                    val bounds = boundsOf(it)
                    bounds.centerY() < initialMini.top && (expected == null || bounds == expected)
                }
            }
            awaitSettledSongs()
            val scrolled = boundsOf(firstSong())
            swipe(true)
            selected("Favoritos")
            swipe(false)
            selected("Canciones")
            awaitSettledSongs()
            assertEquals(scrolled, boundsOf(firstSong(scrolled)))
            openTab("Listas", "Tus listas")
            selected("Listas")
            swipe(false)
            selected("Favoritos")
            await("Tus canciones")
        }
    }

    @Test fun compactLargeTextKeepsTheSongCountReadable() = runBlocking<Unit> {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(args.getString("soniqStage10Compact") == "true")
        val context = instrumentation.targetContext
        check(context.resources.configuration.fontScale >= 1.9f)
        val app = AppContainer.from(context)
        val savedTheme = app.preferences.selectedThemeID.first()
        val count = app.library.snapshot().size
        check(count > 0)
        val label = context.resources.getQuantityString(R.plurals.song_count, count, count)
        try {
            app.themes.select(PlayerThemeID.soniq)
            withSoniqActivity {
                val heading = Rect().also(awaitFullCollection()::getBoundsInScreen)
                val countNode = await(label)
                val total = Rect().also(countNode::getBoundsInScreen)
                assertTrue("El recuento se muestra debajo del título a 200 %", total.top >= heading.bottom)
                val key = AccessibilityNodeInfo.EXTRA_DATA_TEXT_CHARACTER_LOCATION_KEY
                val arguments = Bundle().apply {
                    putInt(AccessibilityNodeInfo.EXTRA_DATA_TEXT_CHARACTER_LOCATION_ARG_START_INDEX, 0)
                    putInt(AccessibilityNodeInfo.EXTRA_DATA_TEXT_CHARACTER_LOCATION_ARG_LENGTH, label.length)
                }
                assertTrue("La semántica proporciona la posición de los caracteres",
                    countNode.refreshWithExtraData(key, arguments))
                val characters = BundleCompat.getParcelableArray(countNode.extras, key, RectF::class.java)
                    .orEmpty().filterIsInstance<RectF>().filter { !it.isEmpty }
                assertTrue("Se localizaron todos los caracteres visibles",
                    characters.size >= label.count { !it.isWhitespace() })
                assertTrue("El recuento se distribuye en un solo renglón",
                    characters.maxOf { it.top } < characters.minOf { it.bottom })
                awaitMiniPlayer()
            }
        } finally {
            app.preferences.selectTheme(savedTheme ?: PlayerThemeID.soniq.id)
        }
    }

    @Test fun pagerRemainsOnSongsWhileTheSearchKeyboardIsVisible() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        withSoniqActivity { scenario ->
            awaitFullCollection()
            val closedViewport = boundsOf(tagged(SoniqUiTags.LIBRARY_PAGER))
            fun keyboardIsVisible(): Boolean {
                var visible = false
                scenario.onActivity { activity ->
                    visible = ViewCompat.getRootWindowInsets(activity.window.decorView)
                        ?.isVisible(WindowInsetsCompat.Type.ime()) == true
                }
                return visible
            }
            suspend fun awaitKeyboard(visible: Boolean) {
                assertTrue("Visibilidad del teclado esperada: $visible", withTimeoutOrNull(8_000) {
                    while (keyboardIsVisible() != visible) delay(50)
                    true
                } == true)
            }
            fun swipeOnContent(forward: Boolean = true) {
                val page = boundsOf(tagged(SoniqUiTags.LIBRARY_PAGER))
                val left = page.left + page.width() / 6
                val right = page.right - page.width() / 6
                val y = page.top + page.height() * 2 / 3
                if (forward) input("swipe $right $y $left $y 330") else input("swipe $left $y $right $y 330")
            }
            val field = boundsOf(waitFor("Buscador editable") { it.isEditable })
            input("tap ${field.centerX()} ${field.centerY()}")
            awaitKeyboard(true)
            input("text SONIQ")
            val results = instrumentation.targetContext.getString(R.string.search_results)
            await(results)
            swipeOnContent()
            repeat(8) {
                assertTrue("Canciones sigue visible mientras está abierto el teclado", SoniqUiEvidence.appRoot()
                    ?.let { root -> search(root) { node -> node.isEditable } } != null)
                assertTrue(keyboardIsVisible())
                delay(70)
            }
            stageScreenshot("pager-teclado")
            input("keyevent 4")
            awaitKeyboard(false)
            waitFor("Pager restaurado después del teclado") {
                SoniqUiEvidence.hasTag(it, SoniqUiTags.LIBRARY_PAGER) && boundsOf(it) == closedViewport &&
                    it.actionList.any { action ->
                        action.id == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ||
                            (Build.VERSION.SDK_INT >= 29 && action == AccessibilityNodeInfo.AccessibilityAction.ACTION_PAGE_RIGHT)
                    }
            }
            swipeOnContent()
            await("Tus canciones")
            swipeOnContent(forward = false)
            await(results)
            waitFor("Búsqueda conservada") { it.isEditable && it.text?.toString() == "SONIQ" }
        }
    }

    @Test fun profileShowsTheResolvedPhotoInTwentyOpeningsFromEverySection() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val profile = AppContainer.from(instrumentation.targetContext).profile
        val previous = profile.profile.first()
        val image = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        try {
            image.eraseColor(Color.MAGENTA)
            profile.saveAvatar("Perfil B.1", ProfileAvatarEdit.Replace(image))
            withSoniqActivity {
                awaitFullCollection()
                val tabs = listOf("Canciones" to "Colección completa", "Favoritos" to "Tus canciones",
                    "Listas" to "Tus listas", "Álbumes" to "Tus álbumes", "Artistas" to "Tus artistas",
                    "Géneros" to "Tus géneros", "Carpetas" to "Tus carpetas")
                repeat(20) { index ->
                    val (tab, heading) = tabs[index % tabs.size]
                    openTab(tab, heading)
                    click("Configuración")
                    click("Perfil")
                    val firstAvatar = waitFor("Primer estado visible del avatar") {
                        it.matches("Cargando foto de perfil") || it.matches("Foto de perfil") ||
                            it.matches("Avatar predeterminado") || it.matches("Foto de perfil no disponible")
                    }
                    assertFalse(firstAvatar.matches("Avatar predeterminado"))
                    assertFalse(firstAvatar.matches("Foto de perfil no disponible"))
                    await("Foto de perfil")
                    if (index == 0 || index == 19) stageScreenshot("avatar-$index")
                    click("Volver a la biblioteca")
                    await(heading)
                }
            }
        } finally {
            val edit = previous.avatar?.let { ProfileAvatarEdit.Replace(it) } ?: ProfileAvatarEdit.Remove
            profile.saveAvatar(previous.name, edit)
            image.recycle()
        }
    }

    @Test
    @OptIn(UnstableApi::class)
    fun playerGesturesCompleteAndCancelWithoutChangingTheSessionAcrossTwentyCycles() = runBlocking<Unit> {
        assumeTrue(InstrumentationRegistry.getArguments().getString("soniqPlayback") == "true")
        val context = instrumentation.targetContext
        val tone = AppContainer.from(context).library.snapshot().single { it.title == "Tono MP3 SONIQ" }
        val future = MediaController.Builder(context, SessionToken(context, ComponentName(context, AudioPlayerService::class.java)))
            .buildAsync()
        val controller = future.get(15, TimeUnit.SECONDS)
        try {
            withSoniqActivity {
                awaitFullCollection()
                val result = withContext(Dispatchers.Main) {
                    controller.sendCustomCommand(NowPlayingController.selectCommand, Bundle().apply {
                        putString(NowPlayingController.SONG_ID, tone.id)
                    })
                }
                assertEquals(SessionResult.RESULT_SUCCESS, result.get(10, TimeUnit.SECONDS).resultCode)
                assertTrue(withTimeoutOrNull(8_000) {
                    while (!withContext(Dispatchers.Main) { controller.isPlaying }) delay(40)
                    true
                } == true)
                suspend fun session() = withContext(Dispatchers.Main) {
                    listOf(controller.currentMediaItem?.mediaId, controller.mediaItemCount, controller.repeatMode,
                        controller.shuffleModeEnabled, controller.sessionExtras.getString(NowPlayingController.CONTEXT),
                        controller.sessionExtras.getStringArrayList(NowPlayingController.QUEUE_IDS)?.toList())
                }
                val initialSession = session()
                val mini = miniPlayerBounds()
                val y = mini.centerY()
                val x = mini.centerX()
                fun awaitRestingMini(cycle: Int? = null) = waitFor(
                    if (cycle == null) "Minirreproductor en su posición" else "Minirreproductor en su posición tras el ciclo ${cycle + 1}"
                ) {
                    SoniqUiEvidence.hasTag(it, SoniqUiTags.OPEN_PLAYER) && boundsOf(it) == mini
                }
                input("swipe $x $y $x ${y - mini.height() / 7} 350")
                // The anchor is already stable while the preview is animating back below it.
                SystemClock.sleep(260)
                awaitRestingMini()
                click(awaitMiniPlayer())
                val firstCover = boundsOf(tagged(SoniqUiTags.PLAYER_ARTWORK))
                fun awaitRestingCover() = waitFor("Portada en su posición") {
                    SoniqUiEvidence.hasTag(it, SoniqUiTags.PLAYER_ARTWORK) && boundsOf(it) == firstCover
                }
                input("swipe ${firstCover.centerX()} ${firstCover.centerY()} ${firstCover.centerX()} ${firstCover.centerY() + firstCover.height() / 18} 320")
                awaitRestingCover()
                click(instrumentation.targetContext.getString(R.string.close_player))
                awaitRestingMini()
                val before = withContext(Dispatchers.Main) { controller.currentPosition }
                repeat(20) { index ->
                    input("swipe $x $y $x ${y - mini.height() * 2} ${if (index % 2 == 0) 230 else 400}")
                    awaitRestingCover()
                    instrumentation.waitForIdleSync()
                    val cover = boundsOf(awaitRestingCover())
                    if (index == 1) stageScreenshot("player-expandido")
                    val coverX = cover.centerX()
                    val coverY = cover.centerY()
                    input("swipe $coverX $coverY $coverX ${coverY + cover.height() * 2 / 3} ${if (index % 2 == 0) 250 else 420}")
                    awaitRestingMini(index)
                    assertEquals(initialSession, session())
                    if (index == 1) stageScreenshot("player-minimizado")
                    if (index == 0) {
                        assertTrue(withContext(Dispatchers.Main) { controller.isPlaying && controller.currentPosition > before })
                        withContext(Dispatchers.Main) { controller.pause() }
                    }
                }
                assertFalse(withContext(Dispatchers.Main) { controller.isPlaying })

                click(awaitMiniPlayer())
                awaitRestingCover()
                val slider = boundsOf(await(context.getString(R.string.song_progress)))
                val sliderY = slider.centerY()
                val sliderStart = slider.left + slider.width() / 4
                val sliderEnd = slider.right - slider.width() / 4
                input("swipe $sliderStart $sliderY $sliderEnd $sliderY 430")
                assertTrue("El slider debe desplazar la posición sin minimizar", withTimeoutOrNull(6_000) {
                    while (!withContext(Dispatchers.Main) {
                            controller.duration > 0 && controller.currentPosition in
                                (controller.duration * 65 / 100)..(controller.duration * 85 / 100)
                        }) delay(40)
                    true
                } == true)
                awaitRestingCover()
                click(context.getString(R.string.playback_queue))
                await(context.getString(R.string.close_queue))
                input("keyevent 4")
                awaitRestingCover()
                assertEquals(initialSession, session())
                val coverX = firstCover.centerX()
                val aboveCover = firstCover.top - firstCover.height() / 20
                input("swipe $coverX $aboveCover $coverX ${firstCover.centerY()} 330")
                awaitRestingCover()
                input("keyevent 4")
                awaitRestingMini()
            }
        } finally {
            withContext(Dispatchers.Main) {
                controller.pause()
                MediaController.releaseFuture(future)
            }
        }
    }

    private fun tagged(tag: String) = waitFor(tag) { SoniqUiEvidence.hasTag(it, tag) }

    private fun boundsOf(node: AccessibilityNodeInfo) = Rect().also(node::getBoundsInScreen)

    private fun stageScreenshot(label: String) {
        if (InstrumentationRegistry.getArguments().getString("soniqEvidence") != "true") return
        val image = requireNotNull(automation.takeScreenshot())
        try {
            File(instrumentation.targetContext.cacheDir, "stage61b1-$label.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        } finally {
            image.recycle()
        }
    }

    private fun openTab(label: String, heading: String) {
        repeat(4) {
            val bar = tagged(SoniqUiTags.SECTION_NAVIGATION)
            val bounds = Rect().also(bar::getBoundsInScreen)
            val tab = search(bar) { it.matches(label) }
            val tabBounds = Rect().also { rect -> tab?.getBoundsInScreen(rect) }
            val inset = bounds.width() / 7
            if (tab == null || tabBounds.centerX() > bounds.right - inset / 2 ||
                tabBounds.centerX() < bounds.left + inset / 2) {
                val left = bounds.left + inset
                val right = bounds.right - inset
                val y = bounds.centerY()
                val sections = mx.musicalesdoris.soniq.library.models.LibrarySection.entries
                val wanted = sections.indexOfFirst { it.title == label }
                val firstVisible = sections.indexOfFirst { entry -> search(bar) { it.matches(entry.title) } != null }
                val navigateLeft = wanted < firstVisible || (tab != null && tabBounds.centerX() < bounds.left + inset / 2)
                if (navigateLeft) input("swipe $left $y $right $y 450") else input("swipe $right $y $left $y 450")
            } else {
                input("tap ${tabBounds.centerX()} ${tabBounds.centerY()}")
            }
            val settle = SystemClock.uptimeMillis() + 1_500
            while (SystemClock.uptimeMillis() < settle) {
                val root = SoniqUiEvidence.appRoot()
                if (root != null && search(root) { it.matches(heading) } != null) return
                SystemClock.sleep(120)
            }
        }
        await(heading)
    }

    private fun clickInScrollableCollection(label: String) = click(inScrollableCollection(label), preferSemantic = true)

    private fun tapVisibleLabel(label: String) {
        val node = waitFor(label) { it.text?.toString() == label }
        val bounds = Rect().also(node::getBoundsInScreen)
        assertTrue("El control debe estar visible: $label", !bounds.isEmpty)
        input("tap ${bounds.centerX()} ${bounds.centerY()}")
    }

    private fun inScrollableCollection(label: String): AccessibilityNodeInfo {
        repeat(8) {
            val root = waitFor("ventana de SONIQ para $label") { it.parent == null }
            val visible = search(root) { it.matches(label) && !Rect().also(it::getBoundsInScreen).isEmpty }
            if (visible != null) return visible
            val collection = search(root) {
                it.isScrollable && !SoniqUiEvidence.hasTag(it, SoniqUiTags.SECTION_NAVIGATION)
            }
            val bounds = Rect().also((collection ?: root)::getBoundsInScreen)
            val x = bounds.centerX()
            val top = bounds.top + bounds.height() * 40 / 100
            val bottom = bounds.top + bounds.height() * 77 / 100
            input("swipe $x $bottom $x $top 450")
        }
        error("Elemento ausente en la colección: $label")
    }

    private fun input(command: String) {
        val descriptor = automation.executeShellCommand("input $command")
        ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { it.readBytes() }
        SystemClock.sleep(170)
    }

    private fun miniPlayerBounds() = Rect().also(awaitMiniPlayer()::getBoundsInScreen)
    private fun awaitFullCollection() = waitFor("Colección completa") {
        SoniqUiEvidence.hasTag(it, SoniqUiTags.FULL_COLLECTION) &&
            it.text?.toString() == instrumentation.targetContext.getString(R.string.full_collection)
    }

    private fun awaitMiniPlayer() = waitFor("Abrir reproductor") {
        SoniqUiEvidence.hasTag(it, SoniqUiTags.OPEN_PLAYER) &&
            SoniqUiEvidence.hasDescription(it, instrumentation.targetContext.getString(R.string.open_player))
    }

    private fun await(label: String) = waitFor(label) { it.matches(label) }
    private fun click(label: String) = click(await(label))

    private fun click(node: AccessibilityNodeInfo, preferSemantic: Boolean = false) {
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        if (preferSemantic && target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) {
            instrumentation.waitForIdleSync()
            return
        }
        val bounds = Rect().also((target ?: node)::getBoundsInScreen)
        assertTrue("El control no tiene superficie táctil", !bounds.isEmpty)
        input("tap ${bounds.centerX()} ${bounds.centerY()}")
    }

    private fun AccessibilityNodeInfo.matches(label: String) =
        label == text?.toString() || label == contentDescription?.toString()

    private fun waitFor(label: String = "barra horizontal", predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        val end = SystemClock.uptimeMillis() + 8_000
        while (SystemClock.uptimeMillis() < end) {
            SoniqUiEvidence.appRoot()?.let { search(it, predicate) }?.let { return it }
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
