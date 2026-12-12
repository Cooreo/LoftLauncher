package com.cooreo.loftlauncher.core.designsystem

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Pill(
    text: String, selected: Boolean = false, danger: Boolean = false,
    modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit,
) {
    val ink = when { !enabled -> Mist.copy(.5f); danger -> Coral; selected -> Color(0xff0b332f); else -> Color.White }
    Box(modifier.clip(CircleShape).background(if (selected) Ice else Color.White.copy(.11f))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 15.dp, vertical = 11.dp), contentAlignment = Alignment.Center) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun Headline(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier, color = Color.White, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = (-.5).sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = Mist, fontSize = 13.sp, lineHeight = 18.sp)
}

enum class Glyph { GEAR, EDIT, GRID, LIST, LEFT, RIGHT, PLUS, CLOSE, CHECK, RESIZE, SEARCH, UP, DOWN, SORT }

@Composable
fun Mark(glyph: Glyph, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier.size(22.dp)) {
        scale(size.width / 24, size.height / 24, Offset.Zero) {
            fun l(x: Int, y: Int, u: Int, v: Int) = drawLine(color, Offset(x.toFloat(), y.toFloat()), Offset(u.toFloat(), v.toFloat()), 2f, StrokeCap.Round)
            when (glyph) {
                Glyph.GEAR -> {
                    drawCircle(color, 7.6f, Offset(12f,12f), style = Stroke(2f))
                    drawCircle(color, 2.6f, Offset(12f,12f), style = Stroke(1.8f))
                    repeat(8) { rotate(45f * it, Offset(12f,12f)) { l(12, 2, 12, 4) } }
                }
                Glyph.EDIT -> { l(4,15,16,3); l(16,3,21,8); l(21,8,9,20); l(9,20,3,21); l(3,21,4,15); l(13,6,18,11) }
                Glyph.GRID -> repeat(9) { drawCircle(color, 1.9f, Offset(5f + it % 3 * 7, 5f + it / 3 * 7)) }
                Glyph.LIST -> repeat(3) { l(4,5+it*7,5,5+it*7); l(10,5+it*7,20,5+it*7) }
                Glyph.LEFT -> { l(15,6,9,12); l(9,12,15,18) }
                Glyph.RIGHT -> { l(9,6,15,12); l(15,12,9,18) }
                Glyph.UP -> { l(6,15,12,9); l(12,9,18,15) }
                Glyph.DOWN -> { l(6,9,12,15); l(12,15,18,9) }
                Glyph.PLUS -> { l(4,12,20,12); l(12,4,12,20) }
                Glyph.CLOSE -> { l(5,5,19,19); l(5,19,19,5) }
                Glyph.CHECK -> { l(4,12,10,18); l(10,18,20,6) }
                Glyph.RESIZE -> { l(5,19,19,5); l(10,5,19,5); l(19,5,19,14); l(5,10,5,19); l(5,19,14,19) }
                Glyph.SEARCH -> { drawCircle(color, 7f, Offset(10f,10f), style = Stroke(2f)); l(15,15,21,21) }
                Glyph.SORT -> { l(4,6,20,6); l(4,12,16,12); l(4,18,11,18) }
            }
        }
    }
}

@Composable
fun Tool(glyph: Glyph, title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(44.dp).clip(CircleShape).semantics { contentDescription = title }
        .clickable(role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) { Mark(glyph) }
}

@Composable
fun FloatingPanel(
    title: String, close: () -> Unit, modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = close)
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, GlassSpring) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .35f))
        .pointerInput(close) { detectTapGestures { close() } }
        .safeDrawingPadding().padding(14.dp), contentAlignment = Alignment.BottomCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 580.dp)) {
            Glass(modifier.fillMaxWidth().heightIn(max = maxHeight * .95f).graphicsLayer {
                translationY = (1f - reveal.value) * 190.dp.toPx()
                alpha = reveal.value.coerceIn(0f, 1f)
            }.clickable(remember { MutableInteractionSource() }, indication = null) {}, radius = 32.dp, opacity = .81f) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Headline(title, Modifier.weight(1f))
                        Tool(Glyph.CLOSE, "Close", onClick = close)
                    }
                    content()
                }
            }
        }
    }
}

@Composable
fun Confirm(title: String, subtitle: String, close: () -> Unit, confirm: () -> Unit) {
    FloatingPanel(title, close) {
        Caption(subtitle)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Pill("Cancel", onClick = close)
            Pill("Remove", danger = true, onClick = { confirm(); close() })
        }
    }
}
