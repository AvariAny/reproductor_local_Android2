package mx.musicalesdoris.soniq.library

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.library.components.header.AppHeader
import mx.musicalesdoris.soniq.library.components.header.LibraryHeaderOptions
import mx.musicalesdoris.soniq.library.components.header.SoniqSettingsMenu
import mx.musicalesdoris.soniq.library.components.miniplayer.MiniPlayer
import mx.musicalesdoris.soniq.library.components.navigation.LibrarySectionNavigation
import mx.musicalesdoris.soniq.library.sections.EqualizerInfoView
import mx.musicalesdoris.soniq.library.sections.LocalProfileView
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.albums.AlbumsView
import mx.musicalesdoris.soniq.library.sections.artists.ArtistsView
import mx.musicalesdoris.soniq.library.sections.favorites.FavoritesView
import mx.musicalesdoris.soniq.library.sections.folders.FoldersView
import mx.musicalesdoris.soniq.library.sections.genres.GenresView
import mx.musicalesdoris.soniq.library.sections.playlists.PlaylistsView
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.songs.SongsView
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.ThemedPlayerView
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ThemeStore

private val audioMimeTypes = arrayOf("audio/*", "application/flac", "application/x-flac")
private data class LibraryDetail(val section: LibrarySection, val id: String) {
    val stateKey get() = "${section.name}|$id"
}

private val detailSaver = listSaver<List<LibraryDetail>, String>(
    // Keep the value saved by earlier versions while the navigation state uses typed routes.
    save = { stack -> stack.map(LibraryDetail::stateKey) },
    restore = { entries ->
        entries.mapNotNull { key ->
            val section = LibrarySection.entries.find { it.name == key.substringBefore('|') }
            if (section != null && '|' in key) LibraryDetail(section, key.substringAfter('|')) else null
        }
    }
)

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun LibraryView(
    library: LibraryViewModel, player: PlayerViewModel, themes: ThemeStore,
    theme: PlayerTheme, profile: LocalProfileStore
) {
    val catalog by library.catalog.collectAsStateWithLifecycle()
    val localProfile by profile.profileState.collectAsStateWithLifecycle(initialValue = null)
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
    val sections = LibrarySection.entries
    val pager = rememberPagerState(initialPage = LibrarySection.SONGS.ordinal) { sections.size }
    val section = sections[pager.settledPage]
    val scope = rememberCoroutineScope()
    val canSwipeSections = !WindowInsets.isImeVisible
    var details by rememberSaveable(stateSaver = detailSaver) { mutableStateOf(emptyList()) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var playerOpeningPull by remember { mutableFloatStateOf(0f) }

    fun openPlayer(pull: Float = 0f) {
        playerOpeningPull = pull
        showPlayer = true
    }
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

    fun selectSection(destination: LibrarySection) {
        scope.launch { pager.scrollToPage(destination.ordinal) }
    }

    fun openDetail(destination: LibrarySection, id: String) {
        details = details + LibraryDetail(destination, id)
    }
    fun closeDetail() {
        details.lastOrNull()?.let { states.removeState(it.stateKey) }
        details = details.dropLast(1)
    }

    val detail = details.lastOrNull()
    BackHandler(enabled = showProfile || detail != null) {
        if (showProfile) showProfile = false else closeDetail()
    }
    Column(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }.background(Brush.verticalGradient(listOf(theme.topGlow, theme.background)))
        .windowInsetsPadding(WindowInsets.safeDrawing)) {
        if (showProfile) {
            LocalProfileView(catalog, profile, localProfile, themes, theme,
                onClose = { showProfile = false },
                onOpenSection = { destination ->
                    details.forEach { states.removeState(it.stateKey) }
                    details = emptyList()
                    selectSection(destination)
                    showProfile = false
                }, modifier = Modifier.weight(1f))
        } else {
            val parent = details.getOrNull(details.lastIndex - 1)?.section
            val chrome: @Composable (LibraryHeaderOptions?) -> Unit = { options ->
                AppHeader((parent ?: section).title, theme, if (detail == null) null else ::closeDetail, options) {
                    SoniqSettingsMenu(
                        theme, canImport, canImport && !refreshing && catalog.songs.isNotEmpty(),
                        openPicker, { library.refresh(forceMetadata = true) }, { openPlayer() },
                        folderRoot?.label, openFolderPicker, { library.scanFolder() }, library::detachFolder,
                        onShuffle = if (detail == null && section == LibrarySection.SONGS && catalog.songs.any(Song::isAvailable)) {
                            { actions.play(catalog.songs, null, true, songsTitle) }
                        } else null,
                        onAllowDeviceMusic = allowDeviceMusic,
                        onProfile = { showProfile = true },
                        onEqualizer = { showEqualizer = true }
                    )
                }
                if (detail == null) LibrarySectionNavigation(section, theme, sectionScroll, ::selectSection)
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
                        Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                }
            }
            val destinationContent: @Composable (LibrarySection, String?, LibraryDestinationLayout) -> Unit =
                { destination, id, layout ->
                    when (destination) {
                        LibrarySection.SONGS -> layout(null) {
                            SongsView(catalog, actions, theme, { song ->
                                if (song.isAvailable) player.select(song, songsTitle) else actions.recover(song)
                            })
                        }
                        LibrarySection.FAVORITES -> layout(null) { FavoritesView(catalog, theme, actions) }
                        LibrarySection.PLAYLISTS -> PlaylistsView(id, catalog, library, theme, actions,
                            { openDetail(LibrarySection.PLAYLISTS, it) }, layout)
                        LibrarySection.ALBUMS -> AlbumsView(id, catalog, theme, actions,
                            { openDetail(LibrarySection.ALBUMS, it) }, layout)
                        LibrarySection.ARTISTS -> ArtistsView(id, catalog, theme, actions,
                            { openDetail(LibrarySection.ARTISTS, it) }, { openDetail(LibrarySection.ALBUMS, it.id) }, layout)
                        LibrarySection.GENRES -> GenresView(id, catalog, theme, actions,
                            { openDetail(LibrarySection.GENRES, it) }, layout)
                        LibrarySection.FOLDERS -> FoldersView(id, catalog, theme, actions,
                            { openDetail(LibrarySection.FOLDERS, it) }, layout)
                    }
                }
            if (detail != null) {
                states.SaveableStateProvider(detail.stateKey) {
                    destinationContent(detail.section, detail.id) { options, content ->
                        chrome(options)
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            LibraryContentWidth(content)
                        }
                    }
                }
            } else {
                chrome(null)
                HorizontalPager(
                    state = pager, modifier = Modifier.weight(1f).fillMaxWidth().testTag(SoniqUiTags.LIBRARY_PAGER),
                    userScrollEnabled = canSwipeSections, key = { sections[it].name }
                ) { index ->
                    val destination = sections[index]
                    states.SaveableStateProvider(destination.name) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                            LibraryContentWidth {
                                destinationContent(destination, null) { _, content -> content() }
                            }
                        }
                    }
                }
            }
        }
        MiniPlayer(catalog.songs.firstOrNull { it.id == playback.selectedSongID }, playback, player, theme,
            onOpenPlayer = { openPlayer() }, onExpandPlayer = ::openPlayer)
    }

    if (showPlayer) ThemedPlayerView(player, catalog, theme, openPicker, actions.favorite, playerOpeningPull, onDismiss = { showPlayer = false })
    if (showEqualizer) EqualizerInfoView(theme) { showEqualizer = false }
}

@Composable
private fun LibraryContentWidth(content: @Composable () -> Unit) {
    Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) { content() }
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
