# SONIQ Android2 · 6.1 C

La adaptación conserva los 80 dp de la cabecera y la composición de SONIQ con fuente normal. En una pantalla compacta con fuente grande, el buscador se coloca antes del resumen, los textos del resumen saltan entre bloques, las hojas separan título y acciones y la pantalla digital del mini permite dos líneas de metadatos. [Comparativa](STAGE_6_1_C_VISUAL_REPORT.md) · [Accesibilidad](STAGE_6_1_C_ACCESSIBILITY_REPORT.md) · [QA](STAGE_6_1_C_QA_REPORT.md).

Las correcciones conservan las rutas espejo de Songs, SoniqLibraryStatsCard, SoniqSongSearchField, navegación, minirreproductor, perfil y editores. SoniqPageSheet sigue siendo el adaptador Android de las hojas SwiftUI. El equivalente Swift del título de perfil usa una barra nativa. Android coloca las acciones en una fila aparte cuando se estrecha la hoja ampliada. Los catálogos, el ViewModel de reproducción y la sesión siguen compartidos.

## Referencias

Android inició en develop, HEAD 09b3b57b5b1ae5d49ec785f4e52eb4e2a044288c. El APK aprobado de B.2 fue la línea base. iOS se consultó en main, HEAD e6cdf0ac70b01224accf92e5408ca096a47b5849 y se conservó intacto. Desde 35552f75e306ffefc939609d7c697998f6716a61, iOS incorporó letras sincronizadas en LRCLyrics.swift y LyricsView.swift, además de cambios relacionados en biblioteca y reproductor. Las métricas 92/92 y 96/127 siguen referidas al inventario aprobado. La funcionalidad nueva de letras queda fuera del alcance autorizado.

[APK](build/stage6.1C/SONIQ-6.1C-debug.apk) · [SHA-256](build/stage6.1C/SHA256SUMS.txt)
