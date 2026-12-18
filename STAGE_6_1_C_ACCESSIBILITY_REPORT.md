# Accesibilidad · 6.1 C

En el emulador API 37 se activó TalkBack temporalmente y se capturó el foco de accesibilidad en la cabecera de Canciones. Con navegación de tres botones, TAB alcanzó Configuración, Enter abrió el menú y Atrás lo cerró. Los ajustes del emulador se devolvieron a su estado previo. [Registro de accesibilidad](build/stage6.1C/accesibilidad.log) · [Foco de TalkBack](build/stage6.1C/accesibilidad/talkback-tras-gestos.png) · [Foco con teclado](build/stage6.1C/accesibilidad/tres-botones-foco.png).

| Superficie | Comprobación |
|---|---|
| Biblioteca | Pestañas agrupadas y seleccionadas con acción explícita. El buscador tiene una etiqueta y su texto decorativo deja de duplicarla. |
| Minirreproductor y reproducción | Abrir, avanzar, reproducir y pausar tienen etiquetas; la apertura por toque y el cierre por botón o Atrás complementan los gestos. |
| Slider | Control Material con etiqueta y valor de rango. Se conserva el gesto horizontal y se verifica con la instrumentación de sesión. |
| Cola | La manija ofrece las acciones de mover hacia arriba y abajo. Se conservaron los gestos y la comprobación de reordenamiento. |
| Formularios | El encabezado de la hoja expone el título. Los campos conservan etiquetas, orden de escritura y controles visibles con IME. |
| Demostraciones | El transporte es una ilustración sin acciones ni foco de botón. |

Contraste calculado con colores declarados y luminancia relativa sRGB. Texto del buscador sobre su fondo 3,93:1 → 4,97:1. El estado del resumen alcanza 7,68:1, su texto secundario 6,45:1 y el texto de metadatos del mini sobre su azul oscuro 6,76:1. Las cifras son muestras, con el fondo superior de cada gradiente cuando aplica. [Guía de accesibilidad Android](https://developer.android.com/guide/topics/ui/accessibility/apps) · [Escalado del texto](https://developer.android.com/develop/ui/compose/accessibility/scalable-content).

Quedan para revisión manual en dispositivo la locución, el orden completo de foco con TalkBack, la restauración del foco en cada modal, la prueba con teclado físico y la matriz completa de objetivos táctiles y contrastes.
