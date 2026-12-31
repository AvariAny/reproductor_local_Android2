# SONIQ · reproductor local para Android

12.6.0 (120600) · Kotlin, Compose, Media3, Room y DataStore. La biblioteca vincula archivos locales mediante MediaStore y SAF. Incluye siete secciones, cola editable, letras y perfil privado.

La única guía vigente para Android es [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). La referencia de consulta es Reproductor_Local_iOS/ReproductorLocal/ARCHITECTURE.md. Toda adaptación se hace en Android. Los informes y planes por etapa, los árboles previos y las matrices históricas de la raíz conservan la evidencia de su fecha.

## Trabajo local

Abrir el proyecto Android con el SDK 35 y JDK compatible. Ejecutar `node tools/check-parity.mjs` con los dos proyectos hermanos y `gradlew.bat :app:assembleDebug` para compilar. El comprobador solo lee. La instalación y la validación física corresponden al propietario.

## Índice vigente

- [ARCHITECTURE](docs/ARCHITECTURE.md)
- [AUDIO_IMPORT](docs/AUDIO_IMPORT.md)
- [AUDIO_PLAYBACK](docs/AUDIO_PLAYBACK.md)
- [BUILD_AND_RELEASE](docs/BUILD_AND_RELEASE.md)
- [CHANGELOG](docs/CHANGELOG.md)
- [DATA_MODELS](docs/DATA_MODELS.md)
- [FUNCTIONAL_CONTRACT](docs/FUNCTIONAL_CONTRACT.md)
- [LYRICS](docs/LYRICS.md)
- [MAINTENANCE](docs/MAINTENANCE.md)
- [PARITY_MATRIX](docs/PARITY_MATRIX.md)
- [PERSISTENCE](docs/PERSISTENCE.md)
- [PLATFORM_ADAPTATIONS](docs/PLATFORM_ADAPTATIONS.md)
- [ROADMAP](docs/ROADMAP.md)
- [SECURITY_PRIVACY](docs/SECURITY_PRIVACY.md)
- [TESTING](docs/TESTING.md)
- [UI_GUIDELINES](docs/UI_GUIDELINES.md)

Leer también [AGENTS.md](AGENTS.md).
