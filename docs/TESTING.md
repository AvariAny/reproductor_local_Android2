# Validación

Usar los ID de [contrato](FUNCTIONAL_CONTRACT.md). Para cambios de cola y persistencia ejecutar `gradlew.bat :app:testDebugUnitTest --tests "*PlaybackQueueTest" --tests "*SnapshotWriterTest" --tests "*PlaylistTitleTest"`. El lector booleano, las decisiones de espera y el orden de escritura se ejercitan en JVM. No confundirlos con una actualización de instalación ni con transacciones Room en un dispositivo.

Comprobar `node tools/check-parity.mjs`, `git diff --check` y la compilación Android. Ejecutar lint una vez al cierre. Los cambios futuros del esquema requieren casos de migración con datos previos. El propietario valida permisos, audio, restauración, latencia, temas, gestos y rendimiento. No iniciar pruebas físicas sin autorización.
