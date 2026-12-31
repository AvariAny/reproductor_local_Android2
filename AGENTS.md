# Trabajo en SONIQ

La arquitectura espejo es permanente. Antes de tocar un componente leer [su contrato](docs/FUNCTIONAL_CONTRACT.md), [la matriz](docs/PARITY_MATRIX.md), ambos archivos y sus consumidores. Revisar la referencia Swift y adaptar únicamente Android. Mantener los informes históricos y [el registro de cambios](docs/CHANGELOG.md).

## Componentes

Cada responsabilidad aplicable exige un Swift y un Kotlin independientes, con mismo nombre base, sufijo, jerarquía relativa, contrato y lugar de despacho. Para introducirla, localizar primero la autoridad existente, definir entradas, salidas y prueba, adaptar el componente Kotlin y conectarlo a consumidores reales. No crear envoltorios vacíos, copias de catálogo ni relojes o colas independientes. Justificar movimientos, fusiones y excepciones en [adaptaciones](docs/PLATFORM_ADAPTATIONS.md). Conservar las variantes y compartir reglas entre temas.

## Integridad y validación

Respetar alcance y permisos de cada tarea. No reiniciar datos, cambiar identidad o firma, exponer rutas privadas ni escribir en audio original. Reintentar errores recuperables sin perder UUID ni relaciones. Probar migraciones, identidad y sesión si cambian. Verificar diff y compilación disponible. Distinguir resultados del dispositivo y aceptación. No ejecutar commit, push, merge, reset, operaciones destructivas o publicación sin autorización expresa. No descartar cambios ajenos.

## Sincronización unidireccional iOS → Android

Reproductor_Local_iOS es exclusivamente de lectura, incluidos código, documentación, pruebas, Xcode e índice Git. Toda creación, traslado, cambio, documentación y entrega se realiza en reproductor_local_Android2. Nunca ejecutar tareas que escriban en iOS. Verificar rama, HEAD, estado, huellas e índice antes y después de cada etapa. Ante cualquier diferencia inesperada en iOS detener e informar sin restaurar.

Usar docs/ARCHITECTURE.md como guía canónica y cotejar su referencia ReproductorLocal/ARCHITECTURE.md. Consultar la contraparte y consumidores antes de cambiar arquitectura o interfaz. Preservar capacidades aprobadas, identidad y datos locales. Las pruebas físicas requieren autorización expresa del propietario. Registrar por separado inspección, compilación y validación física.

## Android

Conservar un módulo con Kotlin, Compose, MVVM ligero, Media3, Room, DataStore y SAF. Paquetes en minúsculas y ContentView en raíz. MainActivity corresponde a MyApp. Mantener SongLibrary, ThemeStore, AudioPlayerService y NowPlayingController. Consultar Swift en lectura y las referencias disponibles en design-reference/ios/soniq antes de cambiar UI, documentar referencias faltantes y excluirlas del APK. Para SAF, resolver primero identidad y permisos IM-02, huella IM-03 y árbol IM-01. Liberar solo grants huérfanos tras persistir. Registrar evidencia por ID histórico de PENDING_TASKS cuando proceda. PF-01 de 500, 2000 y 10000 pistas sigue aplazado.
