package com.cooreo.loftlauncher.feature.drawer

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.AppEntry
import kotlin.math.*

@Composable
internal fun AlphabetRail(apps: List<AppEntry>, state: LazyGridState) {
    val targets = remember(apps) { letterTargets(apps) }
    val haptics = LocalHapticFeedback.current
    val first by remember(apps, state) { derivedStateOf { apps.getOrNull(state.firstVisibleItemIndex)?.let { initial(it.label) } } }
    var touch by remember { mutableIntStateOf(-1) }
    BoxWithConstraints(Modifier.width(31.dp).fillMaxHeight().pointerInput(targets) {
        awaitEachGesture {
            val down = awaitFirstDown()
            fun seek(y: Float) {
                val index = (y * LETTERS.length / size.height.coerceAtLeast(1)).toInt().coerceIn(LETTERS.indices)
                if (touch == index) return
                touch = index
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                state.requestScrollToItem(targets[index])
            }
            try {
                down.consume()
                seek(down.position.y)
                do {
                    val next = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    next.consume()
                    seek(next.position.y)
                } while (next.pressed)
            } finally { touch = -1 }
        }
    }) {
        val slot = maxHeight / LETTERS.length.toFloat()
        val textSize = with(LocalDensity.current) { minOf(slot * .8f, 12.dp).toSp() }
        LETTERS.forEachIndexed { i, letter ->
            val lift by animateFloatAsState(if (touch < 0) 0f else (1 - abs(i-touch) / 3.6f).coerceAtLeast(0f), GlassSpring, label = "Wave")
            Box(Modifier.offset(y = slot * i).fillMaxWidth().height(slot), contentAlignment = Alignment.Center) {
                Text(letter.toString(), fontSize = textSize, lineHeight = textSize, maxLines = 1,
                    fontWeight = FontWeight.Bold, color = if (i == touch || (touch < 0 && first == letter)) Ice else Color.White.a(.85f),
                    modifier = Modifier.graphicsLayer {
                        translationX = -26.dp.toPx() * lift
                        scaleX = 1f + lift * 1.14f; scaleY = scaleX
                        translationY = (i-touch).coerceIn(-1,1) * lift * 8.dp.toPx()
                    })
            }
        }
    }
}
