package mx.musicalesdoris.soniq.themes

import androidx.compose.runtime.Composable

enum class LibraryComponent {
    header, settingsMenu, profileView, navigation, song, songsView, favoritesView,
    playlistsView, playlist, playlistEditor, playlistDetail, albumsView, album, albumDetail,
    artistsView, artist, artistDetail, genresView, genre, genreDetail, foldersView, folder,
    folderDetail, miniPlayer, playerScreen
}

enum class ComponentVariantID { soniq, neon, aurora, segmented }

@Composable
internal fun PlayerTheme.OperationalVariant(
    component: LibraryComponent,
    soniq: @Composable () -> Unit,
    variants: Map<ComponentVariantID, @Composable () -> Unit> = emptyMap()
) {
    val render = variants[variant(component)] ?: soniq
    render()
}
