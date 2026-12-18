# Seguridad y privacidad · 6.3

| Área | Revisión y decisión |
|---|---|
| Componentes exportados | MainActivity conserva el acceso del lanzador. MediaSessionService permanece exportado para los controles de Android. Se rechazan controladores sin confianza y se conservan los controles legítimos de reproducción. Los comandos propios de selección, edición y limpieza de cola exigen UID y paquete de SONIQ y excluyen al cliente de notificaciones de Media3. |
| Extras de sesión | Media3 1.7.1 enlaza su controlador de notificaciones con el UID de SONIQ y replica sus extras en la sesión de plataforma. El filtro distingue ese controlador y la cola/contexto se entregan sólo al cliente interno. El nuevo controlador interno recibe la instantánea al conectar. |
| Permisos e Intents | Sólo se solicitan los permisos de lectura que corresponden a la versión de Android y los necesarios para reproducción de primer plano. PendingIntent de apertura es explícito e inmutable. SAF mantiene los grants de sólo lectura y comparte únicamente URI concedidos por el selector. |
| Datos privados | Room, preferencias, avatar y cachés viven en almacenamiento de la aplicación. Los XML excluyen almacenes de credenciales y del dispositivo de copia en nube y transferencia. Se mantiene allowBackup=false en el manifiesto. |
| Registros | Los avisos de grants y persistencia conservan el tipo de error y dejan de imprimir mensajes que podrían incluir URI o rutas. |
| Identidad y archivos | Se conserva el contrato de UUID, metadatos y huella SHA-256 completa. La liberación de grants depende de que ya no tengan consumidores. |
| Dependencias y firma | Se conserva el árbol runtime declarado. El APK debug se usa para pruebas. La configuración de release carece de firma de producción autorizada. El manifiesto fusionado excluye INTERNET y conserva ACCESS_NETWORK_STATE, aportado por Media3, además del permiso de receptor interno de AndroidX. El alcance de dependencias es un inventario local, sin auditoría de avisos externos. [Permisos fusionados](build/stage6-final/apk-permisos.log). |

La primera ejecución de privacidad detectó que filtrar sólo por UID y paquete incluía por error el cliente de notificaciones. La prueba verifica la reconexión interna, la ausencia de contexto/UUID en la sesión de plataforma y la pausa desde su transporte. [Primer intento](build/stage6.3/privacidad-controlador/instrumentation.log) · [Regresión final](build/stage6.3/privacidad-final/instrumentation.log).

[Reglas de copia Android](https://developer.android.com/identity/data/autobackup) · [Contrato MediaSession](https://developer.android.com/reference/androidx/media3/session/MediaSession) · [Dependencias runtime](build/stage6.3/dependencias-runtime.log).
