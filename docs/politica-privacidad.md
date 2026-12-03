# Política de privacidad

**WikiFan para Heartopia**  
Etiqueta del launcher: **WikiFan Heartopia**  
Versión de la política: 2.0.2 — 2 de diciembre de 2026  
Fecha de última actualización: 2 de diciembre de 2026  
Contacto: anibalortiz.dev@gmail.com  
Texto público: https://anibalortizdev.github.io/guia-heartopia-contenido/

App no oficial, no afiliada ni respaldada por los creadores de Heartopia.

## Responsable del tratamiento

La responsabilidad del tratamiento de los datos de esta app es de su desarrollador. Para cualquier consulta, acceso, rectificación o borrado: **anibalortiz.dev@gmail.com**.

## Qué es esta app

Es una guía para consultar criaturas, peces, recetas, horarios, clima, aficiones y anotaciones propias. Si tú lo activas, también puede mostrar temporizadores y contadores flotantes sobre otras apps. No controla el juego, no lee su pantalla y no pulsa nada por ti. No hay cuenta de usuario ni servidor propio. Solo si tú decides escribir al desarrollador desde el menú de comentarios, tu mensaje se envía a un servicio de formularios que lo reenvía por correo.

## Datos que se quedan en el dispositivo

- **Perfil:** nombre, país, zona horaria y región elegidos.
- **Avatar:** si eliges una foto, entra por el selector de Android sin permiso de almacenamiento. Se recorta en el teléfono y se guarda solo en el almacenamiento interno de la app; no se sube a ningún servidor.
- **Progreso:** fichas marcadas, colección, anotaciones de criaturas, cultivos y recetas de las aficiones, códigos vistos y filtros de búsqueda.
- **Recordatorios:** cultivos y franjas horarias marcados y preferencias de avisos. Son notificaciones locales; en Android 13 o superior se pide `POST_NOTIFICATIONS` solo al activarlos.
- **Anuncios y recompensas:** cuándo termina el periodo sin anuncios obtenido por un vídeo, el desbloqueo del calendario y el de las alarmas de siembra.
- **Código de acceso:** el código introducido, su identificador de activación y la fecha de la última comprobación se guardan en el almacenamiento interno de la app. Se eliminan al desvincular el dispositivo o al borrar los datos de la app. Tampoco se incluyen en copias de seguridad ni en la transferencia a otro teléfono.
- **Comunidad:** el nombre opcional de tu comunidad y las posiciones o estilos que eliges al crear una imagen se guardan en el teléfono. Las imágenes PNG se generan en el dispositivo y, si las compartes, salen por la hoja de compartir de Android; la app no las sube a un servidor propio.
- **Overlay flotante:** si lo activas, se guardan en el teléfono el estado de encendido, los temporizadores y contadores (nombre, tipo, tiempo o cifra) y la posición de la pestaña y de cada botón. No salen del dispositivo.
- **Respaldo:** la exportación genera un archivo JSON con el perfil, la colección, las aficiones, los ajustes y el avatar, en la ubicación que eliges. Importar reemplaza los datos del teléfono previa confirmación. El archivo no se envía a ningún servidor: guárdalo con seguridad. El código de acceso no se incluye en ese respaldo.

Borrar los datos de la app o desinstalarla sin respaldo elimina esa información del teléfono.

## Overlay flotante (Ayuda de tiempo)

El overlay es opcional. Para encenderlo, en Inicio usas el botón «Mostrar overlay». Android te lleva a los ajustes del sistema para conceder el permiso especial **«Mostrar sobre otras apps»** (`SYSTEM_ALERT_WINDOW`). Si no lo concedes, el resto de la guía sigue funcionando igual y el overlay no se muestra.

Con el permiso y el overlay activos, la app dibuja una pestaña en el borde izquierdo y, si tú los configuras, botones flotantes de temporizadores (cuenta regresiva o progresiva) y contadores de clics sobre otras apps, incluido el juego. Puedes moverlos, agregar más o quitarlos desde esa pestaña. La pestaña y los botones solo reciben los toques que caen sobre ellos: no leen el contenido de la pantalla de otras apps, no capturan ni inyectan toques fuera de sus propios controles y no pulsan nada en el juego por ti. Cuando abres el panel de configuración, ese panel ocupa parte de la pantalla hasta que lo cierras.

Mientras el overlay está encendido, un **servicio en primer plano** mantiene una notificación persistente («Overlay de WikiFan activo») para que sepas que sigue visible y puedas apagarlo desde ahí, con la acción «Apagar», o desde el botón «Ocultar overlay» de Inicio. Cuando un temporizador de cuenta regresiva llega a cero, el teléfono puede vibrar.

La configuración y el estado del overlay se quedan en el almacenamiento local de la app (DataStore). No se envían a un servidor del desarrollador ni a terceros.

## Contenido público que descarga la app

La app puede descargar desde https://anibalortizdev.github.io/guia-heartopia-contenido/ el manifiesto, las fichas, los horarios, el clima y, si se publican, las imágenes. También consulta ese mismo sitio para comprobar si hay una versión nueva del contenido. Es una descarga anónima: no envía tu nombre, tu colección, tu avatar ni la configuración del overlay. Los archivos se guardan en caché para no repetir la descarga.

## Actualizaciones de la app

La app puede consultar a Google Play si hay una versión nueva e invitarte a abrir la ficha de la tienda. Esa comprobación la gestiona Google Play; no envía tu perfil, tu colección ni el overlay a un servidor del desarrollador.

## Comentarios y preguntas

Si usas el menú «Comentarios y preguntas», la app envía por HTTPS el texto que escribas y, solo si lo indicas, el correo que introduzcas para que el desarrollador pueda responderte. El envío va a un formulario de **Google Forms** alojado en la cuenta del desarrollador; la app no abre el correo ni el navegador y no guarda una copia del mensaje en tu dispositivo ni en un servidor propio. Las respuestas quedan en ese formulario, al que solo tiene acceso el desarrollador.

Estos mensajes no se usan para publicidad, no se comparten con otros usuarios y no sirven para seguimiento entre apps. Puedes pedir la rectificación o el borrado de lo que enviaste escribiendo a ese mismo correo.

## Códigos de acceso

Si introduces un código de acceso, la app lo envía por HTTPS al servicio de verificación de **Polar.sh** para comprobarlo y registrar el dispositivo. Junto al código se envían el fabricante y el modelo del teléfono (como etiqueta del dispositivo) y un identificador de la activación. La dirección IP del dispositivo es visible para ese servicio como parte de la conexión.

Mientras el acceso esté activo, la app consulta ese servicio cada 72 horas con el código y el identificador de la activación para confirmar que sigue vigente. Si usas «Desvincular este dispositivo», se envían esos mismos datos para liberar el registro y se borra la copia local. Con el acceso activo, la app no solicita anuncios.

Estos datos se usan solo para verificar y gestionar el código de acceso. No se usan para publicidad, no se comparten con otras apps ni se envían a un servidor del desarrollador. No se recogen datos de contacto. Si no quieres enviarlos, no introduzcas un código: la guía sigue funcionando igual y mostrará anuncios según tu consentimiento. Puedes pedir la rectificación o el borrado de lo asociado al código escribiendo a anibalortiz.dev@gmail.com.

## Permisos

- `INTERNET` y `ACCESS_NETWORK_STATE`: contenido público, anuncios, envío de comentarios, consulta de actualizaciones en Google Play y verificación de códigos de acceso.
- `POST_NOTIFICATIONS`: avisos locales, solo si los activas, y la notificación del overlay mientras está encendido.
- `RECEIVE_BOOT_COMPLETED` y `WAKE_LOCK`: reprogramar avisos al reiniciar el móvil.
- `SCHEDULE_EXACT_ALARM`: avisos a la hora exacta (Android 12+).
- `com.google.android.gms.permission.AD_ID`: identificador de publicidad de Google.
- `SYSTEM_ALERT_WINDOW` («Mostrar sobre otras apps»): dibujar la pestaña, el panel y los botones del overlay sobre otras apps, solo si tú lo activas y lo concedes en los ajustes del sistema.
- `FOREGROUND_SERVICE` y `FOREGROUND_SERVICE_SPECIAL_USE`: mantener el overlay visible con una notificación persistente mientras está encendido.
- `VIBRATE`: vibrar cuando un temporizador de cuenta regresiva llega a cero.

No pedimos ubicación, contactos, micrófono, cámara ni archivos del almacenamiento compartido.

## Anuncios, UMP y consentimiento en España y la Unión Europea

La app muestra anuncios de Google AdMob: un banner separado del contenido y de los botones, intersticiales ocasionales y vídeos opcionales a cambio de una recompensa (quitar anuncios temporalmente, desbloquear el calendario, activar alarmas de siembra o compartir imágenes en Comunidad). Los anuncios solo se muestran dentro de la app; el overlay flotante no muestra publicidad.

Antes de pedir cualquier anuncio se usa **User Messaging Platform (UMP)** de Google, el formulario oficial para el Espacio Económico Europeo y otros territorios regulados. La app nunca marca el consentimiento como aceptado por su cuenta:

- **Aceptas:** se piden anuncios personalizados.
- **Rechazas:** no se pide ningún anuncio (sin banner ni intersticiales).
- **Falla el formulario o la consulta:** tampoco se pide ningún anuncio y Ajustes ofrece «Reintentar consentimiento de anuncios».
- **Anuncios no personalizados:** si se activa esa opción, las peticiones van con `npa=1`, sin personalización. No se usa como fallback automático.

Puedes cambiar o retirar tu decisión cuando quieras en **Ajustes → Opciones de privacidad de anuncios**. Retirarla vuelve a dejar la app sin anuncios. Ver un vídeo recompensado quita los anuncios durante un tiempo limitado o desbloquea una función concreta, y no modifica tu consentimiento.

Cuando se pide un anuncio, Google puede tratar el identificador de publicidad (`AD_ID`), la dirección IP y datos técnicos del dispositivo (modelo, idioma, versión del sistema) según su política y tus opciones. Google y sus socios los usan para mostrar, medir y mejorar anuncios, y pueden compartirlos con terceros según la política de Google. Esta app no vende esos datos, no tiene servidor que los guarde y no añade SDK de analítica, atribución ni redes sociales.

- Política de Google: https://policies.google.com/privacy
- Anuncios de Google: https://policies.google.com/technologies/ads

## Menores

La app no está dirigida a menores de 16 años y no pide datos personales a menores. Si eres menor, úsala con autorización de tu persona tutora.

## Cambios en esta política

Si cambia algo, se actualizan este texto y su versión, y se publica en https://anibalortizdev.github.io/guia-heartopia-contenido/

## Responsable

Correo: anibalortiz.dev@gmail.com
