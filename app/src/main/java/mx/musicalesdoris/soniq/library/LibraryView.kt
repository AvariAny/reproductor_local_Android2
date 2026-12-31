package mx.musicalesdoris.soniq.library

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.ErrorAlert
import mx.musicalesdoris.soniq.library.components.header.AppHeader
import mx.musicalesdoris.soniq.library.components.header.LibraryHeaderOptions
import mx.musicalesdoris.soniq.library.components.header.SoniqSettingsMenu
import mx.musicalesdoris.soniq.library.components.miniplayer.MiniPlayer
import mx.musicalesdoris.soniq.library.components.navigation.LibrarySectionNavigation
import mx.musicalesdoris.soniq.library.models.ImportNotice
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.library.sections.EqualizerInfoView
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.LocalProfileView
import mx.musicalesdoris.soniq.library.sections.albums.AlbumsView
import mx.musicalesdoris.soniq.library.sections.artists.ArtistsView
import mx.musicalesdoris.soniq.library.sections.favorites.FavoritesView
import mx.musicalesdoris.soniq.library.sections.folders.FoldersView
import mx.musicalesdoris.soniq.library.sections.genres.GenresView
import mx.musicalesdoris.soniq.library.sections.playlists.PlaylistsView
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.songs.SongsView
import mx.musicalesdoris.soniq.platform.ui.LocalLoadingDurations
import mx.musicalesdoris.soniq.platform.ui.LocalTitleMarqueeEnabled
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.rememberPlayerDragMotion
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.views.ThemedPlayerView
import mx.musicalesdoris.soniq.player.views.playerSheetTopGap
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID
import mx.musicalesdoris.soniq.themes.ThemePickerView
import mx.musicalesdoris.soniq.themes.ThemeStore

internal fun libraryHeaderPage(
    previousPage: Int, currentPage: Int, offset: Float, settledPage: Int, scrolling: Boolean
): Int = when {
    !scrolling -> settledPage
    // Keep the selection through small reversals around the midpoint.
    abs(currentPage - previousPage + offset) >= 0.55f -> currentPage
    else -> previousPage
}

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
    val playback = player.libraryState.collectAsStateWithLifecycle()
    val selectedSongID by remember(playback) { derivedStateOf { playback.value.selectedSongID } }
    val playbackError by remember(playback) {
        derivedStateOf {
            when {
                playback.value.disconnected -> R.string.connection_error
                playback.value.commandFailed -> R.string.playback_error
                else -> null
            }
        }
    }
    val importing by library.importing.collectAsStateWithLifecycle()
    val notice by library.notice.collectAsStateWithLifecycle()
    val folderScan by library.folderScan.collectAsStateWithLifecycle()
    val deviceScanning by library.deviceScanning.collectAsStateWithLifecycle()
    val allowMusic = rememberDeviceMusicPermission(library)
    val chooseFolder = rememberFolderPicker(library)
    val folder by library.folderRoot.collectAsStateWithLifecycle()
    var importMenu by rememberSaveable { mutableStateOf(false) }
    val deviceScanLabel = stringResource(R.string.device_music_scanning)
    val canImport = !importing && folderScan?.running != true
    val songsTitle = stringResource(R.string.songs)
    val importingLabel = stringResource(R.string.importing)
    val refreshLabel = stringResource(R.string.refresh_metadata)
    val sections = LibrarySection.entries
    val pager = rememberPagerState(initialPage = LibrarySection.SONGS.ordinal) { sections.size }
    var headerPage by remember(pager) { mutableIntStateOf(pager.currentPage) }
    LaunchedEffect(pager) {
        snapshotFlow {
            libraryHeaderPage(headerPage, pager.currentPage, pager.currentPageOffsetFraction,
                pager.settledPage, pager.isScrollInProgress)
        }.collect { headerPage = it }
    }
    val visibleSection = sections[headerPage]
    val settledSection = sections[pager.settledPage]
    val scope = rememberCoroutineScope()
    val imeVisible = WindowInsets.isImeVisible
    val canSwipeSections = !imeVisible
    var details by rememberSaveable(stateSaver = detailSaver) { mutableStateOf(emptyList()) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    val opening = rememberPlayerDragMotion()
    val revealingPlayer by remember { derivedStateOf { opening.distance > 0f } }
    val density = LocalDensity.current
    val libraryMarqueeEnabled = LocalTitleMarqueeEnabled.current && !showPlayer && !revealingPlayer
    val topInset = WindowInsets.safeDrawing.getTop(density)
    var viewportHeight by remember { mutableIntStateOf(0) }
    val playerTravel = (viewportHeight - topInset - with(density) { playerSheetTopGap.toPx() }).coerceAtLeast(0f)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    fun openPlayer() {
        focus.clearFocus()
        keyboard?.hide()
        showPlayer = true
    }

    fun closePlayer() {
        opening.dragTo(0f)
        showPlayer = false
    }

    fun completeExpansion(velocity: Float) {
        openPlayer()
        opening.settle(playerTravel, velocity) { opening.dragTo(0f) }
    }
    var showProfile by rememberSaveable { mutableStateOf(false) }
    var showThemes by rememberSaveable { mutableStateOf(false) }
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
    if (importMenu) {
        val close = { importMenu = false }
        SoniqPageSheet("Importar audio", theme, close) {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(20.dp)) {
                TextButton(enabled = canImport, onClick = { close(); openPicker() }) { Text("Elegir archivos") }
                Text(folder?.let { "Carpeta vinculada · " + it.label } ?: "Sin carpeta vinculada")
                val canScan = canImport && !refreshing
                TextButton(enabled = canScan, onClick = { close(); chooseFolder() }) {
                    Text(if (folder == null) "Vincular carpeta" else "Cambiar carpeta")
                }
                if (folder != null) {
                    TextButton(enabled = canScan, onClick = { close(); library.scanFolder() }) { Text("Reescanear") }
                    TextButton(enabled = canScan, onClick = { close(); library.detachFolder() }) { Text("Desvincular carpeta") }
                }
                TextButton(enabled = canScan, onClick = { close(); library.refresh(forceMetadata = true) }) {
                    Text("Actualizar metadatos")
                }
                if (allowMusic != null) TextButton(onClick = { close(); allowMusic() }) {
                    Text("Permitir acceso a la música del dispositivo")
                }
            }
        }
    }
    val actions = LibrarySongActions(selectedSongID, player::playCollection, { song ->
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
    CompositionLocalProvider(LocalLoadingDurations provides (refreshing || importing || deviceScanning)) {
        Box(Modifier.fillMaxSize().onSizeChanged { viewportHeight = it.height }
            .semantics { testTagsAsResourceId = true }) {
            val librarySemantics = if (showPlayer && theme.id == PlayerThemeID.soniq) {
                Modifier.clearAndSetSemantics { hideFromAccessibility() }
            } else Modifier
            LibraryWithAnchoredMiniPlayer(
                modifier = Modifier.fillMaxSize().then(librarySemantics)
                    .then(if (theme.id == PlayerThemeID.soniq) {
                        Modifier.background(Brush.verticalGradient(listOf(theme.topGlow, theme.background)))
                    } else Modifier.background(theme.background)),
                miniPlayer = {
                    CompositionLocalProvider(LocalTitleMarqueeEnabled provides libraryMarqueeEnabled) {
                        MiniPlayer(catalog, player, theme,
                            onOpenPlayer = { openPlayer() }, expansion = opening,
                            onExpansionComplete = { _, velocity -> completeExpansion(velocity) })
                    }
                }
            ) {
                if (showProfile) {
                    LocalProfileView(catalog, profile, localProfile, themes, theme,
                        onClose = { showProfile = false }, onEqualizer = { showEqualizer = true },
                        onOpenSection = { destination ->
                            details.forEach { states.removeState(it.stateKey) }
                            details = emptyList()
                            selectSection(destination)
                            showProfile = false
                        }, modifier = Modifier.weight(1f))
                } else {
                    val parent = details.getOrNull(details.lastIndex - 1)?.section
                    val chrome: @Composable (LibraryHeaderOptions?) -> Unit = { options ->
                        AppHeader((parent ?: if (detail == null) visibleSection else settledSection).title, theme, if (detail == null) null else ::closeDetail, options) {
                            SoniqSettingsMenu(
                                theme, canImport, ::openPlayer, { showThemes = true }, { importMenu = true },
                                onProfile = { showProfile = true },
                                onEqualizer = { showEqualizer = true }
                            )
                        }
                        if (detail == null) LibrarySectionNavigation(visibleSection, theme, sectionScroll, ::selectSection)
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
                                LibrarySection.ALBUMS -> CompositionLocalProvider(
                                    LocalTitleMarqueeEnabled provides libraryMarqueeEnabled
                                ) {
                                    AlbumsView(id, catalog, theme, actions, { openDetail(LibrarySection.ALBUMS, it) }, layout)
                                }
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
            }

            if (showPlayer || revealingPlayer) ThemedPlayerView(
                player, catalog, theme, openPicker, actions.favorite, expanded = showPlayer,
                openingOffset = {
                    if (showPlayer && opening.distance == 0f) 0f
                    else (playerTravel - opening.distance).coerceAtLeast(0f)
                },
                travel = playerTravel, onDismiss = { closePlayer() }
            )
        }
    }
    if (showThemes) ThemePickerView(themes, theme) { showThemes = false }
    if (showEqualizer) EqualizerInfoView(theme) { showEqualizer = false }

    val saveFailed by library.sessionSaveFailed.collectAsStateWithLifecycle()
    val failure by library.playbackFailures.collectAsStateWithLifecycle()
    var acknowledged by remember(playbackError, selectedSongID) { mutableStateOf(false) }
    val pending = failure.firstOrNull()
    when {
        notice != null -> LibraryNotice(requireNotNull(notice), library::dismissNotice)
        saveFailed -> ErrorAlert("No se pudo guardar la sesión. Se conserva la última posición guardada.") {
            library.sessionSaveFailed.value = false
        }
        pending != null -> ErrorAlert(pending) {
            acknowledged = true
            library.acknowledgeFailure(pending)
        }
        playbackError != null && !acknowledged ->
            ErrorAlert(stringResource(requireNotNull(playbackError))) { acknowledged = true }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryWithAnchoredMiniPlayer(
    modifier: Modifier,
    miniPlayer: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val frameInsets = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout)
    val keyboardInset = WindowInsets.ime.only(WindowInsetsSides.Bottom)

    Layout(
        modifier = modifier.windowInsetsPadding(frameInsets),
        content = {
            Column(Modifier.consumeWindowInsets(keyboardInset), content = content)
            Box(Modifier.fillMaxWidth()) { miniPlayer() }
        }
    ) { (body, mini), constraints ->
        val footer = mini.measure(constraints.copy(minHeight = 0))
        val height = constraints.maxHeight
        // The keyboard and the footer occupy overlapping space below the library content.
        val keyboardHeight = keyboardInset.getBottom(this) - frameInsets.getBottom(this)
        val bodyHeight = (height - maxOf(footer.height, keyboardHeight)).coerceAtLeast(0)
        val library = body.measure(constraints.copy(minHeight = bodyHeight, maxHeight = bodyHeight))

        layout(constraints.maxWidth, height) {
            library.placeRelative(0, 0)
            footer.placeRelative(0, height - footer.height)
        }
    }
}

@Composable
private fun LibraryContentWidth(content: @Composable () -> Unit) {
    Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) { content() }
}

@Composable
private fun LibraryNotice(message: ImportNotice, onDismiss: () -> Unit) {
    val text = when (message) {
        ImportNotice.DUPLICATE -> stringResource(R.string.import_duplicate)
        ImportNotice.FAILED -> stringResource(R.string.import_failed)
        ImportNotice.RECOVERED -> stringResource(R.string.access_restored)
        ImportNotice.RECOVERY_FAILED -> stringResource(R.string.access_recovery_failed)
        ImportNotice.REFRESH_FAILED -> stringResource(R.string.refresh_metadata_failed)
        ImportNotice.COLLECTION_FAILED -> "No se pudo actualizar la biblioteca."
    }
    ErrorAlert(text, onDismiss)
}
