package mx.musicalesdoris.soniq.library

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.header.SoniqAppHeader
import mx.musicalesdoris.soniq.library.components.header.SoniqSettingsMenu
import mx.musicalesdoris.soniq.library.components.miniplayer.MiniPlayer
import mx.musicalesdoris.soniq.library.components.navigation.SoniqSectionNavigation
import mx.musicalesdoris.soniq.library.sections.EqualizerInfoView
import mx.musicalesdoris.soniq.library.sections.LocalProfileView
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.albums.SoniqAlbumDetailView
import mx.musicalesdoris.soniq.library.sections.albums.SoniqAlbumsView
import mx.musicalesdoris.soniq.library.sections.artists.SoniqArtistDetailView
import mx.musicalesdoris.soniq.library.sections.artists.SoniqArtistsView
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesView
import mx.musicalesdoris.soniq.library.sections.folders.SoniqFolderDetailView
import mx.musicalesdoris.soniq.library.sections.folders.SoniqFoldersView
import mx.musicalesdoris.soniq.library.sections.genres.SoniqGenreDetailView
import mx.musicalesdoris.soniq.library.sections.genres.SoniqGenresView
import mx.musicalesdoris.soniq.library.sections.playlists.PlaylistDetailView
import mx.musicalesdoris.soniq.library.sections.playlists.PlaylistEditorView
import mx.musicalesdoris.soniq.library.sections.playlists.SoniqPlaylistsView
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.songs.SoniqSongsView
import mx.musicalesdoris.soniq.platform.ui.LibraryEmpty
import mx.musicalesdoris.soniq.platform.ui.LibraryOptions
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.ThemedPlayerView
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ThemeStore

private val audioMimeTypes = arrayOf("audio/*", "application/flac", "application/x-flac")
private const val NEW_PLAYLIST = "new"
private val detailSaver = listSaver<List<String>, String>(save = { it }, restore = { it.toList() })

@Composable
internal fun LibraryView(
    library: LibraryViewModel, player: PlayerViewModel, themes: ThemeStore,
    theme: PlayerTheme, profile: LocalProfileStore
) {
    val catalog by library.catalog.collectAsStateWithLifecycle()
    val refreshing by library.refreshing.collectAsStateWithLifecycle()
    val playback by player.playback.collectAsStateWithLifecycle()
    val importing by library.importing.collectAsStateWithLifecycle()
    val notice by library.notice.collectAsStateWithLifecycle()
    val folderRoot by library.folderRoot.collectAsStateWithLifecycle()
    val folderScan by library.folderScan.collectAsStateWithLifecycle()
    val deviceScanning by library.deviceScanning.collectAsStateWithLifecycle()
    val allowDeviceMusic = rememberDeviceMusicPermission(library)
    val deviceScanLabel = stringResource(R.string.device_music_scanning)
    val openFolderPicker = rememberFolderPicker(library)
    val canImport = !importing && folderScan?.running != true
    val songsTitle = stringResource(R.string.songs)
    val importingLabel = stringResource(R.string.importing)
    val refreshLabel = stringResource(R.string.refresh_metadata)
    var section by rememberSaveable { mutableStateOf(LibrarySection.SONGS) }
    var details by rememberSaveable(stateSaver = detailSaver) { mutableStateOf(emptyList()) }
    var editorID by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteID by rememberSaveable { mutableStateOf<String?>(null) }
    var showSongPicker by rememberSaveable { mutableStateOf(false) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showEqualizer by rememberSaveable { mutableStateOf(false) }
    var recoverySongID by rememberSaveable { mutableStateOf<String?>(null) }
    val states = rememberSaveableStateHolder()
    val sectionScroll = rememberScrollState()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        library.importSongs(uris, { player.select(it, songsTitle) })
    }
    val recoveryPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val id = recoverySongID
        recoverySongID = null
        if (uri != null && id != null) library.importSongs(listOf(uri), player::select, id)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { library.refresh() }
    val openPicker = { picker.launch(audioMimeTypes) }
    val actions = LibrarySongActions(playback.selectedSongID, player::playCollection, { song ->
        recoverySongID = song.id
        recoveryPicker.launch(audioMimeTypes)
    }, { library.toggleFavorite(it) }, { library.deleteSong(it) })

    fun openDetail(destination: LibrarySection, id: String) {
        details = details + (destination.name + "|" + id)
    }
    fun closeDetail() {
        details.lastOrNull()?.let(states::removeState)
        details = details.dropLast(1)
        showSongPicker = false
    }

    val route = details.lastOrNull()
    val detailKind = route?.substringBefore('|')?.let(LibrarySection::valueOf)
    val detailID = route?.substringAfter('|')
    val album = if (detailKind == LibrarySection.ALBUMS) catalog.albums.firstOrNull { it.id == detailID } else null
    val artist = if (detailKind == LibrarySection.ARTISTS) catalog.artists.firstOrNull { it.id == detailID } else null
    val genre = if (detailKind == LibrarySection.GENRES) catalog.genres.firstOrNull { it.id == detailID } else null
    val folder = if (detailKind == LibrarySection.FOLDERS) catalog.folders.firstOrNull { it.source.key == detailID } else null
    val playlist = if (detailKind == LibrarySection.PLAYLISTS) catalog.playlists.firstOrNull { it.playlist.id == detailID } else null
    var albumDescending by rememberSaveable(route) { mutableStateOf(false) }
    var newestFirst by rememberSaveable(route) { mutableStateOf(true) }
    val toggleNewestFirst = { newestFirst = !newestFirst }
    val detailSongs = remember(album, artist, genre, folder, albumDescending, newestFirst) {
        when {
            album != null -> if (albumDescending) album.songs.asReversed() else album.songs
            artist != null -> artist.songs
            else -> (genre?.songs ?: folder?.songs.orEmpty()).let { songs ->
                if (newestFirst) songs.sortedByDescending(Song::importedAt) else songs.sortedBy(Song::importedAt)
            }
        }
    }
    val detailTitle = album?.title ?: artist?.name ?: genre?.name ?: folder?.source?.label

    BackHandler(enabled = showProfile || route != null) {
        if (showProfile) showProfile = false else closeDetail()
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(theme.topGlow, theme.background)))
        .windowInsetsPadding(WindowInsets.safeDrawing)) {
        if (showProfile) {
            LocalProfileView(catalog, profile, themes, theme,
                onClose = { showProfile = false },
                onOpenSection = { destination ->
                    details.forEach(states::removeState)
                    details = emptyList()
                    section = destination
                    showProfile = false
                }, modifier = Modifier.weight(1f))
        } else {
            val parent = details.dropLast(1).lastOrNull()?.substringBefore('|')?.let(LibrarySection::valueOf)
            SoniqAppHeader((parent ?: section).title, theme, if (route == null) null else ::closeDetail) {
                when {
                    playlist != null -> LibraryOptions("Opciones de la lista", theme, listOf(
                        "Editar lista" to { editorID = playlist.playlist.id },
                        "Agregar canciones" to { showSongPicker = true }
                    ), chrome = true)
                    detailTitle != null && detailSongs.any(Song::isAvailable) -> LibraryOptions(
                        "Opciones de $detailTitle", theme, listOf(
                            "Reproducir" to { actions.play(detailSongs, null, false, detailTitle) },
                            "Aleatorio" to { actions.play(detailSongs, null, true, detailTitle) }
                        ) + if (album != null) listOf(
                            (if (albumDescending) "Ordenar por pista ascendente" else "Ordenar por pista descendente") to
                                { albumDescending = !albumDescending }
                        ) else emptyList(), chrome = true
                    )
                    else -> SoniqSettingsMenu(
                        theme, canImport, canImport && !refreshing && catalog.songs.isNotEmpty(),
                        openPicker, { library.refresh(forceMetadata = true) }, { showPlayer = true },
                        folderRoot?.label, openFolderPicker, { library.scanFolder() }, library::detachFolder,
                        onShuffle = if (route == null && section == LibrarySection.SONGS && catalog.songs.any(Song::isAvailable)) {
                            { actions.play(catalog.songs, null, true, songsTitle) }
                        } else null,
                        onAllowDeviceMusic = allowDeviceMusic,
                        onProfile = { showProfile = true },
                        onEqualizer = { showEqualizer = true }
                    )
                }
            }
            if (route == null) SoniqSectionNavigation(section, theme, sectionScroll) { section = it }
            if (importing || refreshing || deviceScanning) LinearProgressIndicator(
                Modifier.fillMaxWidth().semantics {
                    contentDescription = when {
                        importing -> importingLabel
                        deviceScanning -> deviceScanLabel
                        else -> refreshLabel
                    }
                }
            )
            folderScan?.let { SoniqFolderImport(it, library::cancelFolderScan, library::dismissFolderScan) }
            notice?.let { message -> LibraryNotice(message, theme, library::dismissNotice) }
            if (playback.failed || playback.disconnected) {
                Text(stringResource(if (playback.disconnected) R.string.connection_error else R.string.playback_error),
                    Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                    states.SaveableStateProvider(route ?: section.name) {
                        when {
                            album != null -> SoniqAlbumDetailView(album, detailSongs, catalog, theme, actions)
                            artist != null -> SoniqArtistDetailView(artist, catalog, theme, actions) { openDetail(LibrarySection.ALBUMS, it.id) }
                            genre != null -> SoniqGenreDetailView(genre, detailSongs, newestFirst, catalog, theme, actions, toggleNewestFirst)
                            folder != null -> SoniqFolderDetailView(folder, detailSongs, newestFirst, catalog, theme, actions, toggleNewestFirst)
                            playlist != null -> PlaylistDetailView(playlist, catalog, library, actions, theme, showSongPicker,
                                { showSongPicker = true }, { showSongPicker = false })
                            route != null -> LibraryEmpty("Colección no disponible", SoniqSymbol.Grid, theme)
                            else -> when (section) {
                                LibrarySection.SONGS -> SoniqSongsView(catalog, actions, theme, { song ->
                                    if (song.isAvailable) player.select(song, songsTitle) else actions.recover(song)
                                })
                                LibrarySection.FAVORITES -> SoniqFavoritesView(catalog, theme, actions)
                                LibrarySection.PLAYLISTS -> SoniqPlaylistsView(catalog, theme, { openDetail(section, it.id) },
                                    { editorID = NEW_PLAYLIST }, { editorID = it.id }, { deleteID = it.id })
                                LibrarySection.ALBUMS -> SoniqAlbumsView(catalog, theme) { openDetail(section, it.id) }
                                LibrarySection.ARTISTS -> SoniqArtistsView(catalog, theme) { openDetail(section, it.id) }
                                LibrarySection.GENRES -> SoniqGenresView(catalog, theme, actions) { openDetail(section, it.id) }
                                LibrarySection.FOLDERS -> SoniqFoldersView(catalog, theme, actions) { openDetail(section, it.source.key) }
                            }
                        }
                    }
                }
            }
        }
        MiniPlayer(catalog.songs.firstOrNull { it.id == playback.selectedSongID }, playback, player, theme,
            onOpenPlayer = { showPlayer = true })
    }

    if (showPlayer) ThemedPlayerView(player, catalog, theme, openPicker, actions.favorite, onDismiss = { showPlayer = false })
    if (showEqualizer) EqualizerInfoView(theme) { showEqualizer = false }
    editorID?.let { id ->
        val edited = catalog.playlists.firstOrNull { it.playlist.id == id }?.playlist
        if (id == NEW_PLAYLIST || edited != null) PlaylistEditorView(library, theme, edited) { editorID = null }
    }
    deleteID?.let { id ->
        catalog.playlists.firstOrNull { it.playlist.id == id }?.playlist?.let { selected ->
            AlertDialog(onDismissRequest = { deleteID = null }, title = { Text("Eliminar lista") },
                text = { Text("¿Eliminar «${selected.title}»? Las canciones se conservarán en tu biblioteca.") },
                confirmButton = { TextButton(onClick = { library.deletePlaylist(id); deleteID = null }) { Text("Eliminar") } },
                dismissButton = { TextButton(onClick = { deleteID = null }) { Text("Cancelar") } })
        }
    }
}

@Composable
private fun LibraryNotice(message: LibraryViewModel.ImportNotice, theme: PlayerTheme, onDismiss: () -> Unit) {
    val text = when (message) {
        LibraryViewModel.ImportNotice.DUPLICATE -> stringResource(R.string.import_duplicate)
        LibraryViewModel.ImportNotice.FAILED -> stringResource(R.string.import_failed)
        LibraryViewModel.ImportNotice.RECOVERED -> stringResource(R.string.access_restored)
        LibraryViewModel.ImportNotice.RECOVERY_FAILED -> stringResource(R.string.access_recovery_failed)
        LibraryViewModel.ImportNotice.REFRESH_FAILED -> stringResource(R.string.refresh_metadata_failed)
        LibraryViewModel.ImportNotice.COLLECTION_FAILED -> "No se pudo actualizar la biblioteca."
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), color = theme.primaryText)
        TextButton(onClick = onDismiss) { Text(stringResource(R.string.dismiss)) }
    }
}
