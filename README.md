# WikiFan para Heartopia

Guía companion **no oficial** para Heartopia, de Inryukan (Chile). No está afiliada a los creadores ni a los editores del juego: no controla la partida, no lee la pantalla y no pulsa nada por ti. Los datos de la comunidad no son oficiales.

Paquete: `com.guiaheartopia.app`. Versión **2.0.5** (`versionCode` 65). Aún no está publicada en Play; la ficha de la tienda puede seguir en una versión anterior.

## Qué hay en esta versión

Cinco pestañas en la barra inferior, más **Ajustes** en la barra superior:

| Pantalla | Cómo se abre | Qué hace |
| --- | --- | --- |
| **Inicio** | Pestaña inferior | Saludo, clima del día, cápsulas de temporada, botón de **modo evento** (cuando hay temporada vigente), progreso, tarjeta para **mostrar u ocultar el overlay flotante** (arriba de «Tu colección») y accesos. |
| **Aficiones** | Pestaña inferior | Naturaleza (peces, aves, insectos), Huerto (siembras y flores) y Cocina (recetas e ingredientes), con filtros, marcas de conseguido o certificado y progreso. |
| **Códigos** | Pestaña inferior | Códigos canjeables vigentes, qué regala cada uno y seguimiento local de canjeados. |
| **Calendario** | Pestaña inferior | Clima del año, eventos, Fluorita y Liuliu, en la zona horaria que eliges. |
| **Comunidad** | Pestaña inferior | Crea imágenes PNG (calendario, códigos, Fluorita/Liuliu) y las comparte con la hoja del sistema. Compartir puede pedir un vídeo de recompensa. |
| **Ajustes** | Barra superior | Perfil, país, zona, anuncios y consentimiento, avisos, respaldo, privacidad y términos (se abren en la web). |
| **Bienvenida** | Primer arranque | Nombre, lugar, franja habitual, país y zona; enlaza privacidad y términos. Tutorial de Inryukan y notas de actualización. |

Otras funciones:

- **Overlay flotante (Ayuda de tiempo):** si lo enciendes en Inicio y concedes el permiso del sistema «Mostrar sobre otras apps», aparece una pestaña en el borde izquierdo. Desde ahí configuras temporizadores (cuenta regresiva o progresiva) y contadores de clics, que puedes mover, agregar o quitar. Cada botón se arrastra por separado. Un servicio en primer plano deja una notificación persistente con la acción «Apagar». Al llegar a cero, el temporizador puede vibrar. Toda la configuración se guarda en DataStore, solo en el dispositivo. No lee la pantalla de otras apps ni captura toques fuera de sus controles.
- Menú de **comentarios y preguntas** en la barra superior: envía el mensaje desde la app a un formulario de Google Forms del desarrollador.
- Aviso de **actualización disponible en Google Play** con botón que abre la ficha de la app.
- **Modo evento:** con una temporada vigente, Inicio permite activarlo para filtrar criaturas, siembras, flores y recetas de la temporada, ver el panel de alarmas del evento (actividades de temporada, shows y alarmas personales) y cambiar el tema. Tiene cabeceras propias, también en versión oscura.
- **Alertas locales** de clima, actividades de temporada, shows y de siembra (estas últimas pueden desbloquearse con un vídeo). Los horarios, textos y avisos de las actividades y shows se actualizan desde el contenido publicado.
- Catálogos, clima, eventos, códigos e imágenes se cargan desde el manifiesto remoto publicado en `https://anibalortizdev.github.io/guia-heartopia-contenido/`. No se copiaron imágenes del juego; las ilustraciones son propias.
- Perfil, rutina, avisos, colección, comunidad y overlay se guardan solo en el dispositivo.

## Monetización

- **AdMob:** banner adaptativo, intersticiales ocasionales y vídeos recompensados (quitar anuncios +3 h acumulables hasta 12 h, desbloquear el calendario, alarmas de siembra o compartir en Comunidad). Antes de pedir anuncios se consulta UMP. Si rechazas o falla el formulario, no se piden anuncios. El overlay no muestra publicidad.

## Contenido remoto

El sitio `https://anibalortizdev.github.io/guia-heartopia-contenido/` se publica desde el repo `anibalortizdev/guia-heartopia-contenido`. La política de privacidad está en la raíz y los términos en `terminos.html`. Las fichas viven en `content/`. La descarga es anónima: no se envían el perfil ni la colección.

Política: https://anibalortizdev.github.io/guia-heartopia-contenido/  
Términos: https://anibalortizdev.github.io/guia-heartopia-contenido/terminos.html  
Copias de trabajo en este repo: `docs/politica-privacidad.html`, `docs/politica-privacidad.md` y `docs/terminos-uso.html`.

## Requisitos

- JDK 17 o superior (el proyecto compila con JDK 17; en local también puede usarse JDK 21). La CI usa JDK 17.
- Android SDK con plataforma **37** y Build-Tools **37.0.0**.
- `local.properties` con `sdk.dir`:

```bash
cp local.properties.example local.properties
# edita sdk.dir
```

`minSdk` 26, `targetSdk` 36, `compileSdk` 37. Android Gradle Plugin 9.5.1, Kotlin 2.3.21 y Gradle 9.6.

## Compilación y CI

No hace falta generar el APK ni el AAB en local para publicar: **GitHub Actions**, en cada push a `main` (workflow `.github/workflows/build.yml`), ejecuta `verifyReleaseManifest`, `lintDebug` y las pruebas unitarias, compila el **APK debug** y, si están configurados los secretos de firma, el **AAB firmado** de release. Los artefactos se suben a esa ejecución. En el repositorio no hay keystores, contraseñas ni IDs de AdMob de producción.

Comprobaciones locales que no necesitan secretos:

```bash
./gradlew :app:testDebugUnitTest --console=plain
./gradlew :app:lintDebug --console=plain
./gradlew :app:verifyReleaseManifest --console=plain
./gradlew :app:assembleDebug --console=plain
```

Hay alrededor de **200 pruebas unitarias** (`app/src/test`) y pruebas de UI en `app/src/androidTest` (necesitan dispositivo o emulador). El APK debug queda en `app/build/outputs/apk/debug/` (por ejemplo `Guia-Heartopia-2.0.5-debug.apk`).

`verifyReleaseManifest` genera el manifiesto de release en una tarea Gradle y comprueba que es XML válido, que declara `APPLICATION_ID` cuando los anuncios están activos y que elimina `MobileAdsInitProvider` cuando no los hay.

La prueba de UI de bienvenida:

```bash
./gradlew :app:connectedDebugAndroidTest --console=plain
```

La variante **debug** usa los IDs oficiales de prueba de Google. La variante **release** lee, si existen, `ADMOB_APP_ID`, `ADMOB_BANNER_AD_UNIT_ID`, `ADMOB_INTERSTITIAL_AD_UNIT_ID`, `ADMOB_REWARDED_CALENDAR_UNIT_ID`, `ADMOB_REWARDED_ADFREE_UNIT_ID` y `ADMOB_REWARDED_ALARM_UNIT_ID` de `local.properties` o del entorno. Si faltan o parecen marcadores, release cae a los IDs de prueba. El detalle del consentimiento UMP está en `docs/PUBLISHING-CHECKLIST.md` y `docs/monetizacion.md`.

Permisos declarados: `INTERNET`, `ACCESS_NETWORK_STATE`, `AD_ID`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `SCHEDULE_EXACT_ALARM`, `SYSTEM_ALERT_WINDOW`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` y `VIBRATE`. `USE_EXACT_ALARM` se elimina con `tools:node="remove"` y `MobileAdsInitProvider` queda desactivado para que el SDK no se inicialice solo.

## Copias de seguridad

`android:allowBackup="true"` está acotado por `app/src/main/res/xml/backup_rules.xml` (API < 31) y `app/src/main/res/xml/data_extraction_rules.xml` (API 31+). Se excluyen de la nube y de la transferencia de dispositivo los DataStore de recompensas y perfil (`ad_rewards`, `guia_heartopia`, `content_checks`) y las SharedPreferences `guia-anuncios-nav`, `guia-avisos` y `content-sync`. El DataStore del overlay (`guia_overlay`) no está en esa lista de exclusión.

## Firma de release

```bash
./gradlew :app:bundleRelease --console=plain
```

La firma no vive en el repositorio. Para el AAB de Play se usan `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` y `RELEASE_KEY_PASSWORD`; también existe la ruta `upload` con `upload.properties` en `~/.wikifan-heartopia/`. Para la distro se usan `DISTRO_STORE_PASSWORD`, `DISTRO_KEY_ALIAS` y `DISTRO_KEY_PASSWORD` con el keystore `~/.wikifan-heartopia/release.jks`. Todas se leen con `secret(...)` desde `local.properties` o el entorno.

Si no hay secretos de firma, `bundleRelease`/`assembleRelease` **fallan**; solo se permite firmar con el keystore de debug mediante `-PallowDebugSignedRelease=true`, y ese artefacto no es publicable.

`keystore.properties` y `CREDENCIALES-UPLOAD.txt` están ignorados por git. No subas keystores, contraseñas ni credenciales al repositorio.

## Estructura

```text
app/src/main/java/com/guiaheartopia/app
  MainActivity.kt          raíz Compose, navegación e inicio de anuncios
  ads/                     UMP, banners, intersticiales y recompensas
  data/                    DataStore, repositorio y descarga del manifiesto remoto
  domain/                  perfil, catálogos, clima, búsqueda y reglas de avisos
  overlay/                 panel, pestaña y botones flotantes
  reminders/               receptores de arranque/cambio de hora y alarmas
  service/                 FloatingOverlayService (FGS specialUse)
  ui/                      pantallas Compose (home, hobbies, codes, calendar,
                           community, settings, tutorial, welcome, …)
app/src/main/res/xml        reglas de copia de seguridad y FileProvider
docs/                       política, términos, ficha de Play y guías
.github/workflows/build.yml CI: tests, lint, APK debug y AAB firmado
```

La persistencia es DataStore Preferences (más algunas SharedPreferences). El contenido remoto se guarda en el almacenamiento interno de la app. La política y los términos se abren en la web, no van embebidos en el APK.
