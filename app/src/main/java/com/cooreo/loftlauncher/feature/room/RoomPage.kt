package com.cooreo.loftlauncher.feature.room

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.zIndex
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlin.math.roundToInt

@Composable
fun RoomPage(
    room: Room, active: Boolean, editing: Boolean, selected: String?, opening: Furniture?,
    progress: () -> Float, select: (String?) -> Unit, commit: (String, Frame) -> Unit,
    enterEdit: (String?) -> Unit, open: (Furniture) -> Unit,
) {
    val ink = remember(room.palette) { room.palette.ink() }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val top = (insets.getTop(density) + with(density) { 76.dp.toPx() }).coerceAtMost(height * .3f)
        val bottom = (insets.getBottom(density) + with(density) { 86.dp.toPx() }).coerceAtMost(height * .3f)
        val geometry = Geometry(width, height, top, bottom).withFrieze(room.style)
        Box(Modifier.fillMaxSize().graphicsLayer {
            if (opening != null) {
                val f = opening.frame
                val camera = opening.kind.module().open(progress()).camera
                val x = (f.x + f.width / 2) * geometry.sx
                val y = top + (f.y + f.height / 2) * geometry.sy
                transformOrigin = TransformOrigin(x / width, y / height)
                scaleX = 1 + camera * (width / (f.width * geometry.sx) - 1).coerceIn(0f, 3f)
                scaleY = scaleX
                translationX = (width / 2 - x) * camera
                translationY = (height / 2 - y) * camera
            }
        }) {
            RoomArt(room, ink, geometry)
            val backgroundEdit by rememberUpdatedState(enterEdit)
            val deselect by rememberUpdatedState(select)
            Box(Modifier.fillMaxSize().pointerInput(editing) {
                detectTapGestures(onLongPress = { backgroundEdit(null) }, onTap = { if (editing) deselect(null) })
            })
            if (editing) Canvas(Modifier.fillMaxSize()) {
                for (x in 8..408 step 20) for (y in 0..600 step 20) {
                    drawCircle(Color.White.a(.6f), 2f, Offset(x * geometry.sx, top + y * geometry.sy))
                }
            }
            for (item in room.items) key(item.id) {
                RoomObject(item, room, ink, geometry, active, editing, item.id == selected,
                    item.id == opening?.id, progress, { enterEdit(item.id) }, { select(item.id) },
                    { commit(item.id, it) }, { open(item) })
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RoomObject(
    item: Furniture, room: Room, ink: Ink, g: Geometry, active: Boolean, editing: Boolean,
    selected: Boolean, opening: Boolean, progress: () -> Float, enterEdit: () -> Unit,
    select: () -> Unit, commit: (Frame) -> Unit, open: () -> Unit,
) {
    val module = item.kind.module()
    val density = LocalDensity.current
    var frame by remember(item.frame, editing) { mutableStateOf(item.frame) }
    val latestCommit by rememberUpdatedState(commit)
    val latestSelect by rememberUpdatedState(select)
    val haptics = LocalHapticFeedback.current
    val pose = if (opening) module.open(progress()) else Pose()
    fun Modifier.drag(resize: Boolean) = pointerInput(g, item.id, item.frame, editing) {
        detectDragGestures(
            onDragStart = { latestSelect() }, onDragCancel = { frame = item.frame },
            onDragEnd = { latestCommit(frame) },
        ) { change, delta ->
            change.consume()
            frame = g.drag(frame, delta.x, delta.y, resize)
        }
    }
    val bounds = Modifier.absoluteOffset {
        IntOffset((frame.x*g.sx).roundToInt(), (g.top+frame.y*g.sy).roundToInt())
    }.size(with(density) { (frame.width*g.sx).toDp() }, with(density) { (frame.height*g.sy).toDp() })
    val input = if (editing) Modifier.drag(false).clickable(onClick = select) else Modifier.combinedClickable(
        role = Role.Button, onClick = open, onLongClickLabel = "Rearrange furniture",
        onLongClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); enterEdit() },
    )
    Box(bounds.zIndex(if (opening || selected) 2f else 0f).graphicsLayer {
        scaleX = pose.scale; scaleY = pose.scale; rotationZ = pose.tilt; translationY = -pose.lift * size.height
    }.semantics { contentDescription = item.kind.title }.then(input)) {
        module.renderer(Artwork(item, room, ink, pose, active))
        if (editing) Box(Modifier.matchParentSize().border(if (selected) 2.dp else 1.dp,
            if (selected) Ice else Color.White.a(.6f), RoundedCornerShape(9.dp)))
        if (selected && editing) Box(Modifier.align(Alignment.BottomEnd).size(32.dp).background(Ice, CircleShape)
            .semantics { contentDescription = "Drag to resize" }.drag(true), contentAlignment = Alignment.Center) {
            Mark(Glyph.RESIZE, color = Color.Black)
        }
    }
}
