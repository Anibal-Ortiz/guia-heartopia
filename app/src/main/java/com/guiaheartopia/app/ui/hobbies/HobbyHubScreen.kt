package com.guiaheartopia.app.ui.hobbies

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.R
import com.guiaheartopia.app.data.AficionesCatalog
import com.guiaheartopia.app.data.CreatureCatalog
import com.guiaheartopia.app.domain.EventMode
import com.guiaheartopia.app.domain.EventSeason
import com.guiaheartopia.app.ui.GuideUi
import com.guiaheartopia.app.ui.components.EmptyStateCard
import com.guiaheartopia.app.ui.components.EventModeChip
import com.guiaheartopia.app.ui.components.PixelButton
import com.guiaheartopia.app.ui.components.PixelCard
import com.guiaheartopia.app.ui.components.SectionBanner
import com.guiaheartopia.app.ui.contentRevision
import com.guiaheartopia.app.ui.theme.Ink
import com.guiaheartopia.app.ui.theme.Muted

data class HobbyDoor(
    val route: String,
    val title: String,
    val subtitle: String,
)

/** Sumar una afición es agregar una puerta a esta lista. */
val HobbyDoors: List<HobbyDoor> = listOf(
    HobbyDoor("guide", "Naturaleza", "Peces, aves, insectos y fauna"),
    HobbyDoor("huerto", "Huerto", "Siembras y flores"),
    HobbyDoor("cocina", "Cocina", "Recetas"),
    HobbyDoor("hobbies", "Niveles", "Tus oficios y el nivel de cada uno"),
)

@Composable
fun HobbyHubScreen(
    onOpen: (String) -> Unit,
    ui: GuideUi = GuideUi(),
    eventMode: Boolean = false,
    eventSeason: EventSeason? = null,
    onToggleEventMode: () -> Unit = {},
) {
    val context = LocalContext.current
    val revision = contentRevision()
    val season = eventSeason?.takeIf { eventMode }
    val eventActive = season != null
    val visibleDoors = if (season != null) {
        val creatures = remember(revision, season) {
            EventMode.creatures(CreatureCatalog.load(context), season)
        }
        val bundle = remember(revision) { AficionesCatalog.load(context) }
        val siembras = remember(bundle, season) { EventMode.siembras(bundle.siembras, season) }
        val flores = remember(bundle, season) { EventMode.flores(bundle.flores, season) }
        val recetas = remember(bundle, season) { EventMode.recetas(bundle.recetas, season) }
        HobbyDoors.mapNotNull { door ->
            when (door.route) {
                "guide" -> if (creatures.isNotEmpty()) {
                    door.copy(
                        subtitle = countLabel(creatures.size, "criatura del evento", "criaturas del evento"),
                    )
                } else {
                    null
                }
                "huerto" -> if (siembras.isNotEmpty() || flores.isNotEmpty()) {
                    door.copy(
                        subtitle = "${countLabel(siembras.size, "siembra", "siembras")} · " +
                            countLabel(flores.size, "flor", "flores"),
                    )
                } else {
                    null
                }
                "cocina" -> if (recetas.isNotEmpty()) {
                    door.copy(subtitle = countLabel(recetas.size, "receta del evento", "recetas del evento"))
                } else {
                    null
                }
                else -> null
            }
        }
    } else {
        HobbyDoors
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (season != null) {
            SectionBanner(
                image = R.drawable.header_aficiones,
                title = "Aficiones",
                subtitle = "Solo aficiones con contenido de ${season.name}.",
                compact = true,
                imageOffsetY = 96.dp,
            )
        } else {
            Text(
                "Aficiones",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = Ink,
            )
            Text(
                "Elige una afición. Cada tarjeta abre su propia pantalla.",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
        }
        EventModeChip(
            season = eventSeason,
            active = eventActive,
            onToggle = onToggleEventMode,
        )
        if (eventActive) {
            PixelButton(
                text = "← Volver al modo normal",
                onClick = onToggleEventMode,
                outlined = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (visibleDoors.isEmpty()) {
            EmptyStateCard(
                title = "Sin aficiones del evento",
                message = "Todavía no hay contenido de la temporada vigente en las aficiones.",
                icon = "🎉",
            )
        }
        visibleDoors.forEach { door ->
            PixelCard(
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = door.title }
                    .clickable { onOpen(door.route) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HobbyDoorIcon(door.route, Modifier.size(56.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            door.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Ink,
                        )
                        Text(door.subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
                    }
                }
            }
        }
    }
}

private fun countLabel(count: Int, singular: String, plural: String): String =
    if (count == 1) "1 $singular" else "$count $plural"

@Composable
private fun HobbyDoorIcon(route: String, modifier: Modifier = Modifier) {
    val res = when (route) {
        "guide" -> R.drawable.ic_aficion_naturaleza
        "huerto" -> R.drawable.ic_aficion_huerto
        "cocina" -> R.drawable.ic_aficion_cocina
        else -> R.drawable.ic_aficion_niveles
    }
    // Sin filtro de oscurecido: son los iconos de la pantalla de aficiones y
    // deben mantener su brillo original para destacar sobre las tarjetas dark.
    Image(
        painter = painterResource(res),
        contentDescription = null,
        modifier = modifier,
    )
}
