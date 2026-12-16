# Sistema de diseño de SONIQ Android

El código Swift equivalente es la fuente de verdad para colores, dimensiones, composición y comportamiento. Antes de implementar una pieza visual, revisa el archivo Swift completo y las capturas correspondientes de [referencias de SONIQ iOS](design-reference/ios/soniq/). Compara la captura Android con la referencia y documenta la causa de cualquier diferencia y las referencias faltantes. Las capturas se guardan como evidencia del diseño y se excluyen del APK. Compose usa dp para geometría y sp para texto con escala del usuario.

## Catálogo y colores

IDs persistentes `neon`, `aurora`, `soniq`. iOS presenta los temas en ese orden y arranca con Neón si falta una preferencia válida. Android presenta SONIQ primero como tema predeterminado y operativo. Las fichas de Neón y Aurora llevan el rótulo «Demostración visual» y abren sus vistas previas. Standard permanece diferido. Los valores RGB hexadecimales redondean los decimales de iOS a 8 bits.

| Token | SONIQ claro | Neón oscuro | Aurora oscuro |
|---|---|---|---|
| Fondo | #C7DBF5 | #090E26 | #061C26 |
| Brillo superior / inferior | #EBF5FF / #ADC9F0 | #8C33E8 / #FA45AD | #24B89E / #2E66C7 |
| Acentos | #1252E8 / #4DC7F5 | #FA45AD / #8C33E8 | #4DE0BF / #458FEB |
| Texto primario | #172638 | Blanco | Blanco |
| Texto secundario | #63758C | Blanco 65 % | Blanco 70 % |
| Superficie / borde | Blanco 66 % / #8CADD0 al 70 % | Blanco 9 % / 12 % | Blanco 8 % / 14 % |
| Arte de reserva del reproductor | SoniqOrbit | NeonSunset | Onda sobre aurora |
| Disposición base y radio de arte | Compacta, 24 pt | Inmersiva, 28 pt | Compacta, 36 pt |

El reproductor estándar usa el tamaño máximo de arte de 490 pt con Neón o 360 pt con Aurora. SONIQ usa su propia composición, con cuadrado de hasta 440 pt dentro de un panel de hasta 520 pt. La biblioteca centra el contenido hasta 720 pt y usa margen de 14 pt en SONIQ o 20 pt en los otros dos temas. Derivar tamaños a partir del ancho disponible y de los insets de Android.

## Composición y variantes

| Piezas de iOS | SONIQ | Neón | Aurora |
|---|---|---|---|
| Cabecera y ajustes | Marca y botón circular, panel propio | Cabecera oscura rosa, menú del sistema | Cabecera oscura verde/azul, menú del sistema |
| Navegación superior | Pestañas de texto con cápsula rectangular clara y borde al seleccionar | Selección con superficie redondeada | Selección subrayada de color; el modo segmentado existe en el selector de Swift pero ningún tema actual lo asigna |
| Canciones y Favoritos | Tarjeta oscura de estadísticas en Canciones, buscador propio y encabezado; Favoritos con portada decorativa y controles de colección | Vista estándar con búsqueda, filas Neón | Vista estándar con búsqueda, filas Aurora |
| Fila de canción | Portada 48 pt, distintivo de formato en arte, texto compacto, título acentuado, superficie destacada al seleccionar y menú contextual. La cola reutiliza la fila con asa para mover próximas | Portada y acento rosa, acciones estándar | Superficie redondeada y acento verde, acciones estándar |
| Listas, Álbumes y Artistas | Encabezado «Tus…», contador y orden, editor y detalle propios, portadas cuadradas, álbumes en dos columnas y artista circular | Composición estándar, filas/tarjetas Neón. Arte de álbum 136 pt con radio 10 pt | Composición estándar, filas/tarjetas Aurora. Tarjeta de álbum con radio 24 pt y arte 100 pt |
| Géneros y Carpetas | Filas propias, orden visible, portadas o iconos de reserva según componente y detalles propios con encabezados y duración | Filas propias sobre vistas y detalles estándar | Filas propias sobre vistas y detalles estándar |
| Perfil | Composición propia con estadísticas y accesos | Composición estándar con tokens Neón cuando se alcanza el perfil | Composición estándar con tokens Aurora cuando se alcanza el perfil |
| Minirreproductor | Carcasa azul de radio 24 pt, panel digital de 77 pt de alto con radio 7 pt y texto monoespaciado, formato y botones de 48/42 pt | Contenedor Neón con `MiniPlayerContent` | Contenedor Aurora con `MiniPlayerContent` |
| Reproductor completo | Gradiente, controles circulares de 57/78 pt, tiempos monoespaciados, hoja de cola | Reproductor clásico con saltos ±15 s, estilo inmersivo | Mismo reproductor clásico, arte y disposición compactos |

La regla de paridad visual es un archivo Kotlin independiente por componente y variante del iOS actual. Cabeceras, navegación, filas y minirreproductor mantienen sus tres variantes. Donde iOS usa dos composiciones, SONIQ y estándar, Android conserva esas dos en sus archivos correspondientes. `SegmentedSectionNavigation.kt` conserva la variante interna del selector sin volverla una opción de tema. Los nombres de los composables siguen los de las vistas SwiftUI. [Matriz de archivos](IOS_ANDROID_PARITY.md#matriz-swiftkotlin).

En la etapa 3 se usan las referencias [reproductor](design-reference/ios/soniq/01-player.webp), [minirreproductor](design-reference/ios/soniq/02-mini-player.webp), [salida](design-reference/ios/soniq/03-audio-output.webp), [canciones](design-reference/ios/soniq/04-songs.webp) y [cola](design-reference/ios/soniq/11-queue.webp). El reproductor SONIQ usa margen horizontal de 20 pt, portada de radio 7 pt, botones circulares de 57/78 pt y tarjeta de cola de 72 pt. La cola usa margen 22 pt, tarjeta actual de radio 21 pt y filas futuras de 63 pt. El control de salida usa las superficies de Android.

En `library/components/song/` quedan `SongRow.kt`, `SoniqSongRow.kt`, `NeonSongRow.kt`, `AuroraSongRow.kt`, `SongRowActions.kt` y `SoniqSongArtwork.kt`. `SongRow.kt` selecciona la variante y le entrega el mismo estado y acciones. Aplicar ese patrón a álbumes, artistas, listas, géneros, carpetas, favoritos, navegación, cabeceras, perfil y reproductores. Las variantes comparten texto procedente del modelo, datos, permisos y callbacks. Dentro de una lista la acción quita una membresía. En las demás secciones la acción quita una entrada del catálogo.

## Perfil, configuración y temas en 5.2

- Perfil conserva el gradiente azul hielo, avatar circular a 112 dp, título y tres indicadores cromados. Comparte los 80 dp de la cabecera de biblioteca. «Tu espacio» conserva Temas, Biblioteca local y Carpetas de música, con accesos directos y recuentos de Álbumes, Artistas y Géneros. El avatar del editor mide 104 dp. Las filas crecen con texto ampliado. Los indicadores pasan a una columna cuando el ancho disponible resulta insuficiente.
- Configuración conserva Perfil, Ecualizador e Importar en un menú cromado único, con las acciones nativas de archivos, árbol y permiso de música. El minirreproductor digital se monta una sola vez en la biblioteca y el perfil.
- Temas reutiliza las ilustraciones de iOS a tamaño de miniatura, con tarjeta de 22 dp y arte de 80 dp. Aurora usa la onda sobre un degradado. El estado seleccionado pertenece a SONIQ. El selector y los diálogos respetan los insets nativos de Android.

## Demostraciones Neón y Aurora

- Se usan las paletas e ilustraciones de `PlayerTheme.swift` y los dos halos radiales de `PlayerView.swift`. La disposición inmersiva de Neón parte de 52 dp de sangría total, máximo de 490 dp y radio de 28 dp. Aurora parte de 80 dp, máximo de 360 dp y radio de 36 dp. La portada se acota por altura para dejar visibles el transporte y la paleta. El contenido es desplazable.
- Neón usa `NeonSunset` en resolución de vista previa. Aurora conserva la onda blanca sobre el gradiente diagonal de tres colores de `ThemeArtworkView.swift`. Título, texto secundario y tiempos monoespaciados siguen la jerarquía SwiftUI.
- El transporte conserva la ilustración circular de 82 dp, los saltos de 15 segundos y el símbolo de repetición. El lector de pantalla recibe una descripción de conjunto. Atrás y las fichas son las acciones del recorrido de demostración. [Capturas y decisiones](STAGE_5_3_REPORT.md).

## Tipografía, imágenes y accesibilidad

- Usar la fuente de sistema Android como equivalente de la tipografía de sistema de SwiftUI y una variante redondeada disponible donde la diferencia sea visible. Conservar jerarquía, peso y rol monoespaciado de tiempos e indicadores. Ejemplos SONIQ observados: marca 27 pt heavy redondeada y título del reproductor 23 pt bold redondeada.
- Dar prioridad a portada embebida y luego portada de otra pista del mismo álbum. Usar arte SONIQ o Neón, o una onda para Aurora, como respaldo del reproductor. Conservar recorte, proporción e iniciales para artista; la portada de lista elegida prevalece sobre su respaldo decorativo estable por ID.
- Traducir símbolos por su función a recursos Android equivalentes. Priorizar estados de selección visibles y accesibles, acciones de cola operables con TalkBack, etiquetas de reproducir/pausar y favorito, y objetivos táctiles de al menos 48 dp. La UI del sistema para salida de audio, bloqueo y selectores puede verse diferente.
- Comparar capturas con mismo contenido, ancho lógico y escala. Incluir biblioteca y cada detalle, perfil, tema, reproductor y cola, además de estado vacío, sin portada, duración desconocida, texto largo y audio en curso. Validar adaptaciones de contraste y espacio con la fuente ampliada.

La etapa 1 implementa la cabecera, la tarjeta de conteo, las filas de Canciones y el minirreproductor SONIQ. Las otras secciones y variantes conservan su lugar en el árbol objetivo. [Capturas del emulador y alcance realizado](STAGE_1_REPORT.md).
