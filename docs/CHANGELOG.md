# Registro de cambios

## 12.7.0 · 120700

Android distingue intención, supresión de audio y fase efectiva de reproducción. Almacenamiento confirma y revalida el conjunto de portadas antes de limpiarlo. El índice incorpora formas Unicode compatibles y más separadores.

## 12.6.0 · 120600

Android adapta la referencia 09ae9902a148edb763c5a8b336520df69583cb14. Se reorganizan 20 archivos del reproductor y se incorporan DurationText, PlaybackLabels, ErrorAlert y SnapshotWriter. Llegan repetición completa, espera de restauración, recuperación acotada, limpieza de portadas, variantes por tema y selección individual de artista en Standard. Se conserva Room 8 y se amplía la lectura de preferencias sin migración destructiva.

El propietario validó SONIQ 12.6 en un teléfono físico con 20 de 20 resultados correctos y sin incidencias físicas o visuales reportadas. Esta versión es la referencia estable para 12.7.

## Historial anterior

El siguiente registro se conserva como antecedente de 11.6. Las afirmaciones sobre trabajo bilateral o cambios Swift no describen la referencia actual. iOS es exclusivamente de lectura.

## 11.6.0 · 110600 · 11.0 a 11.6

iOS main 3f1e8c70da239a15ec895e4aac486bac39ddb205 y Android develop 81da55df5c3d125753b19bd1d6499be216191db5. Los hashes identifican las bases, con los cambios de 11.6 aún locales.

Contratos CAT-01, IMP-01, DATA-01, PLAY-01, LYR-01 y UI-01. Estructura espejo, recuperación, gestión de carpetas, letras, temas, perfil y almacenamiento. Documentación y comprobador local.

Android compiló debug. Pasaron 28 pruebas JVM y 5 pruebas instrumentadas focalizadas en emulador API 37. lintDebug terminó con 0 errores y 22 advertencias. iOS recibió revisión estática y pruebas preparadas, pendientes de Xcode. La validación física de ambas aplicaciones corresponde al propietario.

## iOS

Diario de eliminación, huella incremental, etiquetas y lectura plana. Menú y accesos a almacenamiento y temas. ReproductorLocal/ARCHITECTURE.md corresponde a su etapa histórica.

## Android

Base 10.3 con ajuste 10.3.1. Paquetes de dominio, repositorios sobre Room, reloj, sesión y modelo de letras separados. Recuperados accesos SAF y limpieza de caché. Los informes 10.x y planes de raíz se conservan como historia.
