# Backlog para revisión del usuario

Las entradas recogen hallazgos residuales y comprobaciones pendientes. Las propuestas quedan para la etapa posterior.

| ID | Descripción y reproducción | Evidencia y severidad | Android / Swift | Propuesta, riesgo y dependencias |
|---|---|---|---|---|
| BG-01 | Parpadeo de portadas registrado previamente. Cambiar rápido entre pistas con arte distinto, sin arte y con portada común de álbum. Observar mini, reproductor y notificación. | Incidencia histórica y estrés sin vídeo individual de cada salto. Media. [6.1 C](STAGE_6_1_C_VISUAL_REPORT.md) · [6.2 QA](STAGE_6_2_QA_REPORT.md). | EmbeddedArtworkView.kt, ArtworkFiles.kt y SoniqPlayerArtwork.kt / EmbeddedArtworkView.swift y SoniqPlayerArtwork.swift. | Registrar fotogramas y clave de carga por canción antes de corregir. Riesgo de mostrar la portada anterior demasiado tiempo. Depende de la matriz de bitmaps y latencias. |
| BG-02 | Jank de navegación observado en emulador. Hacer los mismos recorridos sobre las siete secciones con y sin reproducción y comparar fotogramas. | Repetición controlada p95 de 77 y 85 ms. Media. [CSV](build/stage6.2/comparacion-controlada.csv). | LibraryView.kt y sus secciones / LibraryView.swift. | Capturar una traza atribuible con varias pasadas y validar en teléfono. Riesgo de atribuir a Compose el coste del host. Depende de hardware, refresco y catálogos medianos. |
| BG-03 | Recuperación del foco tras modal y locución de controles. Entrar al reproductor y cola con TalkBack, usar Atrás y comprobar el retorno al control de origen. | Foco parcial verificado en emulador. Media. [Accesibilidad](STAGE_6_1_C_ACCESSIBILITY_REPORT.md). | ThemedPlayerView.kt, SoniqPageSheet.kt / ThemedPlayerView.swift y hojas SwiftUI. | Completar recorrido con TalkBack y teclado físico antes de ajustar foco. Riesgo de interferir con IME o captura de gestos. Depende de hardware. |
| BG-04 | Espacio disponible cuando el IME muestra un aviso propio al 200 %. En 320 dp, cambiar la fuente de Android, abrir Nueva lista y enfocar Nombre mientras Gboard muestra su aviso de tamaño. | El aviso deja temporalmente visible sólo el pie. Tras cerrarlo, nombre y acciones caben con el teclado abierto. Baja. [Aviso](build/stage6.3/lista-ime-200-final/aviso-gboard.png) · [Formulario](build/stage6.3/lista-ime-200-final/ime.png). | SoniqPlaylistEditorView.kt / SoniqPlaylistEditorView.swift. | Comprobar el contraste y el desplazamiento con teclados físicos y otras variantes de IME. El espacio de escritura depende de la altura del teclado. |
| BG-05 | Máscara de icono llena en ciertos lanzadores. Comparar icono de inicio con las formas circular y cuadrada sobre distintos temas. | Aviso IconLauncherShape. Baja. [QA de 6.3](STAGE_6_3_QA_REPORT.md). | mipmap de SONIQ / AppIcon de iOS. | Revisar recorte y áreas de seguridad con aprobación de diseño. Riesgo de cambiar marca y consistencia del icono. Depende de referencias de arte. |
| BG-06 | Cola extrema por interfaz. Abrir una cola activa de 10.000 pistas reales, desplazar, reordenar y restaurarla tras un cierre. | Algoritmo probado con 10.000 UUID sintéticos. Transporte IPC y restauración prolongada en esa escala pendientes. Media. [6.2 QA](STAGE_6_2_QA_REPORT.md). | PlaybackQueue.kt y NowPlayingController.kt / PlayerViewModel.swift y NowPlayingController.swift. | Medir el coste de serialización y de UI antes de estudiar paginación. Riesgo de romper la coherencia del orden o la restauración. Depende del corpus real aislado y Perfetto. |

El alcance arquitectónico permanente incluye Standard, Neón y Aurora y las dos nuevas responsabilidades Swift de letras se registran como diferencia del HEAD de iOS. Su implementación requiere autorización específica.

## Etapa 7.1

| ID | Corrección | Estado | Comprobación física pendiente |
|---|---|---|---|
| 7.1-01 | Portadas de la sesión multimedia | Implementada · pendiente de aceptación física | Comparar la portada en bloqueo y ajustes rápidos. Cambiar entre pistas con y sin arte y entre pistas de un mismo álbum. |
| 7.1-02 | Indicador de salida de audio | Implementada · pendiente de aceptación física | Cambiar la ruta efectiva entre altavoz, auriculares, Bluetooth y USB, cuando estén disponibles, sin reiniciar SONIQ. |
| 7.1-03 | Acción Buscar y minirreproductor al escribir | Implementada · pendiente de aceptación física | Pulsar la lupa conservando consulta, resultados y posición. Confirmar que el mini reaparece abajo al cerrar el teclado. |
| 7.1-04 | Género «Desconocido» | Implementada · pendiente de aceptación física | Abrir el género y revisar recuento, reproducción, aleatorio y orden visible de la cola. |
| 7.1-05 | Desplazamiento de títulos largos | Implementada · pendiente de aceptación física | Comparar títulos largos y cortos en las cuatro superficies. Revisar animaciones desactivadas y conservar la geometría. |
| 7.1-06 | Margen exterior de Carpetas | Implementada · pendiente de aceptación física | Llegar a Carpetas por toque y gesto, y comparar su margen con el de Canciones. |

[Informe 7.1](build/stage7.1/STAGE_7_1_REPORT.md).
