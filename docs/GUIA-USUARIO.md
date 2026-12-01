# Guía de usuario — Guía Heartopia

App Android **no oficial** para consultar rápido información de **Heartopia**. No pide ubicación, no controla la partida y **no inventa datos**: si falta información, dice que no hay datos.

## Tutorial rápido

Al terminar la bienvenida aparece **Tutorial rápido**. Es **opcional**:

- **Saltar**.
- **Anterior** / **Siguiente**.
- **Repetir**.
- **Empezar**.
- Repetir luego en **Ajustes → Repetir tutorial**.
- No bloquea el uso. No muestra anuncios dentro. Respeta movimiento reducido.

**El primer paso explica `Sin ads` y `Premium`.** Ver `docs/TUTORIAL-RAPIDO.md`.

## Sin ads

- Chip **Sin ads · 3h** / **Sin ads · restante**.
- Ver un **vídeo recompensado** da **3 horas sin anuncios**.
- No aparecen **banner** ni **avisos entre pantallas**.
- **+3h** si quedan **9 horas o menos**.
- **Tope 12 horas**.
- No es `Premium`.

## Premium

- Chip **Premium · 3h** / **Premium · restante**.
- Ver un **vídeo recompensado** da **3 horas de alarmas**.
- **+3h** si quedan **9 horas o menos**; **tope 12 horas**.
- **Alarmas de siembra/cultivo**.
- **Comunidad** cuando está disponible.
- No es lo mismo que **Sin ads**.

## Pestañas

### Inicio

Saludo, fecha, avatar, clima de hoy, hora del juego, cápsulas de temporada, recursos del día, cultivos en curso, colección, `Fluorita`, `Liuliu`, **+3h sin anuncios**, avisos.

### Aficiones

- **Huerto**: siembras, flores, cultivos, precios, eventos, recetas; `conseguido`/`certificado`; `plantar`, `cancelar`, `listo`; `Premium` alarma siembra/cultivo.
- **Cocina**: recetas, ingredientes, `elegir N`, `×N`, conseguido/certificado.
- **Oficios**: `Cocina`, `Siembra`, `Pesca`, `Aves`, `Insectos`; `nivel`, `nota`, `máximo`; nivel personal, no oficial.

### Calendario

Mes/año, país/zona, clima, eventos, `Fluorita`, `Liuliu`, `GameTimeCard`.

Servidor **UTC−5**; tu zona con DST.

Tramos: `Noche`, `Amanecer`, `Día`, `Atardecer`.

`Fluorita`/`Liuliu`: **ciclo 50 días**. `SIN DATOS` si no hay contenido.

Calendario puede requerir vídeo si la app lo pide; no es lo mismo que `Premium`.

### Comunidad

Crea **imágenes propias PNG no oficiales**: calendario diario/mensual. Nombre, arrastrar, fuentes, outline, sombra, compartir. `Premium` puede ser necesario. No logos ni assets del juego. No anuncios dentro.

## Guía

- Busca `Peces`, `Aves`, `Insectos`, `Fauna`.
- Filtra por disponible ahora, horario, clima, lugar, nivel, evento, pasadas, conseguido/certificado.
- `Conseguido` y `Certificado` son separados. Quitar conseguido quita certificado. Certificar añade conseguido.
- `No certificable`.
- Aviso de próxima franja si se puede calcular.
- `CreatureCopy` no rellena; `SIN DATOS`; no inventa.
- `nameEn` solo sirve para buscar.

## Ajustes

- **Repetir tutorial**.
- País/zona; sin GPS.
- Tema sistema/claro/oscuro.
- Anuncios; privacidad; reintentar; `Sin ads`; `Premium`.
- `POST_NOTIFICATIONS`; alarmas puntuales; `SCHEDULE_EXACT_ALARM`; sin `USE_EXACT_ALARM`.
- **Avisos**: clima `weatherEnabled`/`weatherMinutes`, **30 min antes**; eventos; `eventsMinutes`; `pesca`, `aves`, `insectos`; `avisoMinAntes`; `temporada` empieza + **24 h antes de fin**; cultivos; próxima franja; `routineEnabled=false`.
- Contenido: estado actualización; `contentVersion`; `publishedOn`; reintento; `UNCHANGED`; `SIN DATOS`.
- Respaldo manual: exportar/importar; no restaura contenido remoto; confirmar reemplazar progreso.
- Privacidad y términos web.
- No oficial.

## Datos y privacidad

- Los datos principales quedan **en el dispositivo**.
- No pide ubicación, cámara, micrófono, contactos ni acceso total a archivos. Avatar vía picker del sistema.
- No hay login propio, nube propia ni telemetría propia.
- Red: contenido público verificado; anuncios; verificación de anuncios; actualización `Google Play`; `FeedbackMenu` opcional. No se envían datos de perfil.
- No se rellenan datos ausentes. `SIN DATOS`.
- No se incluyen credenciales.

## FAQ

**¿Sin ads = `Premium`?** No. `Sin ads` quita anuncios unas horas; `Premium` desbloquea funciones/alarmas unas horas.

**¿No aparece un aviso?** Revisa permisos, hora, zona, `SCHEDULE_EXACT_ALARM`, `POST_NOTIFICATIONS`, `Premium`, datos `SIN DATOS`, contenido actualizado.

**¿Por qué `SIN DATOS`?** No hay información publicada verificable; no se inventa.

**¿Puedo cerrar el tutorial?** Sí, `Saltar`. Repetir en Ajustes.

**¿Es app oficial?** No. Es no oficial, fan, sin afiliación.
