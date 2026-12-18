
# Plan definitivo de finalización · SONIQ Android2

Plan originado en la auditoría 4.1 del 15 de diciembre de 2026. La etapa original 13 incluye el diagnóstico 6.1 A, la implementación arquitectónica y de QA de 6.1 B y la recuperación de componentes y correcciones de 6.1 B.1. La aprobación física de B.2 y la autorización consecutiva de 6.1 C, 6.2 y 6.3 se registran en el informe maestro. [Resultados de 5.1](STAGE_5_1_REPORT.md). [Auditoría integral](FINAL_AUDIT_REPORT.md) · [Pendientes con criterios y pruebas](PENDING_TASKS.md) · [Matriz del árbol real](IOS_ANDROID_PARITY_FINAL_AUDIT.md).

## Alcance aprobado

SONIQ es el tema operativo. Las fichas de Neón y Aurora abren las dos demostraciones de la etapa original 12. Cada una muestra arte, paleta, gradientes, tipografía y transporte ilustrado. Habrá un solo servicio, ExoPlayer, sesión activa, catálogo, Room y DataStore. Standard, Neón y Aurora tienen implementación operativa completa pendiente. Los archivos de sus variantes siguen en el alcance arquitectónico permanente junto con los puntos comunes de extensión. Las colecciones, los detalles y los formularios operativos son SONIQ.

Se conserva la política Android de guardar posición y detener audio al quitar Recientes. Inicio, bloqueo y cambio de app deben mantener la reproducción. El alcance incluye un ecualizador informativo según Swift. El ajuste de audio DSP, AirPlay, Cast, widgets y migrar la biblioteca entre dispositivos quedan fuera del plan de finalización.

## Evaluación del checklist original, del 0 al 13

Las etiquetas provienen del checklist de 14 etapas que compartiste en «Auditar y comparar apps». El `ROADMAP.md` del repositorio utiliza otra agrupación y enumera las etapas de implementación del 0 al 6. El documento preliminar del directorio GitHub usa un tercer orden, del 1 al 7. [Checklist original en la conversación](https://chatgpt.com/c/6b1f618a-c5b0-83e8-ba28-19af8f207d04) · [Roadmap del repositorio](ROADMAP.md).

| Etapa original | Estado | Correspondencia aproximada en Android2 | Evidencia y cierre restante |
|---|---|---|---|
| 0 · Auditoría del proyecto iOS | Completada | 0 y revisión 4.1 | Auditoría iOS original e inventario exhaustivo actualizado. |
| 1 · Fundación del proyecto Android | Completada | 1 | Kotlin, Compose, Gradle Wrapper, Git, MVVM y proyecto instalable en AVD. |
| 2 · Modelos y persistencia | Completada | 1, 2, 3.2 y 4 | Song, resúmenes, listas, Room v6, preferencias. Migraciones y pruebas de persistencia. La raíz y los datos de perfil se contabilizan en sus funciones. |
| 3 · Importación y metadatos | Cierre funcional propuesto | 1, 2, 5.1 y 5.1.1 | Archivos, etiquetas, recuperación, árbol SAF y MediaStore. Compatibilidad por API, proveedores SAF y almacenamiento extraíble siguen abiertos. IM-01–06. |
| 4 · Motor de reproducción | Completada | 3, 3.1, 3.2 y 4 | Servicio único, MediaSession, cola, avance, foco, checkpoint, edición y contexto. La corrección 5.1.1 incorpora una secuencia aleatoria editable y restaurable. Las pruebas y la aceptación física se registran en RP-01/RP-02/RP-03 y QA-01. |
| 5 · Sistema de temas | Cierre funcional aceptado | 1–3 y 5.2 | SONIQ predeterminado y persistente. La aceptación física de 5.2 cubre su checklist de 21 comprobaciones. TH-01. |
| 6 · Estructura principal | Completada | 1, 4 y 5.1.1 | Biblioteca con cabecera de geometría compartida, siete pestañas, detalle, pila guardable y mini. Robustez de la prueba y fidelidad fina en NV-01 y VS-01. |
| 7 · Canciones y favoritos | Cierre funcional por equivalencia | 2, 4 y revisión 5.2–5.3 | `SoniqSongsView.swift` mantiene el orden del catálogo y la búsqueda por título. `SoniqFavoritesView.swift` permite invertir el orden por fecha de favorito. Android reproduce ambas reglas. Las matrices de compatibilidad y accesibilidad siguen abiertas. |
| 8 · Álbumes y artistas | Completada | 4 | Agrupación, portadas, detalles y reproducción contextual. El detalle de artista incluye pistas por decisión aprobada. |
| 9 · Listas, géneros y carpetas | Cierre funcional propuesto | 4, 5.1 y 5.1.1 | CRUD y relaciones presentes, procedencia y orden visible compartido con el reproductor. Compatibilidad SAF, almacenamiento extraíble y cobertura NV-02 quedan por validar. |
| 10 · Reproductor completo | Completada | 3, 3.1, 3.2 y 4 | SONIQ muestra arte, progreso, corazón, cola y selector nativo. Bluetooth/cable y comparación final por dispositivo quedan en RP-03/VS-01. |
| 11 · Perfil y configuración | Cierre funcional aceptado | 4 y 5.2 | Perfil, avatar, datos Room, temas, importación, permisos y ecualizador informativo. Aceptación física de 5.2 registrada en PR-01/02. |
| 12 · Temas Neon y Aurora | Cierre funcional aceptado del alcance reducido | 5.3 | Dos demostraciones visuales desde el selector. SONIQ sigue como tema operativo y Standard queda diferido. El usuario informó 12 comprobaciones físicas satisfactorias. TH-01. |
| 13 · Auditoría final | Diagnóstico 6.1 A y cambios 6.1 B entregados. Validación física y bloques posteriores pendientes | 6.1 arquitectura y fidelidad, 6.2 rendimiento, 6.3 validación final | [Auditoría 6.1](STAGE_6_1_AUDIT_REPORT.md) · [Plan de correcciones](STAGE_6_1_CORRECTION_PLAN.md). Restan correcciones y validación de compatibilidad, hardware, accesibilidad, rendimiento y distribución. |

## Corrección 5.1.1

La corrección se vincula con las etapas originales 3, 4, 6, 9 y 10 del checklist de 14 etapas. Incluye importación automática por MediaStore (IM-06), cola aleatoria (RP-02), cabecera compartida (VS-01) y Siguiente deshabilitado (QA-02). La validación se registra por dispositivo y por criterio. [Informe de la corrección](STAGE_5_1_1_REPORT.md) · [Pendientes](PENDING_TASKS.md).

El usuario aprobó la corrección 5.1.1 mediante **17 pruebas físicas satisfactorias** al autorizar 5.2 el 16 de diciembre de 2026. La autorización registra el total agregado. [Informe histórico de 5.1.1](STAGE_5_1_1_REPORT.md).

## Etapa 5.2

Perfil local y editor de foto, configuración con estadísticas de catálogo, selector de temas SONIQ y ecualizador informativo. [Informe 5.2](STAGE_5_2_REPORT.md) · [Pendientes](PENDING_TASKS.md).

Al autorizar 5.3, el usuario marcó **21 comprobaciones físicas satisfactorias** de 5.2. Esta aceptación funcional se registra por separado de los resultados automatizados históricos. [Informe de etapa 5.2](STAGE_5_2_REPORT.md).

## Etapa 5.3

Dos demostraciones visuales en la etapa original 12. Las vistas usan la paleta y la portada de iOS y conservan la sesión activa de SONIQ. [Informe de etapa 5.3](STAGE_5_3_REPORT.md) · [Pendientes de auditoría](PENDING_TASKS.md#pendientes-consolidados-para-la-auditoría-final).

El usuario informó **12 comprobaciones físicas satisfactorias** de 5.3 al autorizar la auditoría 6.1. La aceptación se conserva separada de la instrumentación actual y de las aceptaciones físicas de 5.1.1 (**17**) y 5.2 (**21**). [Informe histórico de 5.3](STAGE_5_3_REPORT.md).

## Etapa original 13 · Seguimiento desde 6.1

| Bloque de implementación | Estado y condición de avance |
| --- | --- |
| 6.1 · Diagnóstico y plan | Cotejo 128 Swift y 123 Kotlin, 78/127 y 74/92 nominales, 32/6/0 funcionales. Los 18 faltantes del alcance reducido tienen decisión individual. [Matriz](FINAL_ARCHITECTURE_MATRIX.md) · [Cobertura](FINAL_FUNCTIONAL_COVERAGE.md) · [Visual](FINAL_VISUAL_AUDIT.md). |
| 6.1 B · Arquitectura y QA | Once componentes recuperados, siete delegaciones justificadas, 85/92. Se aprobaron **tres pasadas consecutivas** de la suite general sobre el APK de entrega. [Informe](STAGE_6_1_B_REPORT.md) · [Resultado QA-01](STAGE_6_1_B_QA_REPORT.md). |
| 6.1 B.1 · Arquitectura, avatar, slider y gestos | AR-01 recupera siete puntos comunes. Estructura 92/92 reducida y 96/127 original. Tres pasadas generales y ocho casos condicionados aprobados. Validación física pendiente. [Informe](STAGE_6_1_B_1_REPORT.md) · [QA](STAGE_6_1_B_1_QA_REPORT.md). |
| 6.1 C · Correcciones visuales | Adaptaciones verificadas en emulador. La aceptación física de estas correcciones queda pendiente. [Informe](STAGE_6_1_C_REPORT.md). |
| 6.2 · Rendimiento | Benchmark Room de 500, 2.000 y 10.000 registros e importación real de 500 archivos. Las cifras físicas y los ensayos de larga duración quedan pendientes. [Informe](STAGE_6_2_REPORT.md). |
| 6.3 · Compatibilidad y seguridad | Se documentan APIs ejecutadas, datos y privacidad del candidato. La validación física y la auditoría definitiva quedan para la revisión del usuario. [Informe](STAGE_6_3_REPORT.md). |

## Secuencia A–E resultante de la auditoría 4.1

Esta tabla preserva la secuencia histórica que organizó las etapas anteriores. Para el estado vigente y las nuevas puertas se usa el seguimiento de la etapa original 13.

| Bloque | Prioridad y dependencias | Entrega | Puerta de aceptación |
|---|---|---|---|
| A · Base reproducible y correcciones de integridad | IM-02 y diagnóstico QA-01 en paralelo. Luego RP-01 y NV-02 | Fixtures reproducibles y claros, identidad/grants coherentes, orden contextual y checkpoint comprobados | Suite verde con corpus conocido. Recientes, reinicio, cola, formato corto/largo y actualización preservan UUID, posición según política y relaciones. Confirmar álbum visible al desplazarse, no depender de coordenadas de una pantalla. |
| B · Carpeta raíz e importación a escala | Secuencia obligatoria IM-02 → IM-03 → IM-01. Integrar progreso y cancelación de IM-05 en el recorrido. | Picker SAF de árbol, recorrido, reescaneo incremental, exclusiones, cancelación y recuperación. Caracterizar IM-04. | Árbol anidado, segunda pasada idempotente, movimiento, revocación, reinicio, tamaño desconocido y lote parcial, con audio activo. Separar identidad estable de heurística y preservar catálogo frente a errores del proveedor. |
| C · Perfil, ajustes y selector | TH-01 en paralelo con PR-01. PR-02 integra el acceso al cierre de ambos y del punto de importación de B. | Perfil SONIQ, avatar, datos locales, ecualizador informativo y fichas de temas | Cambio de nombre/avatar y persistencia tras reinicio. La etapa original 12 cubre las demostraciones. Cierre/Atrás, Photo Picker y estado sin red. |
| D · Foco en fidelidad, rendimiento y accesibilidad | NV-01/VS-01/VS-02 y QA-02 al disponer de rutas completas. PF-01 precede cambios en consulta/indexación y PF-03. PF-02 comparte el corpus de imágenes de C. | Revisión pantalla por pantalla, trazas de 500/2.000/10.000 pistas, 100 cambios rápidos y auditoría de UI con IME y foco | Diferencias nativas aceptadas y desviaciones registradas. Sin solapamientos del mini/teclado, contraste y TalkBack comprobados. Tiempos, memoria y consumo registrados antes de decidir optimizaciones. |
| E · Candidata de entrega | A–D y validación física RP-03/QA-01. QA-03 cierra distribución. AR-01, DOC-01/02 se ajustan con evidencia. | Candidata firmada y actualización controlada. Informe consolidado de pruebas, decisiones y APK | API 26 y API reciente con datos nuevos y actualización, teléfono con altavoz/BT/cable, bloqueo y Recientes, biblioteca/temas/perfil offline, lint y revisión de permiso/privacidad. Documentar cualquier exclusión aceptada por el usuario. |

En 5.1, el contrato de identidad precede al recorrido y cada pendiente conserva sus criterios de aceptación. Las pruebas preliminares de 100 y 1.000 pistas se registran en 5.1. PF-01 mantiene el perfilado formal de 500, 2.000 y 10.000 pistas. La etapa 5.2 incorporó el perfil y las fichas. La etapa 5.3 completa las demostraciones de la etapa original 12. Cualquier componente espejo nuevo parte de una responsabilidad verificable. [Orden de pendientes y criterios concretos](PENDING_TASKS.md).

## Entrega de los bloques autorizados

[Informe consolidado](STAGE_6_CONSOLIDATED_REPORT.md) · [Compatibilidad y candidata 6.3](STAGE_6_3_REPORT.md) · [Backlog dirigido por el usuario](NEXT_BUGS_AND_DESIGN_BACKLOG.md). La auditoría definitiva, publicación y variantes operativas completas conservan sus propias puertas.
