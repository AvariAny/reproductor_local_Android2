# Fidelidad visual · 6.1 C

Se retomó la comparación dirigida de 6.1 A con 15 WebP iOS y Swift de referencia. Los pares anteriores cubren Canciones, Favoritos, Listas, Álbumes, Artistas, Géneros, Carpetas, detalles, cola, minirreproductor, reproductor y editor de listas. Perfil, editor de perfil, selector de temas, ambas demostraciones y ecualizador se cotejaron por propósito y fuente. Los WebP distribuidos carecen de capturas de esas seis superficies y las diferencias de corpus impiden afirmar igualdad píxel a píxel. No se encontró un documento Figma enlazado. [Auditoría anotada](FINAL_VISUAL_AUDIT.md) · [WebP de iOS](design-reference/ios/soniq/) · [Capturas de colecciones y detalles de Android](build/stage4/).

| Caso | B.2 | 6.1 C |
|---|---|---|
| Biblioteca a 200 %, 480 × 950 px | El estado SIN CONEXIÓN se fragmenta en una columna de caracteres. El buscador queda fuera de la vista inicial. | El estado fluye como bloque. El buscador completo tiene prioridad en el primer viewport. |
| Minirreproductor en 320 dp con texto grande | Título y artista se cortan en una línea y el encabezado decorativo compite con ellos. | Dos líneas para título y artista. Los tiempos y el transporte permanecen disponibles. |
| Perfil compacto a 200 % | El botón Editar perfil queda en el límite del área desplazable. | Avatar y botón caben al abrir la vista con el catálogo de prueba. Las estadísticas conservan la redistribución existente y se alcanzan desplazando. |
| Editor de perfil a 200 % | El encabezado divide Editar perfil en cuatro líneas con palabras partidas. | El título recibe el ancho de la hoja. Cancelar y Guardar quedan en una fila separada con el IME visible. Al escribir, el formulario desplaza la foto por encima del campo si se necesita espacio. |

[Capturas antes](build/stage6.1C/antes/) · [Capturas después](build/stage6.1C/despues/). Las portadas de prueba de Android y los álbumes de los WebP iOS difieren. El parpadeo de portadas permanece en el backlog de refinamiento.
