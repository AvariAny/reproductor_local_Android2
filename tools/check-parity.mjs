// Comprobación local. Solo lectura de archivos de proyecto, salida por consola.
import { readdirSync, readFileSync } from 'node:fs'
import { createHash } from 'node:crypto'
import { resolve, dirname, basename } from 'node:path'
import { fileURLToPath } from 'node:url'

const home = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const args = process.argv.slice(2).filter(x => x !== '--snapshot')
const ios = resolve(args[0] || resolve(home, '..', 'Reproductor_Local_iOS'))
const android = resolve(args[1] || home)
const source = 'app/src/main/java/mx/musicalesdoris/soniq/'
const guide = 'ReproductorLocal/ARCHITECTURE.md'
const canonical = 'docs/ARCHITECTURE.md'
const read = (root, file) => readFileSync(resolve(root, file), 'utf8').replaceAll('\r\n', '\n')
const digest = text => createHash('sha256').update(text).digest('hex')
function walk(root, path, pattern) {
  return readdirSync(resolve(root, path), { withFileTypes: true }).flatMap(item => {
    const next = path + item.name
    if (item.isDirectory() && !['build', '.git', '.gradle', 'DerivedData', 'Pods', '.build'].includes(item.name)) {
      return walk(root, next + '/', pattern)
    }
    return item.isFile() && pattern.test(next) ? [next] : []
  }).sort()
}
const files = (root, names) => Object.fromEntries(names.sort().map(path => [path, digest(read(root, path))]))
const current = {
  ios: files(ios, walk(ios, 'ReproductorLocal/', /[.](swift|md)$/i)),
  android: files(android, [
    ...walk(android, 'app/src/main/java/', /[.]kt$/),
    ...walk(android, 'docs/', /[.]md$/i),
    ...readdirSync(android).filter(n => /^(AGENTS|README|ARCHITECTURE)[.]md$/i.test(n))
  ])
}
if (process.argv.includes('--snapshot')) {
  console.log(JSON.stringify(current, null, 2))
  process.exit(0)
}

const substitutes = { MyApp: 'MainActivity', AirPlayRoutePicker: 'AudioOutputAction' }
const support = {
  "MainActivity": "Entrada Android, ciclo Activity y creación de modelos",
  "DeviceMusicDiscovery": "Observación de MediaStore y búsqueda incremental de audio local",
  "LibraryViewModel": "Coordina flujos de biblioteca, cancelación y mensajes durante cambios de configuración",
  "MediaCatalogReconciler": "Reconcilia URI, huella, pérdidas de acceso y exclusiones de MediaStore",
  "SoniqDeviceMusicPermission": "Permiso de audio por versión del sistema",
  "SoniqFolderImport": "Progreso y cancelación de escaneos SAF en Compose",
  "LibraryCollectionContent": "Acciones y filas comunes de LazyListScope, selección contextual y búsqueda",
  "EmbeddedLyricsReader": "Extracción adicional de letras MP3, FLAC, MP4 y M4A",
  "AppContainer": "Instancia de aplicación para compartir Room, servicios y sesión",
  "AudioTreeAccess": "Recorrido de árboles de DocumentFile y proveedores",
  "SafGrants": "Concesiones persistentes y exclusión mutua de operaciones de archivos",
  "AudioOutputAction": "Apertura de selector de salida del sistema",
  "AudioOutputMonitor": "Cambios de ruta, Bluetooth y compensación por dispositivo",
  "MediaSessionConnection": "Cliente de MediaSession y traducción de comandos a Media3",
  "MediaStoreAudioAccess": "Consultas del proveedor multimedia y permisos Android",
  "ProfilePhotoAccess": "Decodificación de fotos desde el selector de Android",
  "CatalogDao": "DAO de pistas, disponibilidad y favoritos",
  "CatalogEntities": "Relaciones y entidades persistentes Room",
  "LyricsDao": "Letras divididas en fragmentos para ajustarse al transporte de SQLite",
  "MediaCatalogDao": "Seguimiento y exclusiones por origen de MediaStore",
  "PlaylistDao": "Membresías, orden y edición transaccional de listas",
  "SafTreeDao": "Árbol SAF, alias y exclusiones",
  "SoniqDatabase": "Definición y versión del esquema Room",
  "SoniqPreferences": "Claves y flujos de DataStore",
  "PlayerVerticalDrag": "Captura y arbitraje del gesto vertical en Compose",
  "SoniqClickable": "Respuesta táctil y semántica de pulsación sin recuadros",
  "SoniqLibraryControls": "Medidas y controles comunes de biblioteca Compose",
  "SoniqPageSheet": "Ventana modal e insets de Android",
  "SoniqTitleMarquee": "Marquee de títulos y suspensión bajo hojas",
  "SoniqUiTags": "Etiquetas Android para localizar controles durante validación",
  "ThemePreviewView": "Vista de muestra de cada tema en Compose"
}
const baseline = {
  "ios": {
    "ReproductorLocal/ARCHITECTURE.md": "31febefeeef2146bd780549c4d267c5024c97a09fef9bacc5191f65ea711f233",
    "ReproductorLocal/ContentView.swift": "0b893e5bcbc298e688ec29907fd30831bf8ed206620150db130d4a10c3f2bf21",
    "ReproductorLocal/Library/Cache/ArtworkCache.swift": "80c86f3dc37d4c98e55547ee99480f04b93ecc57a0f687d1a13e5b2031056eb4",
    "ReproductorLocal/Library/Components/Album/AlbumCard.swift": "a320439836ba21f5cf16669ea00b3965c042d578fafff157018e852b0de51070",
    "ReproductorLocal/Library/Components/Album/AlbumCoverImage.swift": "ef57e1b5044efc24786a24be27c591cd06624f102539734d8838a96b4149b8d8",
    "ReproductorLocal/Library/Components/Album/AuroraAlbumCard.swift": "c88ec23ec3fa38cb2ff50e1bf56cc1839a842a3842b19215b234369ea71ac423",
    "ReproductorLocal/Library/Components/Album/EmbeddedArtworkView.swift": "e05f4ec11b3510bd43002243041909d6998e8bd2f8a03a33f208bd4b2f6e5fbb",
    "ReproductorLocal/Library/Components/Album/NeonAlbumCard.swift": "154f5fe51d8ea569597eeaa126c6550e91f0d6ea4bea0b4a91023eee8ece107c",
    "ReproductorLocal/Library/Components/Album/SoniqAlbumArtwork.swift": "409b80006111978fc34f1347078f23d0cad50146d6b1cd622a51cfd2a038cddd",
    "ReproductorLocal/Library/Components/Album/SoniqAlbumCard.swift": "e7d22ba1624e0f7ecd9e41d95fef0d70c78833152c5aeef51ef72a01dc2167d4",
    "ReproductorLocal/Library/Components/Artist/ArtistAvatar.swift": "02c6f048bcf25f20272b993a0fb57e48efdcf46abbc338895295bcff45b39322",
    "ReproductorLocal/Library/Components/Artist/ArtistRow.swift": "f41be27a78e31260925eb9d463ba6b2874db5c1fd9b5d8ecccc32036771a5e65",
    "ReproductorLocal/Library/Components/Artist/AuroraArtistRow.swift": "7f220b18bedbfa5f516bbb95fa3a0538b76e6ca87781a812413e6c4759fa792e",
    "ReproductorLocal/Library/Components/Artist/NeonArtistRow.swift": "8ed64adb9669041f49066ac93395f14310d409d3066b21dc30c6d6e20239f095",
    "ReproductorLocal/Library/Components/Artist/SoniqArtistRow.swift": "72d6c2404bf9245d7836c2ec5d577a11da101875ecea0cd1380de1820edaf801",
    "ReproductorLocal/Library/Components/ErrorAlert.swift": "80380b6fbb7849a7de02b1899027d155b1305435dc99c99bc4a3fb1dc4e60a6a",
    "ReproductorLocal/Library/Components/Folder/AuroraFolderRow.swift": "7d2722dbaa9552033541d66b0a05861c839d9123672f766bbf7140a05249d3d3",
    "ReproductorLocal/Library/Components/Folder/FolderRow.swift": "33bdc50adc186178817602ed2a39b1840b11fed1680e937e33a756a3a4b789d8",
    "ReproductorLocal/Library/Components/Folder/NeonFolderRow.swift": "c3be3980aa972fb0319297005f6931d4fa29d1aafab92d8d579908727d6c7d72",
    "ReproductorLocal/Library/Components/Folder/SoniqFolderRow.swift": "2eb8fe8e0d21f90fd13ebbc7808762490f0b022d1403e914b2f57f821dc0bae9",
    "ReproductorLocal/Library/Components/Genre/AuroraGenreRow.swift": "0812eaeb5fdc95d3b0f72b74c0eeaff3937a95e092b8672d5042cab4bfbb5824",
    "ReproductorLocal/Library/Components/Genre/GenreRow.swift": "752fbbddbca811a7449f12bc87a43334f33b851f15f90fd5ae08cf61e0ff5a87",
    "ReproductorLocal/Library/Components/Genre/NeonGenreRow.swift": "90eed1415c74a4c28f25c4c36180f65e9f8d17a186b238fa1facfbe6c4b452c2",
    "ReproductorLocal/Library/Components/Genre/SoniqGenreRow.swift": "1a826ad4b7f1ba14f6d12bcf254265af830179c7745750ffa8718ce827a45abd",
    "ReproductorLocal/Library/Components/Header/AppHeader.swift": "2dea205bcb8e1960261e5137c071d0977e7cb95583894c4b7d07ece2a9a6acc2",
    "ReproductorLocal/Library/Components/Header/AuroraAppHeader.swift": "07c90fdf7e0f1011a2ac7b8508fb5999b34961ef4b262d3b6c124ea185960bce",
    "ReproductorLocal/Library/Components/Header/LibraryHeaderMenu.swift": "c57fbd14672de2a39074aa9b268e07f951c153f4f705de343324ea7a66a55f1f",
    "ReproductorLocal/Library/Components/Header/NeonAppHeader.swift": "67399dc5343385985f7e8931e782e1b205dd45234740658683be91a42ca354a5",
    "ReproductorLocal/Library/Components/Header/SoniqAppHeader.swift": "7c7269ca5955148439582a3609b66894af1d8fc96f6828cd6439bfd1ee1af157",
    "ReproductorLocal/Library/Components/Header/SoniqSettingsMenu.swift": "d765b158b044ae7e78b7c3309a56ac6eaaec62cab9497599693da32ce1f024fe",
    "ReproductorLocal/Library/Components/MiniPlayer/AuroraMiniPlayer.swift": "09f7b5cfb67e07980a9a6d9ad846ad1c03c288cda52aa22079e7ecca7c3c2ede",
    "ReproductorLocal/Library/Components/MiniPlayer/MiniPlayer.swift": "9f90cde71a0ab5f97b6339802f7e772f433ca4f3917d5b1b8e3ea77c91a2874a",
    "ReproductorLocal/Library/Components/MiniPlayer/MiniPlayerContent.swift": "a8411d7aa6cc7c84e917e080bcc2fb2b722563d22500311e4a9adcb2a38ca806",
    "ReproductorLocal/Library/Components/MiniPlayer/NeonMiniPlayer.swift": "c3b1547ba0201d5229bcd640412f78e4eee2db8a4c7e434d170c18f10ee4f176",
    "ReproductorLocal/Library/Components/MiniPlayer/SoniqMiniPlayer.swift": "62d2a6c4f73bf5492a726bfe2b9d22a969f45936c85d9b3d91883028c02b46f9",
    "ReproductorLocal/Library/Components/Navigation/AuroraSectionNavigation.swift": "386562f13e6c3b5129bea38708f95dfe1ff45eea9c85cfe6bc6f9917a689bde1",
    "ReproductorLocal/Library/Components/Navigation/LibrarySectionNavigation.swift": "371921deaaee23cb8403fba9319c32dea74507a8d203477963a985fd7ab23721",
    "ReproductorLocal/Library/Components/Navigation/NeonSectionNavigation.swift": "a8623ed4ffe660c53c6d1cfe1485f11f47aaeb35cea1baa91ca8b7431d986e32",
    "ReproductorLocal/Library/Components/Navigation/SoniqSectionNavigation.swift": "6b2b178ff805334ab6abfdb1492105a4c8aeb6c64fc312b9cb263580572d12b3",
    "ReproductorLocal/Library/Components/Playlist/AuroraPlaylistRow.swift": "15b55e02557226f0fca53d7cd07f384e9db81679d157572f5ec45e5640e77096",
    "ReproductorLocal/Library/Components/Playlist/NeonPlaylistRow.swift": "95e639c9767829e73e365da42a6a58b2bcb46a45928ff6c0c67ba5382895bc33",
    "ReproductorLocal/Library/Components/Playlist/PlaylistCoverImage.swift": "8e03fdee4704a298eedd71dc2dc53ab84720810e40e8266f838d4c4bc1eab143",
    "ReproductorLocal/Library/Components/Playlist/PlaylistRow.swift": "b37866fb802a07e2edd11385ef66681ae6c3d2dd1691f1e964094bfdfa3e2b83",
    "ReproductorLocal/Library/Components/Playlist/SoniqPlaylistArtwork.swift": "30168f8856b4c165029003cd028d71677c020f940bb90fa7baee55459b22c5b5",
    "ReproductorLocal/Library/Components/Playlist/SoniqPlaylistRow.swift": "42a23f62efc7a91559177cf319287190558b8148cc785c0a39c7fdac82d9f17d",
    "ReproductorLocal/Library/Components/Song/AuroraSongRow.swift": "4378628b24f38748de768a7dd86874cd5783db6144d5c6c73e097c6d161bdb03",
    "ReproductorLocal/Library/Components/Song/NeonSongRow.swift": "43aa58a273866fa7de6d19e6723e8398a5cf1d86c9283179701642512956de6a",
    "ReproductorLocal/Library/Components/Song/SongRow.swift": "ee1e9be76294573e37d2ff9fdba9c6ff29eca9f2b5d108353685a1b9e2baa918",
    "ReproductorLocal/Library/Components/Song/SongRowActions.swift": "cbd2582f50d2d13c2e3805e5ce8299fcb63cde8a6e310b2c829adeadc3061c91",
    "ReproductorLocal/Library/Components/Song/SoniqSongArtwork.swift": "d9e5fb0418bc8269212ca2efc730a645c975aac04a8660d742cf8c29f6405ffe",
    "ReproductorLocal/Library/Components/Song/SoniqSongRow.swift": "2131ca16298c9d1271c3248a1a249bc946abcce7e00966abb94d7ae5d0a02746",
    "ReproductorLocal/Library/LibraryView.swift": "3e6737b9e5bf00e0bcc2bfe8fed69c6be8c9e58b4c89d098f069eed078ccc9a3",
    "ReproductorLocal/Library/Models/DurationText.swift": "5ea4f6224a88fa033649d68b3c19f3a7bebbcf57b5df94a8833d4df027ab2499",
    "ReproductorLocal/Library/Models/ImportModels.swift": "f796ef039d587cc2e30e356d3282ebfa12c69900b3f968359873cbe4327290c9",
    "ReproductorLocal/Library/Models/LibraryAvailability.swift": "5ef43a15f74ec9169056262027c39dbc9feceb20cf28b127c43c44efb9513491",
    "ReproductorLocal/Library/Models/LibraryErrors.swift": "b0087fffc2e7cbcce90d858b1c0726a8f7e4d403b2fb690dcb1437475f80462e",
    "ReproductorLocal/Library/Models/LibraryModels.swift": "00c506ec589564f284a0176bc042a10281a46b91779e762c5019b83707b5e9b2",
    "ReproductorLocal/Library/Models/Song.swift": "350da33eebfa9ed799bc05774825cf72d94f4802341b9871537303319dd4ac8b",
    "ReproductorLocal/Library/Persistence/ArtworkStore.swift": "612cf19ca9f24fd8112d0255e161d9152125eb423faf23143d4718c355073422",
    "ReproductorLocal/Library/Persistence/CatalogRepository.swift": "9cc8879ca0339bc61d416a1f6853075c3a5292735f557c5b1e385c9790f0632e",
    "ReproductorLocal/Library/Persistence/LibraryMigration.swift": "9a27653c96303dfcceb219ca76782589d486da64326ec407540291ee22c04421",
    "ReproductorLocal/Library/Persistence/LibraryPersistence.swift": "9448aa38825805519ff3ad21b7171d13f00a385522ed8a868e91c568338bd982",
    "ReproductorLocal/Library/Persistence/PlaylistRepository.swift": "8f93e5ed9e5c862811e2c5680d587918ce6ea8287b7ff82fba1bdcbc70b3daa2",
    "ReproductorLocal/Library/Persistence/SnapshotWriter.swift": "830594e438045a5970bcb7c8c43780c95776984b0241d43b0a7bcd3e323c2247",
    "ReproductorLocal/Library/Queries/LibraryQueries.swift": "d4c484e00eef396de173e2996ff7774f71d4af7cc58c935d08e85ad748aabc7d",
    "ReproductorLocal/Library/Sections/Albums/AlbumDetailView.swift": "7601651d4392dfca3294e7adf844383fc5a3242952f29b7c78f77a0d92ea3971",
    "ReproductorLocal/Library/Sections/Albums/AlbumsView.swift": "1c0138525b93ca7ce8ca23b71c4cfe3fc1dc3654e45d86c166c7ae978a5691b8",
    "ReproductorLocal/Library/Sections/Albums/SoniqAlbumDetailView.swift": "003e4e574402f546ddab2c1f310a7a0fb9d7596655c6e8cc531bbef20404c860",
    "ReproductorLocal/Library/Sections/Albums/SoniqAlbumsView.swift": "aad9bb52846b42069a8f472a8a275fb1d875ccb42c4fdeb46b67889cb37e8f3a",
    "ReproductorLocal/Library/Sections/Albums/StandardAlbumDetailView.swift": "3dc8b0e5b3f8985af168e0a957be74839fd4e8db42ce236cd927c38cffa2cb48",
    "ReproductorLocal/Library/Sections/Albums/StandardAlbumsView.swift": "aff7ab0642e8f76ae220da008039cac35a20606e3900ce13717328440d8f0a59",
    "ReproductorLocal/Library/Sections/Artists/ArtistDetailView.swift": "ce218386d16ddaa5133cf8a2eb374c7088b4873e2b8ca60f8ae9bf615237e7b8",
    "ReproductorLocal/Library/Sections/Artists/ArtistsView.swift": "1246f7b931145f01f7e9fc865fea2b3c7809cf650a3982a5f206ec5884975d62",
    "ReproductorLocal/Library/Sections/Artists/SoniqArtistDetailView.swift": "595a86eb922e5d4e5f21e6cc7b545901512c47427d334697fc68022043b54b6f",
    "ReproductorLocal/Library/Sections/Artists/SoniqArtistsView.swift": "d3ecc9b38e65e8408ad15b4ccaea609646d4503e6b4ce4a4a4ca9843d6f13096",
    "ReproductorLocal/Library/Sections/Artists/StandardArtistDetailView.swift": "d959654e7d0377f0afe494122e918996933b463d205d5137f2b85e1cc5ff2ba7",
    "ReproductorLocal/Library/Sections/Artists/StandardArtistsView.swift": "9911271e3d54c2357fbd851ef9b846ae6c18fdc9e7ee93192ace2a6e2a3c1d05",
    "ReproductorLocal/Library/Sections/EqualizerInfoView.swift": "1af69730fff42d483ae8ed64bf6cc508d8b903b8f1e310e7e7b877b5b3fe9316",
    "ReproductorLocal/Library/Sections/Favorites/FavoritesView.swift": "c2e635880a75dfc94977070340187487f24cd6fc617da1f913d8680379f5c9c8",
    "ReproductorLocal/Library/Sections/Favorites/SoniqFavoritesActions.swift": "3cf9162ea4a8ab9225add85a668560dc32f5703da9bed4f12ed3e209f50a5d69",
    "ReproductorLocal/Library/Sections/Favorites/SoniqFavoritesCover.swift": "aa9fe5ff7dd8a50c1fd5ea5a5ff364fe878d606eb67b51a1f4028846a4e77ce5",
    "ReproductorLocal/Library/Sections/Favorites/SoniqFavoritesHeading.swift": "b561904a35ebfe53f418210edcdbb81c1c75453623fbb908a2f4b4ca394efab0",
    "ReproductorLocal/Library/Sections/Favorites/SoniqFavoritesHero.swift": "4e6f2c74642d9a7d0a124544a70f98feab6e4e6312b940e511b9c7996fb253b6",
    "ReproductorLocal/Library/Sections/Favorites/SoniqFavoritesView.swift": "d99fcf4eff6b9a82deecde4dbae3d59638513f1f709222baf794d061a39d5c16",
    "ReproductorLocal/Library/Sections/Favorites/StandardFavoritesView.swift": "10116893229407b17e0082dba7d262707531cd7e245fde756a85ea96187c4ed9",
    "ReproductorLocal/Library/Sections/Folders/FolderDetailView.swift": "115ed55541206914fa747bd3e6d3688501c2bf8c6b9af9cb566193b4910ca2ec",
    "ReproductorLocal/Library/Sections/Folders/FoldersView.swift": "de28c2c633f052bbeda3dd9b206b5248d7131b922773d81d51e4fa1d35d1e515",
    "ReproductorLocal/Library/Sections/Folders/SoniqFolderDetailView.swift": "92270d4be4c71558070fede133d79ce6af2bee0780bd34cd9b9ce80f050113ee",
    "ReproductorLocal/Library/Sections/Folders/SoniqFoldersView.swift": "a6f57a91f80946f3c9f19d2b6efb48f7d6df2484878a2e7c7b701ce5771970e4",
    "ReproductorLocal/Library/Sections/Folders/StandardFolderDetailView.swift": "ec8082c90eddbe46d5a7474103a7f0b0ce8a412b6bf9b4210da4ad5853400c7b",
    "ReproductorLocal/Library/Sections/Folders/StandardFoldersView.swift": "816d3d56aa537c6f35aa830b7d40fbddb1e1d8977d21aff55e5eeec7f5d6df23",
    "ReproductorLocal/Library/Sections/Genres/GenreDetailView.swift": "5e55e3e005cc40c12b4f2bbe0e0ae80d5554d9c8243615a362946b0c46493270",
    "ReproductorLocal/Library/Sections/Genres/GenresView.swift": "3d0a0acb8bc60d9b4388b362e5774e59afe01974209a517d971f6f995ee98f33",
    "ReproductorLocal/Library/Sections/Genres/SoniqGenreDetailView.swift": "282dd3ca1e7d41536f8d6b99ada6dd0d82a4afe4c42c9a08634eda2eb2089905",
    "ReproductorLocal/Library/Sections/Genres/SoniqGenresView.swift": "f8ab3e0c8c0ccac95024bc29fc0c408df11cad247bb61ae441d1e996185a1f5a",
    "ReproductorLocal/Library/Sections/Genres/StandardGenreDetailView.swift": "0bc1ef327c32d6338cd685f6e17fec68523f80a2e92fa34e11fc3819ccde0112",
    "ReproductorLocal/Library/Sections/Genres/StandardGenresView.swift": "5311ceae81156593debb66c113b6cc01c9f82045d9f0d871168cb81fc0e1f425",
    "ReproductorLocal/Library/Sections/LibraryEmptySectionView.swift": "bf477b120204f1eb223e09f7d180fde602f55533a1980efae2b023b4daa404b2",
    "ReproductorLocal/Library/Sections/LibraryStorageView.swift": "d97f1dbd987fc175278b51018f3711ded4519551d125c9cb13c81e1abd536cf7",
    "ReproductorLocal/Library/Sections/LocalProfileView.swift": "0e0acc4aa8307010c383a63f9e3c8f4574e5510c079600937441696de0ff46ce",
    "ReproductorLocal/Library/Sections/Playlists/PlaylistDetailView.swift": "b48f0bad1aa68ad1bcd9b9e027a2cf5d0b93b6898363d97edfd08c411ccd5579",
    "ReproductorLocal/Library/Sections/Playlists/PlaylistEditorView.swift": "ddb9ccdefa7f219479c0e067de5436382475020c13787458d915c97e1a54f929",
    "ReproductorLocal/Library/Sections/Playlists/PlaylistsView.swift": "529a823c9a42c962170e85b0abb263d7f66b0d6aba3699a16eb1c82156f1dcc1",
    "ReproductorLocal/Library/Sections/Playlists/SoniqPlaylistDetailView.swift": "e3dc7195b34f207c5776d8708ea16701378f3dd9d9d8a4126efa0ddf3a55b147",
    "ReproductorLocal/Library/Sections/Playlists/SoniqPlaylistEditorView.swift": "ff4e19c49ed9e4b0cc8f63a3ee13669b18bbdec7cd681f708448b6a0aa0e3342",
    "ReproductorLocal/Library/Sections/Playlists/SoniqPlaylistsView.swift": "2c694e74a835384ffb092b459006b226412fe2b77c1705e384b522fa638e5ca6",
    "ReproductorLocal/Library/Sections/Playlists/StandardPlaylistDetailView.swift": "7d43158d868efa6de34e3f73fe2a5400bdc1067275b36a4c0b4c344a6d215864",
    "ReproductorLocal/Library/Sections/Playlists/StandardPlaylistEditorView.swift": "172b409ae29b97608d37ca2f39d9533de01de2f7f838a76e3e6c794fa4c81532",
    "ReproductorLocal/Library/Sections/Playlists/StandardPlaylistsView.swift": "0208fd01f52997e2f44844a2104808af1e9661123f503af468ad31bb37cea088",
    "ReproductorLocal/Library/Sections/Profile/LocalProfileStore.swift": "368b6e80924b80e4bd6d4c4fd714d3370d46b8c2791bde8560763062452d4a42",
    "ReproductorLocal/Library/Sections/Profile/ProfileAvatar.swift": "3413f5b2bb1be5582ef06de8cd74e22c92317f0bbdcdb85b45f0342dc9f42a43",
    "ReproductorLocal/Library/Sections/Profile/ProfileEditorView.swift": "f5c0b050916c917ab3c2716b6547cca4083a427771d94b9968204b07de8076ed",
    "ReproductorLocal/Library/Sections/Profile/SoniqProfileView.swift": "20764f644032d6c394be7c3c2ccbac220d9f925955d67296ba1319b9c2eba714",
    "ReproductorLocal/Library/Sections/Profile/StandardProfileView.swift": "fa107f44b91b3b0440ffa3635b4e7624da2a8a4027b5e0626fead606dfee0023",
    "ReproductorLocal/Library/Sections/Songs/SongsView.swift": "88a6c4e2a71d723c01bddc96e2a0c01704689b25d74d1ce18bdae3b4f819f240",
    "ReproductorLocal/Library/Sections/Songs/SoniqCollectionHeading.swift": "897145cf40b671f6af073cfab73dc847bcbbfb474083e46a423c96d1f206ad5f",
    "ReproductorLocal/Library/Sections/Songs/SoniqLibraryStatsCard.swift": "aa45deb12342c9bef26273ff20bfd12e3b1712c5cdbf0a654b7fbc030cecbdcc",
    "ReproductorLocal/Library/Sections/Songs/SoniqSongSearchField.swift": "f848cbd58005194574acd587e0a11cbe00d7f1658fb321d404b5955630d338f2",
    "ReproductorLocal/Library/Sections/Songs/SoniqSongsView.swift": "24e3deb47a6986850aa5278fd8a032a76ff3db9180db6259b893ae6efa12a302",
    "ReproductorLocal/Library/Sections/Songs/StandardSongsView.swift": "b1695731f28d4ab95cd9f959ed2704afc4d761acb64d53208faee5bf3b36755f",
    "ReproductorLocal/Library/Services/FLACMetadataReader.swift": "3e7cc16f4b7f913796feee464696f09b2ec1e0c4cfbf100a2637f2e480a089c2",
    "ReproductorLocal/Library/Services/FileAccessService.swift": "4bdd43629b1a174d9241fbe3ce036679296562bc1de1a95b0ab56180905ec5ed",
    "ReproductorLocal/Library/Services/LibraryImport.swift": "d375ca569f9d5fa7f31c5cbda7d80bfb37265283db60c491d55d8b2cef1e98e1",
    "ReproductorLocal/Library/Services/LibraryStorage.swift": "50b3e56c6dd969ee3162fee5408e713060b6e8921fa1871f4a5f608d924ba72f",
    "ReproductorLocal/Library/Services/LyricsService.swift": "4a4b2a15c9c8893b251b7478aad59fd6f7bd287dffdab6cc5caee27519ff5e4a",
    "ReproductorLocal/Library/Services/MetadataReader.swift": "d490c7bb5870631aa816bb8540dd212100a1dcb9a089f2c4b24139fbc14b1488",
    "ReproductorLocal/Library/Services/MusicFolderService.swift": "c95a50b8c9eda6a6799200ba2fa6a0a360a0b3b6f8e29138ae26c01e4b934cb3",
    "ReproductorLocal/Library/Services/MusicImportService.swift": "fd04bca4c7bf795383b3d4262fac731288ab030643b83ae754aca8a33f86d1c5",
    "ReproductorLocal/Library/Services/PlaylistService.swift": "f559955d8cc7d85045df4ffd40f9f9ad3d173615fee7688c0b7183942b085639",
    "ReproductorLocal/Library/Services/SongNameParser.swift": "21e21af18c80396d6b61cc59487963eaf7d18e03610c52254d60f76a72c41b25",
    "ReproductorLocal/Library/SongLibrary.swift": "34e2724b710a13c82d7bf9204c05b1a13872b9b6a5b0b167c178eeb7fc18ab44",
    "ReproductorLocal/MyApp.swift": "e803a61c8cb18b8cf517c229494dadb5425706c158ac5b5fcb79dd8737b8b496",
    "ReproductorLocal/Player/Audio/AudioPlayerService.swift": "70005405b607ef01c267f7ddbaa3876a983c6988b7b2273aa0cff7b4ea12a025",
    "ReproductorLocal/Player/Audio/AudioPlaying.swift": "94162cb1186b726fe9e49a532d11883925b2b4c0476e93dc3cbfbc1ce53decea",
    "ReproductorLocal/Player/Audio/NowPlayingController.swift": "bf898a60edc9ad999e3ef50937cad33dee0c00f9a8fc68ca425f5edb61b98921",
    "ReproductorLocal/Player/Audio/PlaybackProgress.swift": "863a21d6f0c922457289a150d3dda445c4eb8d4d474f33b62f3d76045ece4e93",
    "ReproductorLocal/Player/Audio/PlaybackState.swift": "6f444ae22bf2ec14b2876e1a2c5ccb954888a5c4d14d552ca54a2ee31753a0ee",
    "ReproductorLocal/Player/Lyrics/LRCLyrics.swift": "8f6f058f5567dc0a80a3717c681749b361710e0a517f096864bc2baabb13f811",
    "ReproductorLocal/Player/Lyrics/LyricsModel.swift": "86090af71ffcecdac5425ff5fa56ab621e799fa0c7d04bbb61ec5d4d815b3586",
    "ReproductorLocal/Player/Lyrics/LyricsView.swift": "90357af7241c19a66f046b207c07bdaf6a40a2db964a53c25f41c4a95bc0583c",
    "ReproductorLocal/Player/PlayerViewModel.swift": "18b32ca66302a290e3d1c962657caee4721d92690ffae6824eca1f02c3c6446f",
    "ReproductorLocal/Player/Queue/PlaybackQueue.swift": "3b1e5da6b22efc82fd6fd5ef509375854bb1e1ffc91139d7b2675c7743cb27a9",
    "ReproductorLocal/Player/Session/PlaybackSession.swift": "cdff247294c70f0447023f6bd83725ff5f0916fbe47613a18d2d758f7e1b8e0a",
    "ReproductorLocal/Player/Session/PlaybackSessionCoordinator.swift": "ad1350e0b579d0f4206ebab60cec0332634f4455ac60481028b0160645c312e7",
    "ReproductorLocal/Player/Views/AirPlayRoutePicker.swift": "56ec143e6cbb069d6b47ed04c4c17688dad090711707037216048eee7017d3f6",
    "ReproductorLocal/Player/Views/PlaybackLabels.swift": "5a1da65bfac9a0660396cbb5cd0c949e724b9a4abb15c380dffc66bbeb02dc82",
    "ReproductorLocal/Player/Views/PlaybackProgressSlider.swift": "af3f563e84ba0fc978a14f1f603ee4846aff29a4751bc432783c962625067c43",
    "ReproductorLocal/Player/Views/PlayerView.swift": "b4115381296b8a7e71996edbb31462dcd16c44ceae3d70414aafa6d2493d0374",
    "ReproductorLocal/Player/Views/Soniq/SoniqPlayerArtwork.swift": "059005f9ddddd4ba8278701b0576502f5dc577c83c524fc89c57635de1efa946",
    "ReproductorLocal/Player/Views/Soniq/SoniqPlayerHeader.swift": "d5c1079b070873251857d03525345e39cca70192da942b4d4d45d31d4d804fab",
    "ReproductorLocal/Player/Views/Soniq/SoniqPlayerView.swift": "9b25ded9e97ef60879a42487c8aabd64660a8412e116ad4e43d982e1490fd9ca",
    "ReproductorLocal/Player/Views/Soniq/SoniqQueueCard.swift": "6a9398b7a7eba689021b8cabd5c5ea023a9310a323132890d69980f9dd16da37",
    "ReproductorLocal/Player/Views/Soniq/SoniqQueueView.swift": "8f522f6db92a988d8abdc3e4fae5bdb4ffdbb74cf3ee316035e6cfd94971c4c9",
    "ReproductorLocal/Player/Views/Soniq/SoniqTransportControls.swift": "7e8860f0e89fc4b692fa1632f8c34bbcc94b18171ad1099e56b21bd3202acdc0",
    "ReproductorLocal/Player/Views/ThemedPlayerView.swift": "e648fa72aa6f2c73c06e63a0c6269baeca0209a35890e1b967f53558ef380d68",
    "ReproductorLocal/Themes/PlayerTheme.swift": "808c4b14b107a6cb499dd6a16068aaf41ec9a18207dece6089a0ede5ceb8c03d",
    "ReproductorLocal/Themes/ThemeArtworkView.swift": "fdc6222c597ccd0f7196ee5ae63f97d2c666528d59fdb92112b31a44398fc0cc",
    "ReproductorLocal/Themes/ThemePickerView.swift": "fb35db9f148682eda4bf9a7ce2bce8e05d2e31e019787102300e2147535e2bc1",
    "ReproductorLocal/Themes/ThemeStore.swift": "081014203f10c9857ef49dc1939cff720bc4804a903192752d5ae943e854df6a"
  },
  "android": {
    "AGENTS.md": "d40f91cfb1da2277c283392f5726cde4d85a4992768ad47e661d20b9e2937346",
    "ARCHITECTURE.md": "fcbe4bce9027a80e637409693976dc8c70cea201f8fc210894f916a80fb1270c",
    "README.md": "9c898f748733046726b75ab9cb243d7f61ca50d9b5382a9ca7edf4d494eb4911",
    "app/src/main/java/mx/musicalesdoris/soniq/ContentView.kt": "b2d0ffc91ffa30400d5cf1b342847ad62c265ab92256fa43014ce0af17df2fa6",
    "app/src/main/java/mx/musicalesdoris/soniq/MainActivity.kt": "0e92653c384f82b5c5cb5a4b2e93b0c94028b0f1db97b749f489a4d7057ecfff",
    "app/src/main/java/mx/musicalesdoris/soniq/library/DeviceMusicDiscovery.kt": "81a9a6a2185a05ab9662621eb1289387d8006c5596b3bf61bf50e85064ac983f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/LibraryView.kt": "e4a18d706e9c54bd4b2528106b4a3c2004bb591cd1fcb62866aa5ab79b92c07a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/LibraryViewModel.kt": "af43dc33e39949562caf3c709a35cc3521f2f1fe6366372162fc09ab1c50099a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/MediaCatalogReconciler.kt": "b7371e601195853a3f10856de0ee4e0b4b2660ca4c10e0d8272c4ccf32c8d9a5",
    "app/src/main/java/mx/musicalesdoris/soniq/library/SongLibrary.kt": "958eaa73ceb2a59e2656bce701eb2a7b10500d92a81cd39817bb472c52a732f7",
    "app/src/main/java/mx/musicalesdoris/soniq/library/SoniqDeviceMusicPermission.kt": "f8b9acd8f1e84dcc1596f165e745f1315509ccc8cd29f1410881984c9fbf9cd4",
    "app/src/main/java/mx/musicalesdoris/soniq/library/SoniqFolderImport.kt": "30843767a42ea4f305a9fb1e6f97a3466356af69c551e1e084b3aa6903187f03",
    "app/src/main/java/mx/musicalesdoris/soniq/library/cache/ArtworkCache.kt": "01e0b88ee419bd4f4b11b3b1d15bdad523d05fd1ae9ab29a7ad07a3bd1539ca6",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/ErrorAlert.kt": "fee36c6d0deafb2e772d8f5057cb6a5745d2a3e87a054841a5b8f3149f51b3ee",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/AlbumCard.kt": "86a3bcdf2a0caecca8a182bc714f6c8e32d9586f6fe77e5e4dc5220c711d10a1",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/AlbumCoverImage.kt": "8ae8761eeb8198f36b0b6ec8e9d4d382212c30d5dbee93c347ccaaa3c8d7da7f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/AuroraAlbumCard.kt": "77efe3496f330536752610aaff5ed5ddb29018a5f5761e8d9e2f0c4e99c06f0d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/EmbeddedArtworkView.kt": "678bf978b6752a8993417384e2894265e1c7ee7554542a92575aed35db69168d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/NeonAlbumCard.kt": "2d8cf7c75263a6d163c2b0fff27595f2ffc70b0a3405a6ea8041c7180aee10f0",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/SoniqAlbumArtwork.kt": "e8e8e3d6ba9eb05517477969976a3fbe53f60888bb6360f2ca16da8984a61c58",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/album/SoniqAlbumCard.kt": "c1c44e03fc7c112863de63df9c06e0d702a9a284df61b7062d0f2899f1ded710",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/artist/ArtistAvatar.kt": "1aa3c7c08b4f9c1802327bc9be87024196232fa229ad109f8de3e8c83bacb16a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/artist/ArtistRow.kt": "d5abf6f54a8d72fd43309bba8d630a3172bacf40bee5b4e41e5cd4f17adb9bdf",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/artist/AuroraArtistRow.kt": "201cee7b9b068a5238cab83981a4ab55517fd4eb011a65a4101d0a08f008e755",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/artist/NeonArtistRow.kt": "66f553138e1e51c6ecd804f0d66e1ad9d01a33f94f18ba01134f2946e068ef0b",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/artist/SoniqArtistRow.kt": "a9b56dd904664ad2ba7f88c532207b391aa470c2deba6746da5bb98c973aa3a9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/folder/AuroraFolderRow.kt": "6ef628e3da76117a0ddbee8a064316c2a0ccbd345043bc19f10284ab5d751bfd",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/folder/FolderRow.kt": "c3550c7424292e93ecf87f2482759720cac93720d171c00010d96736fd81cc3d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/folder/NeonFolderRow.kt": "56b4fd58a970bec36e13af5a4b9d3e9c3aee1c17347cc795f7a40cbfbd217b84",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/folder/SoniqFolderRow.kt": "f4d87b9f07225dc14062031cd73932f4fbff2e46c1f71ddf7f7be42834cf3ff0",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/genre/AuroraGenreRow.kt": "aa63a3ccded521f96f35ee06ddad87b5a8391acb39eecf4eb54099fcbdd66c7e",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/genre/GenreRow.kt": "be616ab30903f5939130039ee93c849d0d35f4d4c84ad830d8d9b892c55306fe",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/genre/NeonGenreRow.kt": "dcaa64f15489ee5b333460a66a7f3f769b0a7fa161ca7fec7a1d020b2bc15f4f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/genre/SoniqGenreRow.kt": "7549054d729033bd302fb9f6d35fe809299e2c768a191d9f6134a4029cdf24c5",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/AppHeader.kt": "dc19717cc99d56897d4615747143397e43a40959b6a6b6223c83fc07bb1fbab9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/AuroraAppHeader.kt": "75e28824a444972b63d39802c28c481eabde973b420a73b1abcd82e9758ac714",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/LibraryHeaderMenu.kt": "1424187673a903a2a8558fc9f2cf5341dea9bab0195773b6927772103369bf1b",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/NeonAppHeader.kt": "d7fcb147d070f665608ced4191996841c66208816ac5a0ef6c21e73d39b30a54",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/SoniqAppHeader.kt": "a197566efe35687010d7cc127d7322798e9d8b06224949bf586e115dda6e1c66",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/header/SoniqSettingsMenu.kt": "7bee58948f0cfa40fb7fceb98eeeb09c4777256606ce0033bb8e7061b73ada27",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/miniplayer/AuroraMiniPlayer.kt": "a6e90a224489939ac4eecfd0517b68186ce45ad1646df31b4eb013d16b90d11b",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/miniplayer/MiniPlayer.kt": "9effaba06859e15b2431c2ab0d5e9e271801ce4de13653af3b21bf262ac41661",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/miniplayer/MiniPlayerContent.kt": "00bc5d334e0e4f3a2d85450858e4594f6e5e1d7b6cbb2282947a06e4706de375",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/miniplayer/NeonMiniPlayer.kt": "c014e84ab86059e72a9b5904f5340cacdf7c38f90465fddc66edd541ad0f2a5d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/miniplayer/SoniqMiniPlayer.kt": "32a655ca1d081f0da0246f1998b8edd44d6fd14f1ffc71135f1d72818b98540a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/navigation/AuroraSectionNavigation.kt": "3dd8fd00d69db138b06379622261f47b013fc4ce07ed3e54ffcaf0b251d65c50",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/navigation/LibrarySectionNavigation.kt": "aba0863c8b1fad0307277dc00b92d42314cad6f9cb08ca5098676abfb48bbd58",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/navigation/NeonSectionNavigation.kt": "4d6362d7cda053eb4da8da4a0e501cd094fa3096c863407aa4aca73c2d84c288",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/navigation/SoniqSectionNavigation.kt": "836e1d40b41fdfe6a5622d06f367458afc290d491d5a2df4f089111e2e44d895",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/AuroraPlaylistRow.kt": "171dddf5af1c7aac73a8e28913927809b6e2318eafc5b83cb514722fdfdf7fdf",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/NeonPlaylistRow.kt": "8bdbad439ddedef5ae523ffa189a9f38ffa35a18f28c6eb0f34ab0133a243d2d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/PlaylistCoverImage.kt": "c852ab01b3a0a4f2007e4b2b0cff6bccd8370721a63b5f56a6a13606b20d51c9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/PlaylistRow.kt": "96e008059b489f92501fd6af8ee6e33b39b4394b52e4e6dd5a7bd728ad0c57f8",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/SoniqPlaylistArtwork.kt": "beed47dc80b83b82e6927b4ce898fbc952f97f44a687796d896082842c6d72ba",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/playlist/SoniqPlaylistRow.kt": "9c90ef8d439faac5a5d08703558231274756efd12299a45cc4ad5151357982ad",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/AuroraSongRow.kt": "a06692864633576712470cc786d0a9f8944405208f1d7fcfc9fe1dfd7344193e",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/NeonSongRow.kt": "ec0ed94cf71ed5ba21fbd1df83d1eba47ca10d7bc711640acf6aa417c37add18",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/SongRow.kt": "f063006c8250622632f617df2e9b5a10fc73be640fd950b1c19caddeeb17c9e9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/SongRowActions.kt": "60772d9bbb372bc4660137da2f63d615610d73e1be6566bb5261d7fe11fd00a2",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/SoniqSongArtwork.kt": "68d0070579672118b4fe573d6399cc0814a95d48625313303b93a9bf3b5adb0d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/components/song/SoniqSongRow.kt": "9caa1f9fbddb88a98383b0b49da8c352c220b3278d40161ec5f9126ad4e30cb3",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/DurationText.kt": "5d3b7a48861ace4ddf348649cd8bba38867a352ba1f23fda74cbf9a6fac10c73",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/ImportModels.kt": "d1568ccc685caf44571568743aacb92e9d64ec41fc765f19a7c9d3acf13f1fd8",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/LibraryAvailability.kt": "c1173f54149d90cea95b444cd090e295fed8b85d5d3a864b1c2860228f51d6af",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/LibraryErrors.kt": "3481ef1d5e7a34c368c0dfeb1274145066ae87df925aa1a3fce9b0def1e43209",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/LibraryModels.kt": "ee67b3d2d581240a721956173478d9ae60344f1365b096e3f925cdaf0a7cf870",
    "app/src/main/java/mx/musicalesdoris/soniq/library/models/Song.kt": "4ead9637721771bf772116c1847b33d2059d2d82413cee1f69431f3b68e2d4c3",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/ArtworkStore.kt": "1138813a7dfb2f85ddfc6af8314960dfae7cf763e19f4d208532c4543dfa509f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/CatalogRepository.kt": "c24043aa57c0ddc880816a7cdeb201838f75d8c00aa4195c10aa4a3cecf22860",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/LibraryMigration.kt": "3aa670d78a6f6690d4deb9c5bd410254b055b194b883f8353a559dc9cdee764b",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/LibraryPersistence.kt": "b358c358605031e569a0ad9ba384075fc1d6592c5171232f85596a064f7c6940",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/PlaylistRepository.kt": "616fb642f2483fd54dc199dcdf3c9ebbec73567c6345d16edf7c3bce7adf1eed",
    "app/src/main/java/mx/musicalesdoris/soniq/library/persistence/SnapshotWriter.kt": "7781e99d50a082dd1f23f1cae04fed326a56ac633c894e1ba62f821866f137f2",
    "app/src/main/java/mx/musicalesdoris/soniq/library/queries/LibraryQueries.kt": "311823b53148ed9074314b2a8f2153a7b674f365931382837a7e9c5cc1afb4d6",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/EqualizerInfoView.kt": "e21f363f6a65d9eadd0ce9c759ef144dbb2efaecd94aa8221f4334e62745d5fb",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/LibraryCollectionContent.kt": "a0c665b4a2b529cdc1263b1e7448e7f2cdb20cb9d13d931256c3d17a4cf7d8dd",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/LibraryEmptySectionView.kt": "8cf250864033357180829edddc62d2d74791b87c9e2d8d858ddb7da1ba436e2e",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/LibraryStorageView.kt": "b797046943c7a5d7b76a25852ddf1b91fd28724947c21ac274717e42857973a6",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/LocalProfileView.kt": "9617314cdc602bbed6fca2d4aacd6712c55498e955a9ec24672cb50c869bd45a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/AlbumDetailView.kt": "870cac42a688a573719dd4848e64b758ee8b8fc49fa420bf6845f7c3d7b1cf1a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/AlbumsView.kt": "699ee8c187bab9047a1f41034fbca26ba295ab2ffa58fc348cfbbeca661330a2",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/SoniqAlbumDetailView.kt": "c67d0c46e129160e799af2b9d81ec2222d1c6655b04ac98ac16d28ddeb864840",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/SoniqAlbumsView.kt": "6f0c36177202bf5361e2eeedf0f8c87cad4fed544fa9557617c8b0e5a141dae8",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/StandardAlbumDetailView.kt": "bca8685d24f04b9ffe5bd9d3efd7d002d7dd077fb9fc81fa22836f76c0042fbf",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/albums/StandardAlbumsView.kt": "cd81fd70fca348d83daf423afe021cc0482034f844536f404ff8a8786b976465",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/ArtistDetailView.kt": "2f676198a86e2f6d6a473bb8026470e9ba1f01bef708bef6cbd1c2bbbcafc65f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/ArtistsView.kt": "7b3091cd8144ce554fbde349ddd5a15357cd2d9604ca2815bec90a4eb6f5f46f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/SoniqArtistDetailView.kt": "0dae14acccfd644e8e9e38e5e150b5ead7779d0697e5016c085d754177268fad",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/SoniqArtistsView.kt": "d5d8fabb5ea87c0bb16dad73332be16e0a98610b6846d0ac5208c6db540b018b",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/StandardArtistDetailView.kt": "3f7694db534c2725b7439d558c6d5a9d68d835cdbfc933f9b634ffd3dd64486a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/artists/StandardArtistsView.kt": "c4b496b0a1010bdce42fa1509fba755a8fad478397342e2682492a49e2674c1e",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/FavoritesView.kt": "67fe022b6cb8f5bf60e10b5b6ccb3dd14b70c26966a8533f3a6acddda32b2c93",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/SoniqFavoritesActions.kt": "cf28cfb463e14a214496cf649d31160d91120f627f17fec264eb613a3d411bb6",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/SoniqFavoritesCover.kt": "c337fc227af663f9d406dce79418de7a199a3f2106f28931eafc88adaeba61f9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/SoniqFavoritesHeading.kt": "0e3a691646b31ae93b6e48288f8f26958a70fc2b02e44ff8e5f34eaa62b6a364",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/SoniqFavoritesHero.kt": "53fb96c136ecee6d891ece9f662305aa90efa6c192134189ec80a77bac448732",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/SoniqFavoritesView.kt": "9b5c7fcf0ef3a3d61271c1fe098664462d57a5ad905f46b3e1379c0979203a56",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/favorites/StandardFavoritesView.kt": "f07a103c9553202bfd1b5c3eed65c53d9b76c64f4245d1379c3aec9e209e5659",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/FolderDetailView.kt": "7c980e1fb1c2b2f94aa2b296b247ba91f447b900767ed35f36e6841e68b34e7f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/FoldersView.kt": "0eed9f3331a8b282da1134adbfaed559a7e8044b198ba4f10cc61b385a224969",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/SoniqFolderDetailView.kt": "a573c67a08fad86e9349dad8a997a48521080a01c810f3dd18ceca5efad7a66c",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/SoniqFoldersView.kt": "7e9ac3f24f1a0834d822c8caf2cdaab38e03d31ea0109d5bbf1df6cca9df57f7",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/StandardFolderDetailView.kt": "55d90bd0ac7da0769dd9928ad4a469cf05340852ef81b11b57815b01d6c7bcb1",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/folders/StandardFoldersView.kt": "bb9f2c7da0802e74a769973d35844339af6bfe281c00d600f1b8f5c8e2d516cb",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/GenreDetailView.kt": "e365b9da50c49b72fd5009e13ddabc5b6b4a9c6ce444295c83571fb8cdb633d5",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/GenresView.kt": "80fb7d60574ac8603b7d26d5b9c7949ed66337844cc8f433bd44ce786924f3f1",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/SoniqGenreDetailView.kt": "1a77f401302ff69c8a25bb47342a9a3b4597812aa02b6d09fa67b25cc7a838cf",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/SoniqGenresView.kt": "9cff98124ce891812bda01ccc2bf68d4fc151ee4f2a88bc34d16e4a6137854db",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/StandardGenreDetailView.kt": "0183a95bf7c6d15a0c6fd85187e7d1338d3f7c12d87d1fb044c888089003ca66",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/genres/StandardGenresView.kt": "d05736f742b1d7a43e00766370f3e336c591dc209ee83dcf7d0c2a027ded1f58",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/PlaylistDetailView.kt": "ce39ed151f1e8cfa10ad064f8de52c01be61aeb1a538def9e0c013d7040ff1fc",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/PlaylistEditorView.kt": "21e64a104d82c212bb033b4c216c28e2cda03f276d640405b6c8b4db691ae148",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/PlaylistsView.kt": "c8a2b91daa5acb8d158acf02bb6d41293ecd95ff4113a7a989684b511be48d11",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/SoniqPlaylistDetailView.kt": "29c437f104a061c410c1da6fd9a7bbe724b37b4bc9f60901fba3bf2af2082363",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/SoniqPlaylistEditorView.kt": "586f144d48b9174e4e3df6dc1288ddf550f88381b3e9c0bc7a16d728d9f70a58",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/SoniqPlaylistsView.kt": "966dbb8367a01eb69b5a86e6029d1ea039d4027351e8f8a9c1929160bcc42d8a",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/StandardPlaylistDetailView.kt": "138b2bf122f9da108e869ee303d0b73d5fc69cc77c91199689bcc66285963966",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/StandardPlaylistEditorView.kt": "f41679dab616987966dfa245ccb2f2bfb8db499b22c3f72b9c189fd8233649df",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/playlists/StandardPlaylistsView.kt": "7c8d6809c3cf7fd8362d0429cc48fef6db9747e2b6dd99a3a84b566ef859807e",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/profile/LocalProfileStore.kt": "86050168899b0d3840201a9e30f7a790b1340070c5f05b0bf8fde24a409747f3",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/profile/ProfileAvatar.kt": "b3a972487006900e171247cac32fcd6f6822f5f3bb4faf79545e8517f173bf16",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/profile/ProfileEditorView.kt": "64470e2aa345c3a967de742550d2367f8df0a7b1db87bf351782fd56a6d941a7",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/profile/SoniqProfileView.kt": "cdc5ddf1e255354abc77639312f7b0e2f5348aaec5fef1510d45879ecf0f4bc1",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/profile/StandardProfileView.kt": "efcc09b3fab7f022d72bc64deec7948c3a5f31533b1dcac00defa6e537577d01",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/SongsView.kt": "2bfbcfa2688e4d029b7f8deefe0df2549d0bed38cb8cde2ea52d722af37b05c9",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/SoniqCollectionHeading.kt": "01e3640f6a0c34967c48497a3c45dc903352a3203de0e13efe0cdb4653605dc3",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/SoniqLibraryStatsCard.kt": "c5b7b3220b6226569b39e039dc379de907269cff793027b81ce13db10fce4db0",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/SoniqSongSearchField.kt": "9d3c471398becd7eb34a37fbda91e7f9af8b72a3f2b579de0eac53b7e164e284",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/SoniqSongsView.kt": "7bf445cfaf332caf8c43154298ddeaa857de667d90cab5507802d294bb4189f0",
    "app/src/main/java/mx/musicalesdoris/soniq/library/sections/songs/StandardSongsView.kt": "abafa31f08ec9eacb956323e9f3b99e6d03d3f6d3f391f165da84c6cc926362c",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/EmbeddedLyricsReader.kt": "781b7d5bf6db9fe39642a978e631a5995b4d4ce95505984197ac95f06ee32fae",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/FLACMetadataReader.kt": "fd819ab17ff4c513210cbc15c019262225e2ff51476542b18414cb04fca0c56d",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/FileAccessService.kt": "19e7e155fde84a2dc73acd706e5c4667355b4b08c01a47a5b2f2ade103b60ae3",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/LibraryImport.kt": "699a4c0f37d6cbc44c75bd3492ec7d0a9c939a8e9aaf5d3cf9fe1038e0edf95f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/LibraryStorage.kt": "0142a8476d9dfd8e89ad2447478f96c3c341be3b275642a8636d07ae43155052",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/LyricsService.kt": "623feca585b0c16b4679d4bb421757e640383bb0b4e08f99507e293ace391737",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/MetadataReader.kt": "16ea71922422066471221fd26b4175187b7716f60394ef6cb219c6c6cb48b73f",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/MusicFolderService.kt": "e4c6c79cb000cd92e6803fbb5fb7e09c871d78b0dc3f9be0c6e491fa43ddc641",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/MusicImportService.kt": "b997d02f135a6e9068b52c123f91b50aaee26767b16e35a2688499cb9ec34dbc",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/PlaylistService.kt": "f305431647db1843e2b2f4665b943e8073c917a91ab318075a4948d6d7e0e2d0",
    "app/src/main/java/mx/musicalesdoris/soniq/library/services/SongNameParser.kt": "d3ad6f78015217b399a0e83e41c8a1865f61854230529bc5fb0f1eb0ff0cb472",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/AppContainer.kt": "8c733eedc6c0c3ed59ed8fbf353f9e56f76e2d26b9da3975f12cf5731b6b9ba2",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/documents/AudioTreeAccess.kt": "f62888ded843d6d60d02dd6c3305d2b4422f3aa3c7e756fa0f0cae0fd5bad09c",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/documents/SafGrants.kt": "147bb240e94b30c4f45537d3a4fa41a0bed0aa0178d07f0897f8d661b36449df",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/media/AudioOutputAction.kt": "777c3ab5885137d97ca529a20d0d5b81e8ccc5d9bf10546aa3fb589aa0a13f2d",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/media/AudioOutputMonitor.kt": "a8dbe52c1902d70af2a06540f9b75c96fa27f9985e238d780fb07699214ad111",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/media/MediaSessionConnection.kt": "d87bbfc22e98572de7728b069a13752591cf9fbdd8a476ab2d72a673fb2000af",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/media/MediaStoreAudioAccess.kt": "0750e466c732383ac022c8dea5b1550a8f53ebd2436e06658b5c9d10ae98bd40",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/media/ProfilePhotoAccess.kt": "a65a20083988c210e8c30bd04a53970fe57569a31fd5b4f7799f56fff4129edc",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/CatalogDao.kt": "b0a2b6b42b1bea4c58b892ebf27d5c643b9fbb304518008482740d3c4eee5f2b",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/CatalogEntities.kt": "1ec11c907e056dacafde8c07cafbc86ad7d55c66160fc99335ad8d3f1a910600",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/LyricsDao.kt": "66a3ee44432eb61d22ecdd6f694b131aeee476ce0452ff4fef58aa332eb500b2",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/MediaCatalogDao.kt": "efeeadb2a067355cef196ad71df5d5eb45f56bee996f3b045be0ba91b25b94eb",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/PlaylistDao.kt": "d3f4b86c1db59c19b05eac1fcdf713327c9cccda340c2021d2a88c821c552f77",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SafTreeDao.kt": "438a025169f7a04d9f384be4c0c74dfd43f6cbc68bb8fc0447aa74ff1a04f700",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SoniqDatabase.kt": "846da848e4f4c21ebbb4aa83e88e7277b03a9685fbe4d8fd40801ed0b4acb310",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SoniqPreferences.kt": "1719526f89f1e05b7edf098c80484dff4e5bc30f312bcf3705186b1792ee9250",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/PlayerVerticalDrag.kt": "cd96f9a634907068c8c13406ecf82f13f3c22c35631e8f3b6816826f680cd014",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqClickable.kt": "dfa2006f68816a2540c19b97894c26bff3efb0c835e336d4fbbffc639e5c690e",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqLibraryControls.kt": "cacb177c8bc14ace7c08004eac012ecd58c960826dd42f27d93e5de713f4f9a0",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqPageSheet.kt": "5c220b814e1ac15d3ee4c234a6e1643a741663a434420a13273b003bae5731c7",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqTitleMarquee.kt": "5c35412718086c75f4bb6fc1092fce5090251f4d53c3c9d43ad9617a15a1871c",
    "app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqUiTags.kt": "a22fa164f5c4ccba4e214a6d7f309250573689e2d674dd29f40bb0dab7c73826",
    "app/src/main/java/mx/musicalesdoris/soniq/player/PlayerViewModel.kt": "df470b23ce32d77a25dd5909710b776e317029abcd9d3390478049feb46be7c2",
    "app/src/main/java/mx/musicalesdoris/soniq/player/audio/AudioPlayerService.kt": "8463a07989c1ef49eb544e4306f7af0bde379af121323257eb886cb9bd6fbfb8",
    "app/src/main/java/mx/musicalesdoris/soniq/player/audio/AudioPlaying.kt": "254fa0fd0f622130170a6354152d61c63cbb169b16f52f4756ce023786d283db",
    "app/src/main/java/mx/musicalesdoris/soniq/player/audio/NowPlayingController.kt": "f55191bce8ecd8de6d75c879d50b2a9ff3f67c28177c58365aae0b8109e12f33",
    "app/src/main/java/mx/musicalesdoris/soniq/player/audio/PlaybackProgress.kt": "60c86538fd33e3f5951b0c63c33f4522908c84d0353735992e8bd2f0053f1006",
    "app/src/main/java/mx/musicalesdoris/soniq/player/audio/PlaybackState.kt": "0fb491f173d555331ad2462f7c185b465941338870bcb3444dfb42d6000af736",
    "app/src/main/java/mx/musicalesdoris/soniq/player/lyrics/LRCLyrics.kt": "acc9556ae500433326abce915e28078dbb9a17c835b47c6287304c79cd65553b",
    "app/src/main/java/mx/musicalesdoris/soniq/player/lyrics/LyricsModel.kt": "f8b258d89b5f3042185af1f62a7bc97bfb5db81a1e4df747a05065699b1aa6b1",
    "app/src/main/java/mx/musicalesdoris/soniq/player/lyrics/LyricsView.kt": "024fe4455de4df688cda1f655ea07189febd6ac4e45dfbe5f0643c8405284491",
    "app/src/main/java/mx/musicalesdoris/soniq/player/queue/PlaybackQueue.kt": "85d613e124521d5a7087d1ba38717f0ee3738a7b190a0ff2ec851181b4f08333",
    "app/src/main/java/mx/musicalesdoris/soniq/player/session/PlaybackSession.kt": "fb5c1ad00e2891ffded73e61befdb298184d43b852277d684769c524c99903d0",
    "app/src/main/java/mx/musicalesdoris/soniq/player/session/PlaybackSessionCoordinator.kt": "f8255ca2b63f70082cf729b729402fddfc9dc05d054e2b7105fe921bbeb4a103",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/PlaybackLabels.kt": "30d8cfd4f9512f6235c4a44d2852f7c2f39172c57e4904d21ac3623d14bbc073",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/PlaybackProgressSlider.kt": "b8f5da184218b1a7bf44c87939048e9a7cd0a3ebd2e03f7d4c431b6219614df7",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/PlayerView.kt": "2a3d133b54c09037048000238c6cf70ffba6cce180251a135db1de70b92bdd2d",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/ThemedPlayerView.kt": "6a23dfb11b526f44d9a62cb032b377071165d38e59f2066502367dec7935b406",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqPlayerArtwork.kt": "c24c43a7fdfbca8eefeac146e4233fba31f9cf5aea853d2864637d23bd172fab",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqPlayerHeader.kt": "e1f7e74ce1f5cbe4d98670a75ca06577b4bf435c37fc69a708c531a6a81189e2",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqPlayerView.kt": "71475ef9f1f5cca1f109e024acb098befdfacb29e148149cd27c1175268aa96f",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqQueueCard.kt": "f00663c335f1ea07b0fabc33c6634774958db37c986949892ee74177e8c38ef4",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqQueueView.kt": "7f52b139be5724b84a011430457df56a3aacccc6d372fa936101ab6ea474d904",
    "app/src/main/java/mx/musicalesdoris/soniq/player/views/soniq/SoniqTransportControls.kt": "360243ec5d2aad671e5f2891aa5cf85b0b57b77df7b5e02ad8710eeb212afb74",
    "app/src/main/java/mx/musicalesdoris/soniq/themes/PlayerTheme.kt": "a3513bc40af6fda47c3999a7ba9ec385ea4447268c0aeee35e09b6b5540f4b11",
    "app/src/main/java/mx/musicalesdoris/soniq/themes/ThemeArtworkView.kt": "fdafa266839471760db23f2638e2df10a90174735dd444b3aec310e5317522cd",
    "app/src/main/java/mx/musicalesdoris/soniq/themes/ThemePickerView.kt": "f2109c85609380a66748247216c8f51d89c89a03a477fe5913ebeff43f76f792",
    "app/src/main/java/mx/musicalesdoris/soniq/themes/ThemePreviewView.kt": "aadb3a88aa3d4a7329cfc4d2938f53d65748c124e360b1f987dd6e4ff1ddc611",
    "app/src/main/java/mx/musicalesdoris/soniq/themes/ThemeStore.kt": "e8155156b8b630dded20088daf9498958c12b178853759230242948376eca800",
    "docs/ARCHITECTURE.md": "9fa11a9690034130d61a039cdd9c7e8be92e6909a95006019dec4fa777754149",
    "docs/AUDIO_IMPORT.md": "0e13e9988617c56a42529da4b2b4eb9297be25ac6f7e4f49edefd9328f4e2008",
    "docs/AUDIO_PLAYBACK.md": "ede94da66ecffadfd394a51bd7459e10656166eeb20cdc6918bcaa7f8afae4c4",
    "docs/BUILD_AND_RELEASE.md": "dbc3690f2f04643ebcdbf39b37454c0126f9b10fe17eb34f0db69fd1a9d85dca",
    "docs/CHANGELOG.md": "b073851d233f36a6a3b47fedcea43bd5ae7952b30821494c29255cfffd99a5f4",
    "docs/DATA_MODELS.md": "fe864d3d4d7a97c7aa4ec991e9b7ee6e7fd96ba49c7df875c5aa9260ea24ae79",
    "docs/FUNCTIONAL_CONTRACT.md": "2982a16c71e385ae4d05e24c25714dd8bbf2764642892023d5f14145ed854eb0",
    "docs/LYRICS.md": "7ed0410eab0794c7125919b5b87c0df6f1b70ff32a03d72ac50299448c70783d",
    "docs/MAINTENANCE.md": "d6a4d97245bf7d716645c5d34601750c5c40a57026c1c2b171cdcdcf12439e8b",
    "docs/PARITY_MATRIX.md": "969e80b26844a5a2e7fbe0c99176a19460fc05d83c9b81e6b4aa1bd96244b264",
    "docs/PERSISTENCE.md": "79c44bc7c7c73806db4ff40e39df1d6bf08a415c3af28d9f9d9b863ac7d99592",
    "docs/PLATFORM_ADAPTATIONS.md": "0ba0f5991eb18656766acb5e7a5f87c3b172778cd25181c06f5be39872adba22",
    "docs/ROADMAP.md": "367f4fbc047ffbece213fb9ff157b99e8ab07c5e94b479d4f464482f17743674",
    "docs/SECURITY_PRIVACY.md": "8cee2858c02af1ff30c3e993fd7e120c3c717913ee9ecf0b9a0841a495906a63",
    "docs/TESTING.md": "a9c9fb5a5ebe8228b27b3f74cb27f61704e897928070d1b1c53756abaf1771a3",
    "docs/UI_GUIDELINES.md": "2bd7ba0e649f0be4069e1c8c35539f0d5b03608fbce7fde58d5b35a885f4e12d"
  }
}

let issues = 0
function flag(...values) {
  console.error(...values)
  issues++
}
for (const platform of ['ios', 'android']) {
  const before = baseline[platform]
  const after = current[platform]
  const added = Object.keys(after).filter(x => !(x in before))
  for (const [path, hash] of Object.entries(before)) {
    if (!(path in after)) {
      const target = added.find(x => basename(path) === basename(x)) || added.find(x => after[x] === hash)
      if (target) flag(platform, basename(path) === basename(target) ? 'Traslado' : 'Renombre', path, '→', target)
      else flag(platform, 'Falta', path)
    } else if (after[path] !== hash) {
      flag(platform, path.endsWith('.md') ? 'Documento modificado' : 'Revisar contrato y documentación', path)
    }
  }
  for (const path of added) flag(platform, 'Nuevo', path)
}
const kotlin = Object.keys(current.android).filter(path => path.endsWith('.kt'))
const expected = new Set()
let exact = 0
for (const path of Object.keys(current.ios).filter(path => path.endsWith('.swift'))) {
  const name = basename(path, '.swift')
  if (Object.hasOwn(substitutes, name)) {
    if (!kotlin.some(x => basename(x, '.kt') === substitutes[name])) flag('Falta adaptación', path)
    console.log('Plataforma', path, '→', substitutes[name])
    continue
  }
  const target = source + (dirname(path).slice('ReproductorLocal'.length + 1).toLowerCase() || '')
  const key = target + (target.endsWith('/') ? '' : '/') + name + '.kt'
  expected.add(key)
  if (key in current.android) exact++
  else flag('Sin par exacto', path, '→', key, 'Alternativa', kotlin.find(x => basename(x, '.kt').toLowerCase() === name.toLowerCase()) || 'ninguna')
}
for (const file of kotlin) {
  const text = read(android, file)
  const pkg = dirname(file).slice('app/src/main/java/'.length).replaceAll('/', '.')
  if (!text.startsWith('package ' + pkg + '\n')) flag('Paquete fuera de ruta', file)
  if (!expected.has(file)) {
    const reason = support[basename(file, '.kt')]
    if (reason) console.log('Android', file, '·', reason)
    else flag('Sin justificación', file)
  }
}
if (current.ios[guide] && current.android[canonical]) {
  const text = read(android, canonical)
  if (!text.includes(current.ios[guide])) flag('Guía desactualizada respecto de', guide)
  const headings = read(ios, guide).split('\n').filter(l => l.startsWith('#'))
  for (const h of headings) if (!text.split('\n').includes(h)) flag('Falta sección', h)
  for (const path of expected) if (!text.includes(path.slice(source.length))) flag('Falta ruta en la guía', path)
} else flag('Falta una guía canónica')
console.log(exact + '/' + expected.size + ' pares exactos · ' + kotlin.length + ' Kotlin · ' + issues + ' diferencias por revisar')
process.exitCode = issues ? 1 : 0
