# SONIQ Android2 · Etapa 5.3

Implementación en `develop`, base `8a131c557f35ae992c35e8a421ceb57826dbe821`. iOS se usó como referencia en `35552f75e306ffefc939609d7c697998f6716a61`. Al autorizar 5.3, el usuario comunicó **21 comprobaciones físicas satisfactorias de 5.2**. Es la aceptación funcional comunicada por el usuario, registrada por separado de las pruebas automatizadas de 5.3. [Informe histórico de 5.2](STAGE_5_2_REPORT.md) · [Roadmap de 14 etapas](FINAL_ROADMAP.md).

## Entrega y arquitectura

- Las fichas de **Neón** y **Aurora** abren sus vistas previas dentro de Temas. El botón Atrás y el gesto de sistema vuelven al selector, que conserva su desplazamiento. SONIQ sigue siendo el tema predeterminado y operativo.
- Las vistas muestran una portada, la tipografía y el transporte ilustrativo de `PlayerView.swift`. Se distinguen por el atardecer de Neón y la onda de Aurora, los halos rosa/violeta y verde/azul, y sus radios y sangrías originales. Las alturas acotadas dejan visibles los controles y la paleta en el emulador. Se usaron el código Swift y `NeonSunset.imageset` como referencia directa. El proyecto disponía de referencias gráficas de SONIQ y del recurso de Neón. No se encontró un archivo de Figma disponible.
- La vista previa recibe solo el descriptor visual, un estado de navegación guardable y su contenido fijo. La composición de los símbolos de transporte no concede acciones de reproducción ni busca el estado de Media3. La misma sesión de SONIQ sigue manejando pista, posición y cola.
- Las variantes de biblioteca y Standard permanecen fuera del alcance reducido. Las cifras estructurales son **78/127 (61,4 %)** en el alcance original y **74/92 (80,4 %)** en el reducido. El auxiliar de demostraciones queda fuera de ambos numeradores. [Matriz Swift–Kotlin y cálculo](IOS_ANDROID_PARITY_FINAL_AUDIT.md#recuento-estructural-en-53).

| Cambio Android | Referencia y responsabilidad |
|---|---|
| `themes/ThemePickerView.kt` y `PlayerTheme.kt` | `Themes/ThemePickerView.swift` y `PlayerTheme.swift`. Conservan selector y descriptor. El destino de muestra se identifica con `LibraryComponent.playerScreen`. La selección operativa conserva el contrato de `ThemeStore.kt`. |
| `themes/ThemeArtworkView.kt` y `theme_neon_sunset_preview.jpg` | `ThemeArtworkView.swift`. Miniaturas reutilizadas, imagen de 768 px derivada del atardecer Swift y símbolo de onda de Aurora. |
| `themes/ThemePreviewView.kt` y `platform/ui/SoniqPageSheet.kt` | Extracto estático de `PlayerView.swift` en la hoja existente. Se sitúa en `themes/` porque el selector lo presenta como muestra visual. Conserva el reproductor estándar y las variantes de biblioteca como rutas diferidas. |
| `SoniqNavigationTest.kt` y `LocalProfileStoreTest.kt` | Validación Android de apertura, Atrás, controles ilustrativos, sesión activa y persistencia tras el reinicio. |

## Evidencia visual

[Selector](build/stage5.3/selector.png) · [Demostración Neón](build/stage5.3/neon.png) · [Demostración Aurora](build/stage5.3/aurora.png)

## Validación

- [APK de depuración](build/stage5.3/SONIQ-5.3-debug.apk). Firma v2 verificada. SHA-256 `136c8f067fb88152ab4f146fffda93343d1032bbc866cfe8f9ef1bda6074a7ff`. [Verificación de firma](build/stage5.3/firma-apk.log).
- Gradle completó `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` y `lintDebug`. **16 pruebas JVM, 0 fallos**. Lint registró 0 errores y 7 avisos. [Salida Gradle](build/stage5.3/gradle.log) · [Informe de lint](app/build/reports/lint-results-debug.html).
- Suite general sobre Android 17, API 37, en emulador. **30 aprobadas, 0 fallidas, 8 omitidas por condición**. [Resultado de instrumentación](build/stage5.3/instrumentacion.log).
- Recorrido de demos, biblioteca y perfil con la hoja compartida. **8 aprobadas, 0 fallidas y 1 omitida por condición**. [Resultado de instrumentación](build/stage5.3/instrumentacion-hoja.log).
- El recorrido de apertura, retorno y continuidad de la sesión pasó en el APK de entrega. [Resultado de instrumentación](build/stage5.3/instrumentacion-apk-final.log).
- Las ocho omisiones de la suite general requerían argumentos o datos específicos. Se ejecutaron aparte los dos casos de MediaStore y las dos pruebas de reinicio. Para árbol SAF por fases, recuperación SAF con cambio de URI, posición ante pista indisponible y corpus de escala se conserva la evidencia previa. La suite general cubrió aleatorio, cabeceras, favoritos, listas y restauración en pausa. [Evidencia de regresiones](build/stage5.3/sesion-y-regresiones.log).
- Neón y Aurora se abrieron con la misma pista en reproducción. Se comprobó el avance de posición según el tiempo transcurrido, la cola y el contexto, el regreso con el botón y con Atrás de Android, y la posición exacta al repetir el recorrido en pausa. Las preferencias de tema y perfil siguieron iguales. Los controles de muestra no ofrecieron acciones accesibles. [Evidencia de sesión activa](build/stage5.3/sesion-apk-final.log).
- MediaStore pasó traslado, renombrado, exclusión y observación durante el audio. La pista SAF de referencia conservó un solo UUID, su permiso y una ruta MediaStore alternativa. [Casos de MediaStore](build/stage5.3/mediastore.log) · [Cruce de rutas en Room](build/stage5.3/coexistencia.log).
- Cambió el ID de arranque de Android. Se restauraron SONIQ, nombre y avatar privado de 512 × 512. La cola, el contexto y la posición de 21.543 ms volvieron en pausa. [Reinicio controlado](build/stage5.3/reinicio.log).
- Con la fuente al 200 %, las dos muestras conservaron el acceso Atrás, las etiquetas y el desplazamiento hasta la paleta. La comprobación se hizo con la jerarquía de accesibilidad de Android. [Neón con texto ampliado](build/stage5.3/neon-fuente-2.0.png) · [Aurora con texto ampliado](build/stage5.3/aurora-fuente-2.0.png) · [Recorrido](build/stage5.3/accesibilidad.log).
- Quedan por ejecutar en 5.3 la matriz de API 26, 32 y 33, la revisión física, TalkBack completo y el perfilado formal. `git diff --check` pasó. El repositorio iOS se verificó limpio en el mismo HEAD.

## Cierre y pendientes

Las etapas originales **5 y 11** quedan cerradas funcionalmente con la aceptación física de 5.2. La etapa **7** se cierra por equivalencia de orden y búsqueda con Swift. La etapa **12** se entrega con alcance reducido a demostraciones visuales. La matriz física de 5.3, las API adicionales, los proveedores, los corpus de rendimiento, la accesibilidad integral y la candidata de distribución quedan en la auditoría final. [Lista consolidada](PENDING_TASKS.md#pendientes-consolidados-para-la-auditoría-final)

La auditoría final espera autorización explícita.
