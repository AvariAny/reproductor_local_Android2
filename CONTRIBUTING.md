# Colaborar en SONIQ Android

## Antes de un cambio

1. Identificar la etapa autorizada en [ROADMAP.md](ROADMAP.md).
2. Localizar el destino en [IOS_ANDROID_PARITY.md](IOS_ANDROID_PARITY.md), leer el archivo Swift equivalente y verificar su comportamiento en el commit de referencia del [informe](IOS_AUDIT_REPORT.md).
3. Acordar cambios que rebasen la paridad y registrar su motivo. Usar recursos de cadenas para las etiquetas y los estilos compartidos de [DESIGN_SYSTEM.md](DESIGN_SYSTEM.md).

## Convenciones del espejo

Conservar un archivo por equivalente Swift. Sustituir `.swift` por `.kt`, mantener el nombre base y usar minúsculas para cada carpeta que se convierte en paquete. Mantener sufijos como `View`, `Store`, `Controller`, `Service` y `ViewModel`. Los composables conservan el nombre de la vista. Las funciones y propiedades conservan el nombre equivalente cuando el contrato lo permite. Por ejemplo, `Player/Soniq/SoniqQueueView.swift` se localiza en `player/soniq/SoniqQueueView.kt`.

Las variantes visuales viven en archivos independientes, con los mismos estados y acciones compartidos. Si una necesidad técnica obliga a renombrar, mover, dividir o fusionar un componente, documentar el origen, el destino y el motivo. **Actualizar la matriz de paridad con cada cambio de ruta**, además del árbol objetivo cuando corresponda. Registrar las dependencias Android sin contraparte Swift en la tabla de archivos exclusivos y crearlas cuando se usen en la etapa autorizada.

## Compilar y probar

Usar el Gradle Wrapper del repositorio y el JDK/SDK registrados en el [informe de etapa 1](STAGE_1_REPORT.md). En Windows, ejecutar `./gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` desde la raíz. Para dispositivos con depuración habilitada, ejecutar `./gradlew.bat :app:connectedDebugAndroidTest` cuando existan pruebas instrumentadas. Para probar solo en un dispositivo específico, instalar el APK principal y el de instrumentación con ADB y ejecutar AndroidJUnitRunner con el serial elegido.

Usar archivos de audio e imágenes pequeños y redistribuibles. Registrar formato, etiquetas esperadas y procedencia de cada fixture. Cubrir casos de etiquetas ausentes o conflictivas, portadas, archivos inaccesibles y pistas que compartan nombre. Probar sesión y controles de bloqueo en dispositivo físico. Comparar capturas con el mismo contenido, ancho lógico y escala de texto para los tres temas.

Al entregar una etapa, incluir comportamiento verificado, comandos y resultado, dispositivo o emulador, capturas si cambia la interfaz, y cualquier diferencia de plataforma con su justificación. Evitar introducir archivos personales, catálogos de usuario o arte sin procedencia documentada.
