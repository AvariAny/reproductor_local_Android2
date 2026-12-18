# Árbol comparativo Swift–Kotlin

El árbol comparativo usa el inventario iOS fijado en 35552f7. Los nuevos archivos de letras de e6cdf0ac quedan fuera de sus métricas. Las correcciones adaptativas preservan la ubicación de Songs, Profile, MiniPlayer y Navigation bajo los mismos paquetes. [Referencia de 6.1 C](STAGE_6_1_C_REPORT.md).

iOS **141 archivos** en el commit `35552f75e306ffefc939609d7c697998f6716a61`. Android2 **223 archivos** versionados o nuevos en el árbol de trabajo de B.1. Cada árbol conserva su orden y sus niveles. La alineación entre renglones es solo visual. Los artefactos ignorados se enumeran en el [informe de entrega](STAGE_6_1_B_1_REPORT.md). Consulta la [matriz final](FINAL_ARCHITECTURE_MATRIX.md) para correspondencia por componente y estado de variantes.

```text
Reproductor_Local_iOS                                   │ reproductor_local_Android2
├── ReproductorLocal/                                   │ ├── app/
│   ├── Assets.xcassets/                                │ │   ├── schemas/
│   │   ├── AccentColor.colorset/                       │ │   │   └── mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/
│   │   │   └── Contents.json                           │ │   │       ├── 1.json
│   │   ├── AppIcon.appiconset/                         │ │   │       ├── 2.json
│   │   │   ├── AppIcon.png                             │ │   │       ├── 3.json
│   │   │   └── Contents.json                           │ │   │       ├── 4.json
│   │   ├── NeonSunset.imageset/                        │ │   │       ├── 5.json
│   │   │   ├── Contents.json                           │ │   │       └── 6.json
│   │   │   └── neon-sunset.png                         │ │   ├── src/
│   │   ├── SoniqOrbit.imageset/                        │ │   │   ├── androidTest/
│   │   │   ├── Contents.json                           │ │   │   │   ├── assets/
│   │   │   └── soniq-orbit.png                         │ │   │   │   │   └── metadata/
│   │   └── Contents.json                               │ │   │   │   │       ├── album-no-cover.mp3
│   ├── Library/                                        │ │   │   │   │       ├── albumartist-only.flac
│   │   ├── Components/                                 │ │   │   │   │       ├── corrupt-fields.flac
│   │   │   ├── Album/                                  │ │   │   │   │       ├── invalid-front.flac
│   │   │   │   ├── AlbumCard.swift                     │ │   │   │   │       ├── multi-front.flac
│   │   │   │   ├── AlbumCoverImage.swift               │ │   │   │   │       ├── tagged.mp3
│   │   │   │   ├── AuroraAlbumCard.swift               │ │   │   │   │       └── untagged.flac
│   │   │   │   ├── EmbeddedArtworkView.swift           │ │   │   │   └── java/
│   │   │   │   ├── NeonAlbumCard.swift                 │ │   │   │       └── mx/
│   │   │   │   ├── SoniqAlbumArtwork.swift             │ │   │   │           └── musicalesdoris/
│   │   │   │   └── SoniqAlbumCard.swift                │ │   │   │               └── soniq/
│   │   │   ├── Artist/                                 │ │   │   │                   ├── library/
│   │   │   │   ├── ArtistAvatar.swift                  │ │   │   │                   │   ├── CatalogCollectionsTest.kt
│   │   │   │   ├── ArtistRow.swift                     │ │   │   │                   │   ├── CatalogMetadataTest.kt
│   │   │   │   ├── AuroraArtistRow.swift               │ │   │   │                   │   ├── CatalogMigrationTest.kt
│   │   │   │   ├── NeonArtistRow.swift                 │ │   │   │                   │   ├── CatalogPersistenceTest.kt
│   │   │   │   └── SoniqArtistRow.swift                │ │   │   │                   │   ├── LocalProfileStoreTest.kt
│   │   │   ├── Folder/                                 │ │   │   │                   │   ├── MediaStoreDiscoveryTest.kt
│   │   │   │   ├── AuroraFolderRow.swift               │ │   │   │                   │   ├── SafFolderImportTest.kt
│   │   │   │   ├── FolderRow.swift                     │ │   │   │                   │   └── SafRecoveryTest.kt
│   │   │   │   ├── NeonFolderRow.swift                 │ │   │   │                   ├── player/
│   │   │   │   └── SoniqFolderRow.swift                │ │   │   │                   │   └── PlaybackSessionTest.kt
│   │   │   ├── Genre/                                  │ │   │   │                   ├── SoniqNavigationTest.kt
│   │   │   │   ├── AuroraGenreRow.swift                │ │   │   │                   └── SoniqUiEvidence.kt
│   │   │   │   ├── GenreRow.swift                      │ │   │   ├── main/
│   │   │   │   ├── NeonGenreRow.swift                  │ │   │   │   ├── java/
│   │   │   │   └── SoniqGenreRow.swift                 │ │   │   │   │   └── mx/
│   │   │   ├── Header/                                 │ │   │   │   │       └── musicalesdoris/
│   │   │   │   ├── AppHeader.swift                     │ │   │   │   │           └── soniq/
│   │   │   │   ├── AuroraAppHeader.swift               │ │   │   │   │               ├── library/
│   │   │   │   ├── LibraryHeaderMenu.swift             │ │   │   │   │               │   ├── components/
│   │   │   │   ├── NeonAppHeader.swift                 │ │   │   │   │               │   │   ├── album/
│   │   │   │   ├── SoniqAppHeader.swift                │ │   │   │   │               │   │   │   ├── AlbumCard.kt
│   │   │   │   └── SoniqSettingsMenu.swift             │ │   │   │   │               │   │   │   ├── AlbumCoverImage.kt
│   │   │   ├── MiniPlayer/                             │ │   │   │   │               │   │   │   ├── EmbeddedArtworkView.kt
│   │   │   │   ├── AuroraMiniPlayer.swift              │ │   │   │   │               │   │   │   ├── SoniqAlbumArtwork.kt
│   │   │   │   ├── MiniPlayer.swift                    │ │   │   │   │               │   │   │   └── SoniqAlbumCard.kt
│   │   │   │   ├── MiniPlayerContent.swift             │ │   │   │   │               │   │   ├── artist/
│   │   │   │   ├── NeonMiniPlayer.swift                │ │   │   │   │               │   │   │   ├── ArtistAvatar.kt
│   │   │   │   └── SoniqMiniPlayer.swift               │ │   │   │   │               │   │   │   ├── ArtistRow.kt
│   │   │   ├── Navigation/                             │ │   │   │   │               │   │   │   └── SoniqArtistRow.kt
│   │   │   │   ├── AuroraSectionNavigation.swift       │ │   │   │   │               │   │   ├── folder/
│   │   │   │   ├── LibrarySectionNavigation.swift      │ │   │   │   │               │   │   │   ├── FolderRow.kt
│   │   │   │   ├── NeonSectionNavigation.swift         │ │   │   │   │               │   │   │   └── SoniqFolderRow.kt
│   │   │   │   ├── SegmentedSectionNavigation.swift    │ │   │   │   │               │   │   ├── genre/
│   │   │   │   └── SoniqSectionNavigation.swift        │ │   │   │   │               │   │   │   ├── GenreRow.kt
│   │   │   ├── Playlist/                               │ │   │   │   │               │   │   │   └── SoniqGenreRow.kt
│   │   │   │   ├── AuroraPlaylistRow.swift             │ │   │   │   │               │   │   ├── header/
│   │   │   │   ├── NeonPlaylistRow.swift               │ │   │   │   │               │   │   │   ├── AppHeader.kt
│   │   │   │   ├── PlaylistCoverImage.swift            │ │   │   │   │               │   │   │   ├── LibraryHeaderMenu.kt
│   │   │   │   ├── PlaylistRow.swift                   │ │   │   │   │               │   │   │   ├── SoniqAppHeader.kt
│   │   │   │   ├── SoniqPlaylistArtwork.swift          │ │   │   │   │               │   │   │   └── SoniqSettingsMenu.kt
│   │   │   │   └── SoniqPlaylistRow.swift              │ │   │   │   │               │   │   ├── miniplayer/
│   │   │   └── Song/                                   │ │   │   │   │               │   │   │   ├── AuroraMiniPlayer.kt
│   │   │       ├── AuroraSongRow.swift                 │ │   │   │   │               │   │   │   ├── MiniPlayer.kt
│   │   │       ├── NeonSongRow.swift                   │ │   │   │   │               │   │   │   ├── MiniPlayerContent.kt
│   │   │       ├── SongRow.swift                       │ │   │   │   │               │   │   │   ├── NeonMiniPlayer.kt
│   │   │       ├── SongRowActions.swift                │ │   │   │   │               │   │   │   └── SoniqMiniPlayer.kt
│   │   │       ├── SoniqSongArtwork.swift              │ │   │   │   │               │   │   ├── navigation/
│   │   │       └── SoniqSongRow.swift                  │ │   │   │   │               │   │   │   ├── LibrarySectionNavigation.kt
│   │   ├── Sections/                                   │ │   │   │   │               │   │   │   └── SoniqSectionNavigation.kt
│   │   │   ├── Albums/                                 │ │   │   │   │               │   │   ├── playlist/
│   │   │   │   ├── AlbumDetailView.swift               │ │   │   │   │               │   │   │   ├── PlaylistCoverImage.kt
│   │   │   │   ├── AlbumsView.swift                    │ │   │   │   │               │   │   │   ├── PlaylistRow.kt
│   │   │   │   ├── SoniqAlbumDetailView.swift          │ │   │   │   │               │   │   │   ├── SoniqPlaylistArtwork.kt
│   │   │   │   ├── SoniqAlbumsView.swift               │ │   │   │   │               │   │   │   └── SoniqPlaylistRow.kt
│   │   │   │   ├── StandardAlbumDetailView.swift       │ │   │   │   │               │   │   └── song/
│   │   │   │   └── StandardAlbumsView.swift            │ │   │   │   │               │   │       ├── SongRow.kt
│   │   │   ├── Artists/                                │ │   │   │   │               │   │       ├── SongRowActions.kt
│   │   │   │   ├── ArtistDetailView.swift              │ │   │   │   │               │   │       ├── SoniqSongArtwork.kt
│   │   │   │   ├── ArtistsView.swift                   │ │   │   │   │               │   │       └── SoniqSongRow.kt
│   │   │   │   ├── SoniqArtistDetailView.swift         │ │   │   │   │               │   ├── sections/
│   │   │   │   ├── SoniqArtistsView.swift              │ │   │   │   │               │   │   ├── albums/
│   │   │   │   ├── StandardArtistDetailView.swift      │ │   │   │   │               │   │   │   ├── AlbumDetailView.kt
│   │   │   │   └── StandardArtistsView.swift           │ │   │   │   │               │   │   │   ├── AlbumsView.kt
│   │   │   ├── Favorites/                              │ │   │   │   │               │   │   │   ├── SoniqAlbumDetailView.kt
│   │   │   │   ├── FavoritesView.swift                 │ │   │   │   │               │   │   │   └── SoniqAlbumsView.kt
│   │   │   │   ├── SoniqFavoritesActions.swift         │ │   │   │   │               │   │   ├── artists/
│   │   │   │   ├── SoniqFavoritesCover.swift           │ │   │   │   │               │   │   │   ├── ArtistDetailView.kt
│   │   │   │   ├── SoniqFavoritesHeading.swift         │ │   │   │   │               │   │   │   ├── ArtistsView.kt
│   │   │   │   ├── SoniqFavoritesHero.swift            │ │   │   │   │               │   │   │   ├── SoniqArtistDetailView.kt
│   │   │   │   ├── SoniqFavoritesView.swift            │ │   │   │   │               │   │   │   └── SoniqArtistsView.kt
│   │   │   │   └── StandardFavoritesView.swift         │ │   │   │   │               │   │   ├── favorites/
│   │   │   ├── Folders/                                │ │   │   │   │               │   │   │   ├── FavoritesView.kt
│   │   │   │   ├── FolderDetailView.swift              │ │   │   │   │               │   │   │   ├── SoniqFavoritesActions.kt
│   │   │   │   ├── FoldersView.swift                   │ │   │   │   │               │   │   │   ├── SoniqFavoritesCover.kt
│   │   │   │   ├── SoniqFolderDetailView.swift         │ │   │   │   │               │   │   │   ├── SoniqFavoritesHeading.kt
│   │   │   │   ├── SoniqFoldersView.swift              │ │   │   │   │               │   │   │   ├── SoniqFavoritesHero.kt
│   │   │   │   ├── StandardFolderDetailView.swift      │ │   │   │   │               │   │   │   └── SoniqFavoritesView.kt
│   │   │   │   └── StandardFoldersView.swift           │ │   │   │   │               │   │   ├── folders/
│   │   │   ├── Genres/                                 │ │   │   │   │               │   │   │   ├── FolderDetailView.kt
│   │   │   │   ├── GenreDetailView.swift               │ │   │   │   │               │   │   │   ├── FoldersView.kt
│   │   │   │   ├── GenresView.swift                    │ │   │   │   │               │   │   │   ├── SoniqFolderDetailView.kt
│   │   │   │   ├── SoniqGenreDetailView.swift          │ │   │   │   │               │   │   │   └── SoniqFoldersView.kt
│   │   │   │   ├── SoniqGenresView.swift               │ │   │   │   │               │   │   ├── genres/
│   │   │   │   ├── StandardGenreDetailView.swift       │ │   │   │   │               │   │   │   ├── GenreDetailView.kt
│   │   │   │   └── StandardGenresView.swift            │ │   │   │   │               │   │   │   ├── GenresView.kt
│   │   │   ├── Playlists/                              │ │   │   │   │               │   │   │   ├── SoniqGenreDetailView.kt
│   │   │   │   ├── PlaylistDetailView.swift            │ │   │   │   │               │   │   │   └── SoniqGenresView.kt
│   │   │   │   ├── PlaylistEditorView.swift            │ │   │   │   │               │   │   ├── playlists/
│   │   │   │   ├── PlaylistsView.swift                 │ │   │   │   │               │   │   │   ├── PlaylistDetailView.kt
│   │   │   │   ├── SoniqPlaylistDetailView.swift       │ │   │   │   │               │   │   │   ├── PlaylistEditorView.kt
│   │   │   │   ├── SoniqPlaylistEditorView.swift       │ │   │   │   │               │   │   │   ├── PlaylistsView.kt
│   │   │   │   ├── SoniqPlaylistsView.swift            │ │   │   │   │               │   │   │   ├── SoniqPlaylistDetailView.kt
│   │   │   │   ├── StandardPlaylistDetailView.swift    │ │   │   │   │               │   │   │   ├── SoniqPlaylistEditorView.kt
│   │   │   │   ├── StandardPlaylistEditorView.swift    │ │   │   │   │               │   │   │   └── SoniqPlaylistsView.kt
│   │   │   │   └── StandardPlaylistsView.swift         │ │   │   │   │               │   │   ├── profile/
│   │   │   ├── Profile/                                │ │   │   │   │               │   │   │   ├── LocalProfileStore.kt
│   │   │   │   ├── LocalProfileStore.swift             │ │   │   │   │               │   │   │   ├── ProfileAvatar.kt
│   │   │   │   ├── ProfileAvatar.swift                 │ │   │   │   │               │   │   │   ├── ProfileEditorView.kt
│   │   │   │   ├── ProfileEditorView.swift             │ │   │   │   │               │   │   │   └── SoniqProfileView.kt
│   │   │   │   ├── SoniqProfileView.swift              │ │   │   │   │               │   │   ├── songs/
│   │   │   │   └── StandardProfileView.swift           │ │   │   │   │               │   │   │   ├── SongsView.kt
│   │   │   ├── Songs/                                  │ │   │   │   │               │   │   │   ├── SoniqCollectionHeading.kt
│   │   │   │   ├── SongsView.swift                     │ │   │   │   │               │   │   │   ├── SoniqLibraryStatsCard.kt
│   │   │   │   ├── SoniqCollectionHeading.swift        │ │   │   │   │               │   │   │   ├── SoniqSongSearchField.kt
│   │   │   │   ├── SoniqLibraryStatsCard.swift         │ │   │   │   │               │   │   │   └── SoniqSongsView.kt
│   │   │   │   ├── SoniqSongSearchField.swift          │ │   │   │   │               │   │   ├── EqualizerInfoView.kt
│   │   │   │   ├── SoniqSongsView.swift                │ │   │   │   │               │   │   ├── LibraryCollectionContent.kt
│   │   │   │   └── StandardSongsView.swift             │ │   │   │   │               │   │   ├── LibraryEmptySectionView.kt
│   │   │   ├── EqualizerInfoView.swift                 │ │   │   │   │               │   │   └── LocalProfileView.kt
│   │   │   ├── LibraryEmptySectionView.swift           │ │   │   │   │               │   ├── DeviceMusicDiscovery.kt
│   │   │   └── LocalProfileView.swift                  │ │   │   │   │               │   ├── FLACMetadataReader.kt
│   │   ├── FLACMetadataReader.swift                    │ │   │   │   │               │   ├── FolderImportCoordinator.kt
│   │   ├── LibraryModels.swift                         │ │   │   │   │               │   ├── LibraryModels.kt
│   │   ├── LibraryView.swift                           │ │   │   │   │               │   ├── LibraryView.kt
│   │   ├── Song.swift                                  │ │   │   │   │               │   ├── LibraryViewModel.kt
│   │   ├── SongLibrary.swift                           │ │   │   │   │               │   ├── MediaCatalogReconciler.kt
│   │   └── SongNameParser.swift                        │ │   │   │   │               │   ├── Song.kt
│   ├── Player/                                         │ │   │   │   │               │   ├── SongDocumentImporter.kt
│   │   ├── Soniq/                                      │ │   │   │   │               │   ├── SongLibrary.kt
│   │   │   ├── SoniqPlayerArtwork.swift                │ │   │   │   │               │   ├── SongNameParser.kt
│   │   │   ├── SoniqPlayerHeader.swift                 │ │   │   │   │               │   ├── SoniqDeviceMusicPermission.kt
│   │   │   ├── SoniqPlayerView.swift                   │ │   │   │   │               │   └── SoniqFolderImport.kt
│   │   │   ├── SoniqQueueCard.swift                    │ │   │   │   │               ├── platform/
│   │   │   ├── SoniqQueueView.swift                    │ │   │   │   │               │   ├── documents/
│   │   │   └── SoniqTransportControls.swift            │ │   │   │   │               │   │   ├── AudioDocumentAccess.kt
│   │   ├── AirPlayRoutePicker.swift                    │ │   │   │   │               │   │   ├── AudioTreeAccess.kt
│   │   ├── AudioPlayerService.swift                    │ │   │   │   │               │   │   └── SafGrants.kt
│   │   ├── NowPlayingController.swift                  │ │   │   │   │               │   ├── media/
│   │   ├── PlaybackProgressSlider.swift                │ │   │   │   │               │   │   ├── AudioMetadataAccess.kt
│   │   ├── PlayerView.swift                            │ │   │   │   │               │   │   ├── AudioOutputAction.kt
│   │   ├── PlayerViewModel.swift                       │ │   │   │   │               │   │   ├── MediaSessionConnection.kt
│   │   └── ThemedPlayerView.swift                      │ │   │   │   │               │   │   ├── MediaStoreAudioAccess.kt
│   ├── Themes/                                         │ │   │   │   │               │   │   └── ProfilePhotoAccess.kt
│   │   ├── LibraryComponent.swift                      │ │   │   │   │               │   ├── storage/
│   │   ├── PlayerTheme.swift                           │ │   │   │   │               │   │   ├── ArtworkFiles.kt
│   │   ├── ThemeArtworkView.swift                      │ │   │   │   │               │   │   ├── CatalogDao.kt
│   │   ├── ThemePickerView.swift                       │ │   │   │   │               │   │   ├── CatalogEntities.kt
│   │   └── ThemeStore.swift                            │ │   │   │   │               │   │   ├── MediaCatalogDao.kt
│   ├── ARCHITECTURE.md                                 │ │   │   │   │               │   │   ├── PlaylistDao.kt
│   ├── ContentView.swift                               │ │   │   │   │               │   │   ├── SafTreeDao.kt
│   └── MyApp.swift                                     │ │   │   │   │               │   │   ├── SoniqDatabase.kt
├── ReproductorLocal.xcodeproj/                         │ │   │   │   │               │   │   └── SoniqPreferences.kt
│   ├── project.xcworkspace/                            │ │   │   │   │               │   ├── ui/
│   │   └── contents.xcworkspacedata                    │ │   │   │   │               │   │   ├── PlayerVerticalDrag.kt
│   └── project.pbxproj                                 │ │   │   │   │               │   │   ├── SoniqClickable.kt
├── .gitignore                                          │ │   │   │   │               │   │   ├── SoniqLibraryControls.kt
└── Info.plist                                          │ │   │   │   │               │   │   ├── SoniqPageSheet.kt
                                                        │ │   │   │   │               │   │   └── SoniqUiTags.kt
                                                        │ │   │   │   │               │   └── AppContainer.kt
                                                        │ │   │   │   │               ├── player/
                                                        │ │   │   │   │               │   ├── soniq/
                                                        │ │   │   │   │               │   │   ├── SoniqPlayerArtwork.kt
                                                        │ │   │   │   │               │   │   ├── SoniqPlayerHeader.kt
                                                        │ │   │   │   │               │   │   ├── SoniqPlayerView.kt
                                                        │ │   │   │   │               │   │   ├── SoniqQueueCard.kt
                                                        │ │   │   │   │               │   │   ├── SoniqQueueView.kt
                                                        │ │   │   │   │               │   │   └── SoniqTransportControls.kt
                                                        │ │   │   │   │               │   ├── AudioPlayerService.kt
                                                        │ │   │   │   │               │   ├── NowPlayingController.kt
                                                        │ │   │   │   │               │   ├── PlaybackProgressSlider.kt
                                                        │ │   │   │   │               │   ├── PlaybackQueue.kt
                                                        │ │   │   │   │               │   ├── PlayerView.kt
                                                        │ │   │   │   │               │   ├── PlayerViewModel.kt
                                                        │ │   │   │   │               │   └── ThemedPlayerView.kt
                                                        │ │   │   │   │               ├── themes/
                                                        │ │   │   │   │               │   ├── LibraryComponent.kt
                                                        │ │   │   │   │               │   ├── PlayerTheme.kt
                                                        │ │   │   │   │               │   ├── ThemeArtworkView.kt
                                                        │ │   │   │   │               │   ├── ThemePickerView.kt
                                                        │ │   │   │   │               │   ├── ThemePreviewView.kt
                                                        │ │   │   │   │               │   └── ThemeStore.kt
                                                        │ │   │   │   │               ├── ContentView.kt
                                                        │ │   │   │   │               └── MainActivity.kt
                                                        │ │   │   │   ├── res/
                                                        │ │   │   │   │   ├── drawable-nodpi/
                                                        │ │   │   │   │   │   ├── theme_neon_sunset.jpg
                                                        │ │   │   │   │   │   ├── theme_neon_sunset_preview.jpg
                                                        │ │   │   │   │   │   └── theme_soniq_orbit.jpg
                                                        │ │   │   │   │   ├── mipmap-xxxhdpi/
                                                        │ │   │   │   │   │   └── ic_launcher.png
                                                        │ │   │   │   │   └── values/
                                                        │ │   │   │   │       └── strings.xml
                                                        │ │   │   │   └── AndroidManifest.xml
                                                        │ │   │   └── test/
                                                        │ │   │       └── java/
                                                        │ │   │           └── mx/
                                                        │ │   │               └── musicalesdoris/
                                                        │ │   │                   └── soniq/
                                                        │ │   │                       ├── library/
                                                        │ │   │                       │   ├── FullFingerprintTest.kt
                                                        │ │   │                       │   ├── MediaStoreAudioEligibilityTest.kt
                                                        │ │   │                       │   ├── PlaylistTitleTest.kt
                                                        │ │   │                       │   └── SongNameParserTest.kt
                                                        │ │   │                       └── player/
                                                        │ │   │                           ├── PlaybackPresentationTest.kt
                                                        │ │   │                           └── PlaybackQueueTest.kt
                                                        │ │   └── build.gradle.kts
                                                        │ ├── design-reference/
                                                        │ │   └── ios/
                                                        │ │       └── soniq/
                                                        │ │           ├── 01-player.webp
                                                        │ │           ├── 02-mini-player.webp
                                                        │ │           ├── 03-audio-output.webp
                                                        │ │           ├── 04-songs.webp
                                                        │ │           ├── 05-favorites.webp
                                                        │ │           ├── 06-playlists.webp
                                                        │ │           ├── 07-albums.webp
                                                        │ │           ├── 08-artists.webp
                                                        │ │           ├── 09-genres.webp
                                                        │ │           ├── 10-folders.webp
                                                        │ │           ├── 11-queue.webp
                                                        │ │           ├── 12-create-playlist.webp
                                                        │ │           ├── 13-edit-playlist.webp
                                                        │ │           ├── 14-album-detail.webp
                                                        │ │           ├── 15-artist-detail.webp
                                                        │ │           └── SONIQ-iOS-referencias.zip
                                                        │ ├── gradle/
                                                        │ │   └── wrapper/
                                                        │ │       ├── gradle-wrapper.jar
                                                        │ │       └── gradle-wrapper.properties
                                                        │ ├── .gitattributes
                                                        │ ├── .gitignore
                                                        │ ├── AGENTS.md
                                                        │ ├── ARCHITECTURE.md
                                                        │ ├── build.gradle.kts
                                                        │ ├── CONTRIBUTING.md
                                                        │ ├── DESIGN_SYSTEM.md
                                                        │ ├── FINAL_ARCHITECTURE_MATRIX.md
                                                        │ ├── FINAL_AUDIT_REPORT.md
                                                        │ ├── FINAL_FUNCTIONAL_COVERAGE.md
                                                        │ ├── FINAL_ROADMAP.md
                                                        │ ├── FINAL_VISUAL_AUDIT.md
                                                        │ ├── gradle.properties
                                                        │ ├── gradlew
                                                        │ ├── gradlew.bat
                                                        │ ├── IOS_ANDROID_PARITY.md
                                                        │ ├── IOS_ANDROID_PARITY_FINAL_AUDIT.md
                                                        │ ├── IOS_AUDIT_REPORT.md
                                                        │ ├── PENDING_TASKS.md
                                                        │ ├── ROADMAP.md
                                                        │ ├── settings.gradle.kts
                                                        │ ├── STAGE_1_REPORT.md
                                                        │ ├── STAGE_2_REPORT.md
                                                        │ ├── STAGE_3_1_REPORT.md
                                                        │ ├── STAGE_3_2_REPORT.md
                                                        │ ├── STAGE_3_REPORT.md
                                                        │ ├── STAGE_4_REPORT.md
                                                        │ ├── STAGE_5_1_1_REPORT.md
                                                        │ ├── STAGE_5_1_REPORT.md
                                                        │ ├── STAGE_5_2_REPORT.md
                                                        │ ├── STAGE_5_3_REPORT.md
                                                        │ ├── STAGE_6_1_AUDIT_REPORT.md
                                                        │ ├── STAGE_6_1_B_1_BUG_FIX_REPORT.md
                                                        │ ├── STAGE_6_1_B_1_GESTURES_REPORT.md
                                                        │ ├── STAGE_6_1_B_1_QA_REPORT.md
                                                        │ ├── STAGE_6_1_B_1_REPORT.md
                                                        │ ├── STAGE_6_1_B_QA_REPORT.md
                                                        │ ├── STAGE_6_1_B_REPORT.md
                                                        │ ├── STAGE_6_1_CORRECTION_PLAN.md
                                                        │ └── SWIFT_KOTLIN_COMPARATIVE_TREE.md
```
