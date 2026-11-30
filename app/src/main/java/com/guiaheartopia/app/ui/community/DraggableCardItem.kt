package com.guiaheartopia.app.ui.community

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.guiaheartopia.app.data.CardOffset
import com.guiaheartopia.app.data.CommunityLayoutStore

/**
 * Elemento de una tarjeta de comunidad que el usuario puede arrastrar a cualquier
 * sitio. El desplazamiento se guarda en Dp (relativo a la posición original), así
 * funciona igual dentro de un Box o de una Column y se recuerda entre sesiones.
 */
@Composable
fun DraggableCardItem(
    key: String,
    initial: DpOffset = DpOffset.Zero,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var offset by remember(key) {
        mutableStateOf(
            CommunityLayoutStore.load(context, key)?.let {
                DpOffset(it.x.dp, it.y.dp)
            } ?: initial,
        )
    }
    Box(
        modifier = modifier
            .offset(x = offset.x, y = offset.y)
            .pointerInput(key) {
                detectDragGestures(
                    onDragEnd = {
                        CommunityLayoutStore.save(context, key, CardOffset(offset.x.value, offset.y.value))
                    },
                ) { change, drag ->
                    change.consume()
                    offset = DpOffset(
                        x = offset.x + with(density) { drag.x.toDp() },
                        y = offset.y + with(density) { drag.y.toDp() },
                    )
                }
            },
    ) { content() }
}