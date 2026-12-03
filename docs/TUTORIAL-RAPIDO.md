# Tutorial interactivo de Inryukan — Guía Heartopia

Capa a pantalla completa **sobre la app real**. No sustituye la interfaz: la oscurece un 45 %, deja un **hueco luminoso y pulsable** en el botón que se explica y coloca a **Inryukan** pegado a ese botón para que lo señale, con la burbuja de chat justo a su lado. **Saltar** siempre. **Repetir** en Ajustes. Sin anuncios reales dentro. Sin librerías nuevas ni permisos nuevos.

## Paso a paso

| # | Pantalla | Foco | Pose de Inryukan | Qué cuenta |
|---|---|---|---|---|
| 1 | Inicio | Ninguno (centrado) | Saluda | Se presenta como guía de WikiFan. |
| 2 | Inicio | Botón de tema | Apunta | Claro, oscuro o sistema; se puede tocar. |
| 3 | Inicio | Chip `Sin ads · 3h` | Libro + lupa | Vídeo → 3 h sin banner ni anuncios entre pantallas; tope 12 h. |
| 4 | Inicio | Chip `Premium · 3h` | Sorpresa | Vídeo → 3 h de alarmas y Comunidad; **no** quita anuncios. |
| 5 | Inicio | Pestaña Aficiones | Asoma y señala abajo | Inicio, Aficiones, Códigos, Calendario y Comunidad; Naturaleza, Huerto, Cocina y Niveles dentro de Aficiones. |
| 6 | Naturaleza | Pestañas Peces/Pájaros/Insectos/Fauna | Explica | Bichos, peces, pájaros y fauna comparten ficha; Huerto y Cocina funcionan igual. |
| 7 | Naturaleza | Buscador «Buscar por nombre...» | Apunta | Escribe el nombre (p. ej. «mariposa») y la lista se filtra al instante; «Filtros» afina por clima, lugar o nivel. |
| 8 | Huerto | Campana de alarma del primer cultivo | Apunta | Programa un aviso para la recogida; requiere el chip Premium · 3h (vídeo recompensado). |
| 9 | Códigos | Primer cupón dorado | Apunta | Código, recompensa y fecha; botón de copiar y check de canjeado. |
| 10 | Comunidad | Selector Diario/Calendario/Códigos | Explica | Plantilla, nombre de comunidad y personalización del título. |
| 11 | Comunidad | Botón `Compartir imagen en comunidad` | Apunta | Genera un PNG listo para WhatsApp o redes; requiere el chip Premium (vídeo recompensado). La pantalla se desplaza sola hasta el botón. |
| 12 | Inicio | Engranaje Ajustes | Pulgar arriba | País/zona, tema, avisos, respaldo, privacidad y repetir tutorial. |
| 13 | Inicio | Ninguno (centrado) | Celebra | Cierre; recuerda Ajustes → Repetir tutorial. |

Los pasos 3 y 4 se omiten si esos chips no están visibles (por ejemplo, si las recompensas aún no se han cargado). Si un catálogo aún no tiene datos (Huerto o Códigos vacíos), el paso se muestra centrado y sin hueco.

## Comportamiento

- **Fondo al 45 %** con hueco redondeado y borde pulsante; el hueco no tiene capa que consuma toques, así que el botón real funciona.
- **Cuatro bloqueadores transparentes** rodean el hueco: el resto de la pantalla no responde. En los pasos de demostración (alarma y compartir) un quinto bloqueador cubre el hueco para no disparar la acción real.
- **Tocable + Siguiente**: se puede probar el botón resaltado o avanzar desde la burbuja.
- **Navegación guiada**: el tutorial abre Naturaleza (pestaña Insectos), Huerto, Códigos y Comunidad; al terminar o saltar vuelve a Inicio y deja la pila limpia.
- **Saltar** en todos los pasos menos en el último; **atrás** retrocede un paso y, en el primero, salta.
- En los pasos de anuncios, tocar el chip muestra un aviso en lugar de lanzar el vídeo: el tutorial no enseña anuncios reales.
- El **banner AdMob se oculta** mientras el tutorial está activo; también se saltan los intersticiales de navegación y los recompensados.
- La fila de chips se fuerza visible durante el tutorial aunque el usuario haya bajado en la pantalla.
- Si se repite desde Ajustes, vuelve a **Inicio** antes de empezar para explicar la app desde el principio.
- Inryukan se pega al elemento resaltado: **debajo y señalando hacia arriba** si hay más espacio abajo, **encima y señalando hacia abajo** si el foco está cerca del borde inferior. La burbuja viaja con él, debajo o encima según el mismo criterio.
- **Animación en cada salto**: Inryukan entra desde abajo con un salto y un ligero zoom, la burbuja da un rebote y salen chispas del hueco. Después queda un balanceo suave.
- Respeta **movimiento reducido** (`Settings.ANIMATOR_DURATION_SCALE = 0`): sin pulso, saltos, rebotes, chispas ni fundidos.
- **Todos lo ven una vez**: `TutorialStore.CURRENT_VERSION = 2`. Quien vio el tutorial anterior lo recibe de nuevo; después queda guardado.

## Implementación

- `app/src/main/java/com/guiaheartopia/app/ui/tutorial/TutorialOverlay.kt`
  - `TutorialAnchor`: tema, chips, pestañas, engranaje, pestañas de Naturaleza, campana del Huerto, cupón de Códigos, plantillas y botón de compartir de Comunidad.
  - `TutorialRegistry` + `LocalTutorialRegistry`: posiciones en coordenadas de raíz y ancla solicitada por el paso actual.
  - `Modifier.tutorialTarget(anchor)`: registra el elemento real.
  - `TutorialOverlay`: scrim con hueco, bloqueadores, poses, burbuja, navegación por paso, saltos, chispas y `BackHandler`.
- `MainActivity.kt`: renderiza siempre `AppScaffold` y superpone el overlay si `!tutorialSeen`; `tutorialActive` oculta banner, bloquea anuncios y fuerza los chips. El overlay navega con `popUpTo(Inicio)` para no apilar pantallas y vuelve a Inicio al terminar o saltar.
- `PixelWidgets.kt`: `PixelNavBar` acepta `onItemBounds` para registrar Aficiones y Comunidad.
- `GuideScreens.kt`, `HuertoScreens.kt`, `CodesScreen.kt`, `CommunityScreen.kt`: registran sus anclas; Huerto desplaza la lista hasta la campana y Comunidad hasta el botón de compartir.
- `TutorialStore.kt`: versión interna del tutorial.
- `SettingsScreen.kt`: **Ajustes → Tutorial de Inryukan → Repetir tutorial** (`testTag("tutorial_repeat")`).
- Poses en `app/src/main/res/drawable-nodpi/`: `inryukan_saluda`, `inryukan_apunta`, `inryukan_explica`, `inryukan_ok`, `inryukan_asoma`, `inryukan_sorpresa`, `inryukan_celebra`.

## Reglas

- `testTag("tutorial_overlay")`, `testTag("tutorial_next")`, `testTag("tutorial_skip")`, `testTag("tutorial_repeat")`.
- No anuncios reales dentro; el banner se restaura al terminar o saltar.
- No `contentPadding` inferior extra; no permisos; no dependencias; no tocar IDs de AdMob ni archivos protegidos.
