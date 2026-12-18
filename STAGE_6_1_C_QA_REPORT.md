# QA · 6.1 C

El Pixel 7 aislado usa API 37. Los cambios de escala, resolución, teclado y navegación se limitaron a ese emulador. Las capturas de contraste usan el mismo catálogo de seis audios y el mismo APK de B.2 como línea base.

- Compilación, APK de pruebas, pruebas JVM y lint. [Gradle de entrega](build/stage6.1C/gradle-entrega.log) · [Lint](build/stage6.1C/lint.html).
- La matriz del APK de entrega completó 480 × 950 px a 130 % y 200 %, 1080 × 2400 px a 100 % y 1440 × 2600 px a 100 %. A 200 % se registraron el buscador íntegro, el avatar, Editar perfil y los controles del formulario con IME. El editor de listas se abrió y mostró las acciones de pie; su captura con IME a 200 % queda pendiente. [Matriz](build/stage6.1C/matriz-nucleo.log) · [B.2](build/stage6.1C/compacto-antes.log) · [Capturas actuales](build/stage6.1C/despues/).
- La primera compilación de 6.1 C obtuvo 36 aprobadas y 9 omitidas por condición. El APK de entrega sustituyó la lectura del ancho de configuración por el ancho real de la ventana, con la matriz visual repetida. [Suite general de la primera compilación](build/stage6.1C/general/instrumentation.log).
- [APK 6.1 C](build/stage6.1C/SONIQ-6.1C-debug.apk) · [SHA-256](build/stage6.1C/SHA256SUMS.txt).

El candidato 6.3 repitió el editor de listas a 480 × 950 px y 200 %. Tras cerrar el aviso de tamaño de fuente de Gboard, se escribió el nombre y se comprobaron los botones con el teclado visible. La prueba se canceló sin guardar una lista. [Captura con teclado](build/stage6.3/lista-ime-200-final/ime.png) · [Registro](build/stage6.3/editor-ime-200-final.log).

La aceptación física de B.2 fue comunicada por el usuario. La validación visual de 6.1 C en hardware queda pendiente en esta entrega.
