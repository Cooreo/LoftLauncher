package com.cooreo.loftlauncher.feature.furniture.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*

/** Pose values are in object space (lift is a fraction of height), except camera in [0,1]. */
data class Pose(
    val progress: Float = 0f,
    val scale: Float = 1f,
    val lift: Float = 0f,
    val tilt: Float = 0f,
    val camera: Float = 0f,
    val part: Float = progress,
)

fun Float.phase(start: Float, end: Float): Float {
    val t = ((this - start) / (end - start)).coerceIn(0f, 1f)
    return t * t * (3 - 2*t)
}

data class Artwork(val item: Furniture, val room: Room, val ink: Ink, val pose: Pose, val active: Boolean)

class FurnitureModule(
    val kind: FurnitureKind,
    val duration: Int,
    val renderer: @Composable (Artwork) -> Unit,
    val open: (Float) -> Pose,
    val panel: @Composable PanelScope.() -> Unit,
)

@Composable
fun Illustration(artwork: Artwork, draw: Art.() -> Unit) {
    Canvas(Modifier.fillMaxSize()) { art(artwork.ink, block = draw) }
}

private val modules = FurnitureKind.entries.associateWith { kind ->
    FurnitureModule(kind, 360, { state ->
        Illustration(state) {
            tile(4,8,92,84,p.wood,8); tile(9,12,82,71,p.fabric,6)
            move(0,-state.pose.progress*8) { tile(16,20,68,54,p.trim,4); dot(50,52,8,p.wood) }
        }
    }, { t -> Pose(t, scale = 1f + t*.1f, lift = t*.08f) }, { Apps() })
}

fun FurnitureKind.module(): FurnitureModule = modules.getValue(this)
