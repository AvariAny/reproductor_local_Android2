# Contrato funcional de SONIQ

CAT-01 cubre biblioteca, IMP-01 importación, DATA-01 persistencia, PLAY-01 transporte, LYR-01 letras y UI-01 interacción. Los estados se refieren a inspección de código. Las extensiones Android siguen activas. La referencia no incluye un compromiso de igualdad física.

| ID | Función | Estado estático | Comportamiento y límites |
| --- | --- | --- | --- |
| FN-01 | Importación manual | Completa | Selección múltiple y escaneo del archivo enlazado. Validación por proveedor distinta. |
| FN-02 | Detección automática | Adaptación nativa justificada | Swift refresca la raíz al activar y Android observa MediaStore con permiso más el árbol SAF. |
| FN-03 | Vincular, escanear y desvincular carpeta | Adaptación nativa justificada | Elegir y reescanear raíz. Android también permite consultar y desvincular sin borrar catálogo, mejora que debe conservarse. |
| FN-04 | Actualización incremental | Completa | Metadatos incrementales cuando la fuente permanece igual. Android mantiene actualización forzada. |
| FN-05 | Identidad y deduplicación | Adaptación nativa justificada | Ambas conservan identidad por origen. Android usa clave de proveedor, huella y evidencias de MediaStore. Swift renueva bookmark obsoleto durante lectura. |
| FN-06 | Disponibilidad y recuperación | Adaptación nativa justificada | Room mantiene la pista inaccesible y sus relaciones. PendingRestore espera su UUID. Reasignación SAF y permisos requieren dispositivo. |
| FN-07 | Metadatos de pista | Completa | Lectores nativos con títulos de reserva. Etiquetas válidas, portada, nulos y duración. |
| FN-08 | Lectura FLAC | Completa | Lectura de metadatos básicos. Android además extrae letras Vorbis, cf. FN-34. |
| FN-09 | Favoritos | Completa | Favorito por UUID. Swift publica y guarda después. Android actualiza mediante Room y observa el resultado. Error y garantía de guardado en FN-47. |
| FN-10 | Listas, editor y membresía | Completa | CRUD, portada, membresía y orden por UUID. La escritura y los avisos de fallo se comparan en FN-47. |
| FN-11 | Álbumes y detalle | Completa | Clave por título/artista y orden de pistas. El estilo de cabecera se audita en FN-43. |
| FN-12 | Artistas y detalle | Completa | SONIQ conserva la cuadrícula de álbumes. Standard añade filas con selección y contexto del artista. |
| FN-13 | Géneros | Diferencia intencionada de producto | Android mantiene Desconocido para pistas sin etiqueta. |
| FN-14 | Carpetas como sección | Adaptación nativa justificada | Ruta o copia privada frente a FolderSource de SAF y MediaStore. Mantener clave de origen, no agrupar solo por rótulo. |
| FN-15 | Portadas y reserva | Adaptación nativa justificada | Portada de pista, reserva de álbum y recurso de tema con cachés nativas. Validar cancelación y memoria en futura fase. |
| FN-16 | Búsqueda por título | Adaptación nativa justificada | Búsqueda parcial sobre un índice por catálogo. NFKD, plegado de diacríticos y caja Unicode con Locale.ROOT, sigma griega y separadores de espacio, guion y guion bajo. El UUID y el orden original se conservan. Foundation usa la configuración regional y puede resolver otros casos de colación de forma distinta. |
| FN-17 | Orden y reproducción contextual | Completa | Se transmite el orden visible y selección contextual. Los efectos del ciclo de repetición se tratan en FN-20. |
| FN-18 | Transporte, posición y avance | Adaptación nativa justificada | MediaSession expone preparación, reproducción efectiva, pausa, fin y error. AudioPlayerService gestiona las transiciones con la cola existente. |
| FN-19 | Aleatorio | Completa | Aleatorio, contexto y conservación de secuencia. Vuelta del ciclo se trata en FN-20. |
| FN-20 | Repetición | Completa | OFF → ALL → ONE → OFF. Etiquetas, control externo, persistencia, reinicio del orden o barajado nuevo. |
| FN-21 | Cola editable e historial | Completa | Historial, actual, siguientes, edición, limpieza y vuelta de ciclo. Comprobar arrastre y controles remotos. |
| FN-22 | Restauración, posición y arranque en frío | Adaptación nativa justificada | Lectura de sesión previa, filas completas Room y espera ante ausencia. Posición en ms y restauración en pausa. Pendiente verificar cierre real. |
| FN-23 | Controles externos | Adaptación nativa justificada | RepeatMode viaja en ambos sentidos por MediaSession. La disponibilidad de botones depende del controlador. |
| FN-24 | Rutas de audio | Adaptación nativa justificada | AirPlay frente a selección y detección de ruta Android. Sin cambio de permisos para identidad. |
| FN-25 | Segundo plano | Adaptación nativa justificada | AVAudioSession en segundo plano frente a servicio Media3. Checkpoint asociado al ciclo de cada sistema. |
| FN-26 | Interrupción y reinicio de audio | Adaptación nativa justificada | Media3 conserva playWhenReady bajo pérdida transitoria de foco. La fase es INTERRUMPIDA mientras hay supresión. Pausar retira la intención y cancela la eventual reanudación. Pérdida definitiva de foco o salida a altavoz sigue la pausa nativa. El servicio exige intención vigente y reproducción permitida antes de avanzar por final o error. |
| FN-27 | Minirreproductor | Completa | Mini y apertura al reproductor desde biblioteca, detalle o perfil. Android monta el mini en el contenedor padre y contiene la expansión SONIQ. |
| FN-28 | Gestos y navegación | Adaptación nativa justificada | Swift hojas y retorno nativo. Compose paginador horizontal, hoja y gestos de arrastre, con teclado y foco propios. Mantener. |
| FN-29 | Perfil local | Completa | Perfil local para los tres temas, edición, estadísticas y destinos. Quitar avatar y almacenamiento en Perfil son extras Android. |
| FN-30 | Temas operativos | Diferencia intencionada de producto | Los tres temas se conservan. SONIQ inicia Android cuando no hay preferencia y Neon inicia iOS. |
| FN-31 | Ecualizador informativo | Completa | Pantalla informativa, sin efectos DSP. Acceso por tema puede variar según FN-38. |
| FN-32 | LRC y Enhanced LRC | Completa | Marcas LRC, Enhanced, palabras y offset con reloj del motor. Comparar corpus límite en fase autorizada. |
| FN-33 | LRC manual y externo automático | Completa | LRC manual y externo inequívoco. Manual protegido. Android además preserva el estado SUPPRESSED. |
| FN-34 | Detección de letras incrustadas | Exclusiva de Android | USLT, SYLT, Vorbis y MP4/M4A integrados en Android. Ausente en los flujos del iOS actual. Conservar lectura y backfill Android. |
| FN-35 | Letras como texto plano | Exclusiva de Android | Android presenta texto sin reloj. iOS actual requiere timestamps para publicar una letra. |
| FN-36 | Prioridad entre fuentes | Diferencia intencionada de producto | Se mantiene la prioridad manual compartida y se conserva el origen incrustado y la supresión histórica en Android. |
| FN-37 | Compensación por canción y salida | Adaptación nativa justificada | Offset por pista y por salida con claves nativas. Conservar seguridad de ID de salida y bloquear ajustes para texto plano. |
| FN-38 | Ajustes y accesos | Completa | Tres destinos SONIQ. Neon y Aurora abren reproductor, perfil, temas e importación. El ecualizador sigue en Perfil para estos temas. |
| FN-39 | Eliminar letra desde interfaz | Completa | No hay acción Eliminar letra en las vistas auditadas. Android conserva supresión interna histórica. |
| FN-40 | Inspección y limpieza de almacenamiento | Adaptación nativa justificada | Almacenamiento muestra el espacio recuperable y permite actualizar el informe. Confirmar autoriza únicamente las portadas candidatas del informe mostrado. Cancelar cierra el diálogo. La eliminación revalida referencias de Room y sesión bajo bloqueo y actualiza el informe. Vaciar RAM es independiente. |
| FN-41 | Eliminar pista y respetar exclusiones | Adaptación nativa justificada | Swift navega dos JSON con reversión al fallar. Android usa Room y exclusiones de proveedor. Mantener transacciones Android. |
| FN-42 | Distintivo de formato | Completa | Indicador de formato compacto. Las medidas y el contraste esperan validación visual. |
| FN-43 | Cuadrícula y encabezado de álbum | Completa | Dos columnas habituales y separación ajustada por tema. Se mantiene adaptación estrecha SONIQ y falta cotejo visual físico. |
| FN-44 | Versión instalada | Adaptación nativa justificada | Gradle declara versionName 12.7.0 y versionCode 120700. Xcode mantiene su propia numeración. El instalador Android compara versión y firma. |
| FN-45 | Errores en el destino visible | Adaptación nativa justificada | ErrorAlert vive sobre el destino activo y el acuse conserva las pantallas subyacentes. Errores de formulario permanecen en el editor. |
| FN-46 | Observación granular y aislamiento del reloj | Adaptación nativa justificada | Estado sin reloj en biblioteca y transporte. Muestreo separado, filas indexadas, caché y reloj local en progreso y mini. |
| FN-47 | Guardado ordenado y reversión visible | Adaptación nativa justificada | SnapshotWriter ordena cambios. Room publica solo cambios confirmados. Un fallo mantiene la última versión y genera aviso. |
| FN-48 | Formateo y etiquetas reutilizables | Completa | DurationText y PlaybackLabels compartidos por navegación, filas y reproductores. Tiempo restante accesible, totales incompletos y carga diferenciados. |
| FN-49 | Retirar avatar | Exclusiva de Android | Android permite retirar el avatar durante edición y guardar. Mantener. |
| FN-50 | Integraciones de navegación y descubrimiento Android | Exclusiva de Android | Mantener swipe de biblioteca, anclaje con IME y descubrimiento por volumen. Los mecanismos nativos se detallan en FN-02 y FN-28. |
