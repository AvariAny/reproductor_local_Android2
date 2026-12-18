# Persistencia y actualización · 6.3

Se conserva Room v6 con sus migraciones desde v1, el avatar atómico y DataStore, así como la restauración en pausa al volver tras quitar la tarea de Recientes. La regla de transferencia evita copiar permisos vinculados a una instalación junto con los registros que los necesitan.

- En API 36 se comprobó la actualización en sitio sobre el catálogo de 500 archivos de prueba. [Evidencia de actualización](build/stage6.3/api36/).
- En el emulador general se verifican migraciones y persistencia del catálogo, favoritos, listas, perfil, avatar y reanudación de reproducción. Los casos de reinicio y revocación se ejecutan por separado en un AVD aislado. [QA de 6.3](STAGE_6_3_QA_REPORT.md).
- El usuario indicó continuar sólo en emuladores. Quedan pendientes la actualización sobre su instalación física y las pruebas con periféricos.
