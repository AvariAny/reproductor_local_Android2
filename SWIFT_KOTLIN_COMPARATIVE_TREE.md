# Árbol comparativo Swift–Kotlin

Árboles de los archivos versionados y de los entregables/código presentes en el árbol de trabajo de Android 6.1 B, incluyendo recursos, configuración, documentación y pruebas. Los niveles son reales. Los subárboles se ordenan de forma independiente; la alineación de dos renglones no indica que sean equivalentes. Examen nominal y redistribución de responsabilidades en la [matriz final](FINAL_ARCHITECTURE_MATRIX.md).

iOS **141 archivos** · Android **210 archivos**. El APK y demás artefactos ignorados están enumerados en el [informe 6.1 B](STAGE_6_1_B_REPORT.md).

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
│   │   │   │   ├── SoniqAppHeader.swift                │ │   │   │   │               │   │   │   ├── EmbeddedArtworkView.kt
│   │   │   │   └── SoniqSettingsMenu.swift             │ │   │   │   │               │   │   │   ├── SoniqAlbumArtwork.kt
│   │   │   ├── MiniPlayer/                             │ │   │   │   │               │   │   │   └── SoniqAlbumCard.kt
│   │   │   │   ├── AuroraMiniPlayer.swift              │ │   │   │   │               │   │   ├── artist/
│   │   │   │   ├── MiniPlayer.swift                    │ │   │   │   │               │   │   │   ├── ArtistAvatar.kt
│   │   │   │   ├── MiniPlayerContent.swift             │ │   │   │   │               │   │   │   └── SoniqArtistRow.kt
│   │   │   │   ├── NeonMiniPlayer.swift                │ │   │   │   │               │   │   ├── folder/
│   │   │   │   └── SoniqMiniPlayer.swift               │ │   │   │   │               │   │   │   ├── FolderRow.kt
│   │   │   ├── Navigation/                             │ │   │   │   │               │   │   │   └── SoniqFolderRow.kt
│   │   │   │   ├── AuroraSectionNavigation.swift       │ │   │   │   │               │   │   ├── genre/
│   │   │   │   ├── LibrarySectionNavigation.swift      │ │   │   │   │               │   │   │   ├── GenreRow.kt
│   │   │   │   ├── NeonSectionNavigation.swift         │ │   │   │   │               │   │   │   └── SoniqGenreRow.kt
│   │   │   │   ├── SegmentedSectionNavigation.swift    │ │   │   │   │               │   │   ├── header/
│   │   │   │   └── SoniqSectionNavigation.swift        │ │   │   │   │               │   │   │   ├── AppHeader.kt
│   │   │   ├── Playlist/                               │ │   │   │   │               │   │   │   ├── LibraryHeaderMenu.kt
│   │   │   │   ├── AuroraPlaylistRow.swift             │ │   │   │   │               │   │   │   ├── SoniqAppHeader.kt
│   │   │   │   ├── NeonPlaylistRow.swift               │ │   │   │   │               │   │   │   └── SoniqSettingsMenu.kt
│   │   │   │   ├── PlaylistCoverImage.swift            │ │   │   │   │               │   │   ├── miniplayer/
│   │   │   │   ├── PlaylistRow.swift                   │ │   │   │   │               │   │   │   ├── AuroraMiniPlayer.kt
│   │   │   │   ├── SoniqPlaylistArtwork.swift          │ │   │   │   │               │   │   │   ├── MiniPlayer.kt
│   │   │   │   └── SoniqPlaylistRow.swift              │ │   │   │   │               │   │   │   ├── MiniPlayerContent.kt
│   │   │   └── Song/                                   │ │   │   │   │               │   │   │   ├── NeonMiniPlayer.kt
│   │   │       ├── AuroraSongRow.swift                 │ │   │   │   │               │   │   │   └── SoniqMiniPlayer.kt
│   │   │       ├── NeonSongRow.swift                   │ │   │   │   │               │   │   ├── navigation/
│   │   │       ├── SongRow.swift                       │ │   │   │   │               │   │   │   └── SoniqSectionNavigation.kt
│   │   │       ├── SongRowActions.swift                │ │   │   │   │               │   │   ├── playlist/
│   │   │       ├── SoniqSongArtwork.swift              │ │   │   │   │               │   │   │   ├── PlaylistCoverImage.kt
│   │   │       └── SoniqSongRow.swift                  │ │   │   │   │               │   │   │   ├── PlaylistRow.kt
│   │   ├── Sections/                                   │ │   │   │   │               │   │   │   ├── SoniqPlaylistArtwork.kt
│   │   │   ├── Albums/                                 │ │   │   │   │               │   │   │   └── SoniqPlaylistRow.kt
│   │   │   │   ├── AlbumDetailView.swift               │ │   │   │   │               │   │   └── song/
│   │   │   │   ├── AlbumsView.swift                    │ │   │   │   │               │   │       ├── SongRowActions.kt
│   │   │   │   ├── SoniqAlbumDetailView.swift          │ │   │   │   │               │   │       ├── SoniqSongArtwork.kt
│   │   │   │   ├── SoniqAlbumsView.swift               │ │   │   │   │               │   │       └── SoniqSongRow.kt
│   │   │   │   ├── StandardAlbumDetailView.swift       │ │   │   │   │               │   ├── sections/
│   │   │   │   └── StandardAlbumsView.swift            │ │   │   │   │               │   │   ├── albums/
│   │   │   ├── Artists/                                │ │   │   │   │               │   │   │   ├── AlbumDetailView.kt
│   │   │   │   ├── ArtistDetailView.swift              │ │   │   │   │               │   │   │   ├── AlbumsView.kt
│   │   │   │   ├── ArtistsView.swift                   │ │   │   │   │               │   │   │   ├── SoniqAlbumDetailView.kt
│   │   │   │   ├── SoniqArtistDetailView.swift         │ │   │   │   │               │   │   │   └── SoniqAlbumsView.kt
│   │   │   │   ├── SoniqArtistsView.swift              │ │   │   │   │               │   │   ├── artists/
│   │   │   │   ├── StandardArtistDetailView.swift      │ │   │   │   │               │   │   │   ├── ArtistDetailView.kt
│   │   │   │   └── StandardArtistsView.swift           │ │   │   │   │               │   │   │   ├── ArtistsView.kt
│   │   │   ├── Favorites/                              │ │   │   │   │               │   │   │   ├── SoniqArtistDetailView.kt
│   │   │   │   ├── FavoritesView.swift                 │ │   │   │   │               │   │   │   └── SoniqArtistsView.kt
│   │   │   │   ├── SoniqFavoritesActions.swift         │ │   │   │   │               │   │   ├── favorites/
│   │   │   │   ├── SoniqFavoritesCover.swift           │ │   │   │   │               │   │   │   ├── SoniqFavoritesActions.kt
│   │   │   │   ├── SoniqFavoritesHeading.swift         │ │   │   │   │               │   │   │   ├── SoniqFavoritesCover.kt
│   │   │   │   ├── SoniqFavoritesHero.swift            │ │   │   │   │               │   │   │   ├── SoniqFavoritesHeading.kt
│   │   │   │   ├── SoniqFavoritesView.swift            │ │   │   │   │               │   │   │   ├── SoniqFavoritesHero.kt
│   │   │   │   └── StandardFavoritesView.swift         │ │   │   │   │               │   │   │   └── SoniqFavoritesView.kt
│   │   │   ├── Folders/                                │ │   │   │   │               │   │   ├── folders/
│   │   │   │   ├── FolderDetailView.swift              │ │   │   │   │               │   │   │   ├── FolderDetailView.kt
│   │   │   │   ├── FoldersView.swift                   │ │   │   │   │               │   │   │   ├── FoldersView.kt
│   │   │   │   ├── SoniqFolderDetailView.swift         │ │   │   │   │               │   │   │   ├── SoniqFolderDetailView.kt
│   │   │   │   ├── SoniqFoldersView.swift              │ │   │   │   │               │   │   │   └── SoniqFoldersView.kt
│   │   │   │   ├── StandardFolderDetailView.swift      │ │   │   │   │               │   │   ├── genres/
│   │   │   │   └── StandardFoldersView.swift           │ │   │   │   │               │   │   │   ├── GenreDetailView.kt
│   │   │   ├── Genres/                                 │ │   │   │   │               │   │   │   ├── GenresView.kt
│   │   │   │   ├── GenreDetailView.swift               │ │   │   │   │               │   │   │   ├── SoniqGenreDetailView.kt
│   │   │   │   ├── GenresView.swift                    │ │   │   │   │               │   │   │   └── SoniqGenresView.kt
│   │   │   │   ├── SoniqGenreDetailView.swift          │ │   │   │   │               │   │   ├── playlists/
│   │   │   │   ├── SoniqGenresView.swift               │ │   │   │   │               │   │   │   ├── PlaylistDetailView.kt
│   │   │   │   ├── StandardGenreDetailView.swift       │ │   │   │   │               │   │   │   ├── PlaylistEditorView.kt
│   │   │   │   └── StandardGenresView.swift            │ │   │   │   │               │   │   │   ├── PlaylistsView.kt
│   │   │   ├── Playlists/                              │ │   │   │   │               │   │   │   ├── SoniqPlaylistDetailView.kt
│   │   │   │   ├── PlaylistDetailView.swift            │ │   │   │   │               │   │   │   ├── SoniqPlaylistEditorView.kt
│   │   │   │   ├── PlaylistEditorView.swift            │ │   │   │   │               │   │   │   └── SoniqPlaylistsView.kt
│   │   │   │   ├── PlaylistsView.swift                 │ │   │   │   │               │   │   ├── profile/
│   │   │   │   ├── SoniqPlaylistDetailView.swift       │ │   │   │   │               │   │   │   ├── LocalProfileStore.kt
│   │   │   │   ├── SoniqPlaylistEditorView.swift       │ │   │   │   │               │   │   │   ├── ProfileAvatar.kt
│   │   │   │   ├── SoniqPlaylistsView.swift            │ │   │   │   │               │   │   │   ├── ProfileEditorView.kt
│   │   │   │   ├── StandardPlaylistDetailView.swift    │ │   │   │   │               │   │   │   └── SoniqProfileView.kt
│   │   │   │   ├── StandardPlaylistEditorView.swift    │ │   │   │   │               │   │   ├── songs/
│   │   │   │   └── StandardPlaylistsView.swift         │ │   │   │   │               │   │   │   ├── SoniqCollectionHeading.kt
│   │   │   ├── Profile/                                │ │   │   │   │               │   │   │   ├── SoniqLibraryStatsCard.kt
│   │   │   │   ├── LocalProfileStore.swift             │ │   │   │   │               │   │   │   ├── SoniqSongSearchField.kt
│   │   │   │   ├── ProfileAvatar.swift                 │ │   │   │   │               │   │   │   └── SoniqSongsView.kt
│   │   │   │   ├── ProfileEditorView.swift             │ │   │   │   │               │   │   ├── EqualizerInfoView.kt
│   │   │   │   ├── SoniqProfileView.swift              │ │   │   │   │               │   │   ├── LibraryCollectionContent.kt
│   │   │   │   └── StandardProfileView.swift           │ │   │   │   │               │   │   ├── LibraryEmptySectionView.kt
│   │   │   ├── Songs/                                  │ │   │   │   │               │   │   └── LocalProfileView.kt
│   │   │   │   ├── SongsView.swift                     │ │   │   │   │               │   ├── DeviceMusicDiscovery.kt
│   │   │   │   ├── SoniqCollectionHeading.swift        │ │   │   │   │               │   ├── FLACMetadataReader.kt
│   │   │   │   ├── SoniqLibraryStatsCard.swift         │ │   │   │   │               │   ├── FolderImportCoordinator.kt
│   │   │   │   ├── SoniqSongSearchField.swift          │ │   │   │   │               │   ├── LibraryModels.kt
│   │   │   │   ├── SoniqSongsView.swift                │ │   │   │   │               │   ├── LibraryView.kt
│   │   │   │   └── StandardSongsView.swift             │ │   │   │   │               │   ├── LibraryViewModel.kt
│   │   │   ├── EqualizerInfoView.swift                 │ │   │   │   │               │   ├── MediaCatalogReconciler.kt
│   │   │   ├── LibraryEmptySectionView.swift           │ │   │   │   │               │   ├── Song.kt
│   │   │   └── LocalProfileView.swift                  │ │   │   │   │               │   ├── SongDocumentImporter.kt
│   │   ├── FLACMetadataReader.swift                    │ │   │   │   │               │   ├── SongLibrary.kt
│   │   ├── LibraryModels.swift                         │ │   │   │   │               │   ├── SongNameParser.kt
│   │   ├── LibraryView.swift                           │ │   │   │   │               │   ├── SoniqDeviceMusicPermission.kt
│   │   ├── Song.swift                                  │ │   │   │   │               │   └── SoniqFolderImport.kt
│   │   ├── SongLibrary.swift                           │ │   │   │   │               ├── platform/
│   │   └── SongNameParser.swift                        │ │   │   │   │               │   ├── documents/
│   ├── Player/                                         │ │   │   │   │               │   │   ├── AudioDocumentAccess.kt
│   │   ├── Soniq/                                      │ │   │   │   │               │   │   ├── AudioTreeAccess.kt
│   │   │   ├── SoniqPlayerArtwork.swift                │ │   │   │   │               │   │   └── SafGrants.kt
│   │   │   ├── SoniqPlayerHeader.swift                 │ │   │   │   │               │   ├── media/
│   │   │   ├── SoniqPlayerView.swift                   │ │   │   │   │               │   │   ├── AudioMetadataAccess.kt
│   │   │   ├── SoniqQueueCard.swift                    │ │   │   │   │               │   │   ├── AudioOutputAction.kt
│   │   │   ├── SoniqQueueView.swift                    │ │   │   │   │               │   │   ├── MediaSessionConnection.kt
│   │   │   └── SoniqTransportControls.swift            │ │   │   │   │               │   │   ├── MediaStoreAudioAccess.kt
│   │   ├── AirPlayRoutePicker.swift                    │ │   │   │   │               │   │   └── ProfilePhotoAccess.kt
│   │   ├── AudioPlayerService.swift                    │ │   │   │   │               │   ├── storage/
│   │   ├── NowPlayingController.swift                  │ │   │   │   │               │   │   ├── ArtworkFiles.kt
│   │   ├── PlaybackProgressSlider.swift                │ │   │   │   │               │   │   ├── CatalogDao.kt
│   │   ├── PlayerView.swift                            │ │   │   │   │               │   │   ├── CatalogEntities.kt
│   │   ├── PlayerViewModel.swift                       │ │   │   │   │               │   │   ├── MediaCatalogDao.kt
│   │   └── ThemedPlayerView.swift                      │ │   │   │   │               │   │   ├── PlaylistDao.kt
│   ├── Themes/                                         │ │   │   │   │               │   │   ├── SafTreeDao.kt
│   │   ├── LibraryComponent.swift                      │ │   │   │   │               │   │   ├── SoniqDatabase.kt
│   │   ├── PlayerTheme.swift                           │ │   │   │   │               │   │   └── SoniqPreferences.kt
│   │   ├── ThemeArtworkView.swift                      │ │   │   │   │               │   ├── ui/
│   │   ├── ThemePickerView.swift                       │ │   │   │   │               │   │   ├── SoniqClickable.kt
│   │   └── ThemeStore.swift                            │ │   │   │   │               │   │   ├── SoniqLibraryControls.kt
│   ├── ARCHITECTURE.md                                 │ │   │   │   │               │   │   ├── SoniqPageSheet.kt
│   ├── ContentView.swift                               │ │   │   │   │               │   │   └── SoniqUiTags.kt
│   └── MyApp.swift                                     │ │   │   │   │               │   └── AppContainer.kt
├── ReproductorLocal.xcodeproj/                         │ │   │   │   │               ├── player/
│   ├── project.xcworkspace/                            │ │   │   │   │               │   ├── soniq/
│   │   └── contents.xcworkspacedata                    │ │   │   │   │               │   │   ├── SoniqPlayerArtwork.kt
│   └── project.pbxproj                                 │ │   │   │   │               │   │   ├── SoniqPlayerHeader.kt
├── .gitignore                                          │ │   │   │   │               │   │   ├── SoniqPlayerView.kt
└── Info.plist                                          │ │   │   │   │               │   │   ├── SoniqQueueCard.kt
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
                                                        │ ├── STAGE_6_1_B_QA_REPORT.md
                                                        │ ├── STAGE_6_1_B_REPORT.md
                                                        │ ├── STAGE_6_1_CORRECTION_PLAN.md
                                                        │ └── SWIFT_KOTLIN_COMPARATIVE_TREE.md
```

