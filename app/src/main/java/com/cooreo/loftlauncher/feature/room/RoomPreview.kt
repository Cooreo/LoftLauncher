package com.cooreo.loftlauncher.feature.room

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.core.designsystem.ink
import com.cooreo.loftlauncher.core.model.Room
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlin.math.roundToInt

/** Settings and onboarding use the real renderers but do not attach gestures or run idle animations. */
@Composable
fun RoomPreview(room: Room, modifier: Modifier) {
    val ink = remember(room.palette) { room.palette.ink() }
    val density = LocalDensity.current
    BoxWithConstraints(modifier.clip(RoundedCornerShape(17.dp))) {
        val h = constraints.maxHeight.toFloat()
        val g = Geometry(constraints.maxWidth.toFloat(), h, .12f*h, .11f*h).withFrieze(room.style)
        RoomArt(room, ink, g)
        room.items.forEach { item -> key(item.id) {
            val f = item.frame
            Box(Modifier.absoluteOffset { IntOffset((f.x*g.sx).roundToInt(),(g.top+f.y*g.sy).roundToInt()) }
                .size(with(density) { (f.width*g.sx).toDp() },with(density) { (f.height*g.sy).toDp() })) {
                item.kind.module().renderer(Artwork(item, room, ink, Pose(), active = false))
            }
        } }
    }
}
