# Tutorial rápido animado — Guía Heartopia

Corto, sencillo, intuitivo. Opcional. **Saltar** siempre. **Repetir**. Repetir en **Ajustes**. Sin anuncios dentro. Sin permisos nuevos. No bloquea el uso. Respeta movimiento reducido.

## Paso 1 · Sin ads y Premium (al principio)

**Dos botones diferentes; no son lo mismo.**

### Sin ads

- **Sin ads · 3h** / restante.
- Vídeo recompensado → **+3 h sin anuncios**.
- Sin banner ni avisos entre pantallas.
- **+3h** si quedan **≤9 h**; **tope 12 h**.
- No es suscripción permanente.

### Premium

- **Premium · 3h** / restante.
- Vídeo recompensado → **+3 h de alarmas**.
- **+3h** si quedan **≤9 h**; **tope 12 h**.
- `Premium` alarma siembra/cultivo; `Premium` comunidad si está disponible.
- No es lo mismo que **Sin ads**.

Animación: chip `Sin ads`, chip `Premium`, `+3h`, contador, `AnimatedVisibility`, duración 0 si movimiento reducido, sin mostrar anuncio.

## Paso 2 · Inicio

`home`. Saludo, fecha, avatar, clima, `GameTimeCard`, cápsulas, recursos, cultivos, colección. `SIN DATOS`.

## Paso 3 · Guía

`guide`. Peces/Aves/Insectos/Fauna. Buscar. Filtros. Disponible ahora. `Conseguido`. `Certificado`. `No certificable`. Próxima franja. No inventar.

## Paso 4 · Aficiones + Calendario

`aficiones`. Huerto, cocina, oficios, cultivos, siembra, `Premium` alarma. `calendar`. Clima, `UTC−5`, DST, `Noche/Amanecer/Día/Atardecer`, eventos, `Fluorita`, `Liuliu`, `ciclo 50`, `SIN DATOS`.

## Paso 5 · Comunidad + Ajustes

`comunidad`. PNG propio no oficial. `Premium`. `settings`. `settings/recordatorios`. Tema. `Sin ads`. `Premium`. Avisos. Contenido. Respaldo. Privacidad. **Repetir tutorial**.

## Reglas de la versión animada

- `TutorialScreen`.
- `Saltar`, `Repetir`, `Anterior`, `Siguiente`, `Empezar`.
- `AnimatedVisibility`, `tween`, `LinearProgressIndicator`.
- `safeDrawingPadding`, `verticalScroll`.
- `Settings.ANIMATOR_DURATION_SCALE`.
- `testTag("tutorial_skip")`, `testTag("tutorial_repeat")`.
- `TutorialStore`.
- `onFinish`, `onSkip`, `onRepeat`.
- No anuncios dentro; no `contentPadding` inferior extra; no permisos; no dependencias; no tocar archivos protegidos.
