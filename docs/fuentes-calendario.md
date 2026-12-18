# Fuentes del calendario de Liuliu, fluorita y clima

Consulta del 7 de noviembre de 2026. No se inventan horas ni parcelas. Si una fuente no publica el día, el dato se marca como sin datos; no se trata como consenso.

## Qué se buscó

- Dónde aparecen Liuliu (roble que se mueve; en inglés, Roaming Oak) y la fluorita (en inglés, Flawless Fluorite) cada día de noviembre y diciembre de 2026.
- Si el clima hora a hora de esos meses está publicado en más de un sitio y coincide.
- Si hay un ciclo que varias fuentes confirmen y sirva para los días que faltan.

## Fuentes

1. Tidebell, roble y mina de fluorita: https://tidebell.com/oak-and-fluorite
   Publica el año 2026 entero y dice que ambos se mueven a las 6:00 y repiten un ciclo de 50 días. El roble puede estar en el bosque de pinos espirituales; la fluorita, en las ruinas. La fluorita no para en la casa 10.
2. Tidebell, clima: https://tidebell.com/calendar
   Describe un calendario fijo de 366 días, en cuatro tramos de seis horas (00–06, 06–12, 12–18, 18–24). El listado hora a hora de noviembre y diciembre no salió en la página leída: el mes se dibuja al elegir el día.
3. Heartopia en th.gl, pronóstico: https://heartopia.th.gl/forecast
   También habla de cuatro ventanas de seis horas y muestra enero de 2026 con iconos. Noviembre y diciembre no venían en esa vista. Una nota del 2 de octubre de 2026 dice que el ciclo de 50 días se comprobó con lo que la gente encontraba y que el calendario del sitio lo usa: https://www.th.gl/suggestions-issues/1552916064713576480
4. Heartopia Hub, avisos de jugadores: https://heartopia-hub.com/en/map/resources
   El 6 de noviembre de 2026 solo había un aviso de Asia (casa 8 y casa 8) con cero votos. No cubre el mes.
5. Cambio de clima del 24 de septiembre de 2026, Tidebell: https://tidebell.com/changelog/2026-09-24
   Cita tres retoques en noviembre (madrugada del 2, tarde del 4 y tarde del 9), sin el resto de las horas del mes.

## Consenso de parcelas

Noviembre de 2026 se toma del ciclo diario de Tidebell, con comprobaciones puntuales de avisos de jugadores. En la app queda como fuente única. El par es Liuliu y luego fluorita. El 6 de noviembre es parcela 8 y parcela 8.

Octubre de 2026, que no se muestra en el calendario de esta versión, coincide en los días comparados (el 1, bosque y parcela 4; el 23, parcela 5 y ruinas). Sirve para ver que el ciclo se sostiene.

## Patrón

Tidebell describe un ciclo de 50 días para el roble y la fluorita. No apareció un ciclo por día de la semana: el que se sostiene es el de 50 días.

La fuente publica el año 2026 completo y el ciclo de 50 días se repite, así que la app muestra Liuliu y fluorita también en diciembre de 2026 y en los meses siguientes. El 1 de enero de 2026 es el índice 0 del ciclo; noviembre y diciembre coincide con la tabla publicada.

## Clima de noviembre y diciembre de 2026

Lectura del 7 de noviembre de 2026, solo esos dos meses.

- Tidebell: https://tidebell.com/calendar — cuatro tramos por día (00–06, 06–12, 12–18, 18–24), hora de servidor.
- heartopia.th.gl: https://heartopia.th.gl/forecast — los mismos cuatro tramos.
- Parche más reciente que toca estos meses: https://tidebell.com/changelog/2026-09-24 . El 1 de noviembre sale del parche del 25 de agosto de 2026: https://tidebell.com/changelog/2026-08-25 .

Se compararon 61 días × 4 tramos = 244 tramos. Lluvia, chubasco y lluvia de luna cuentan como la misma familia. Coinciden **226 de 244, un 92,6 %**.

Los 18 que no coinciden son despejado o sol en Tidebell y nublado en th.gl. En el 1 de noviembre (los cuatro tramos) y en la madrugada del 2, el parche dice nublado: se usa ese valor y queda por confirmar. En los otros 14 el parche no nombra el tramo; se deja la lectura de th.gl, que ya incorporó ese parche, y también quedan por confirmar.

El arcoíris de luna, los meteoros con su lugar, la nieve y la luna carmesí se guardan cuando aparecen. La hora de servidor se trata como UTC, porque el reloj de Tidebell coincidía con UTC ese día, y la app la pasa a la zona del país.

## Qué queda sin datos

- Cualquier mes que no sea noviembre ni diciembre de 2026: sin datos de parcela.
- El clima de otros meses: sin datos. Noviembre y diciembre de 2026 sí tienen los cuatro tramos.
- El cierre de la noche de la adivinación sigue sin una sola fecha: hay quien cierra el 20 de noviembre y quien el 21. La ficha de la app deja el 21 y lo dice.

## Actualización del 18 de diciembre de 2026

- Clima: se aplicaron los cambios del parche del 5 de diciembre de 2026 (26 días) y del hotfix del 16 de diciembre de 2026 (7 días), leídos en https://tidebell.com/calendar . `calendar/clima.json` pasa a la versión de contenido 36.
- Liuliu y fluorita: el ciclo de 50 días ya no va incrustado en la app. Se publica en `calendar/liuliu-fluorita.json` del repositorio de contenido (versión 36) y la app lo lee de ahí, igual que el clima. Se corrigieron dos días (índices 1 y 2) contra https://tidebell.com/oak-and-fluorite : el 18 de diciembre de 2026 queda en parcela 3 (Liuliu) y parcela 1 (fluorita).
- Siguen pendientes las diferencias de criterio ya anotadas: Tidebell marca despejado donde la app conserva nublado (30 y 31 de octubre, 1 y 2 de noviembre, 11 de julio) y el 28 de noviembre la app mantiene lluvia en la madrugada.
