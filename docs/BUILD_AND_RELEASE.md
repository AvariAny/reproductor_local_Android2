# Compilación y entrega

Android 12.6.0 · versionCode 120600 · applicationId y namespace mx.musicalesdoris.soniq. SDK mínimo 26 y objetivo 35. Usar el wrapper del repositorio y las herramientas locales compatibles. En Windows con JBR 21, ejecutar desde Android `gradlew.bat --offline :app:assembleDebug :app:lintDebug` si las dependencias están disponibles.

El APK de depuración queda en app/build/outputs/apk/debug/app-debug.apk. Registrar SHA-256 de los bytes entregados. No publicar, recompilar en release ni alterar la firma. Para actualizar, comparar primero la firma instalada y el código de versión. Ante incompatibilidad preservar instalación y datos y comunicarla al propietario.
