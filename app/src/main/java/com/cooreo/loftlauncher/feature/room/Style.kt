package com.cooreo.loftlauncher.feature.room

import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*

fun Schedule.paletteAt(hour: Int, manual: Palette): Palette = when {
    !enabled -> manual
    hour in 6..14 -> morning
    hour in 15..20 -> afternoon
    else -> night
}

fun Room.atHour(schedule: Schedule, hour: Int) = copy(palette = schedule.paletteAt(hour, palette))

/** Reserve a gallery frieze above the editable interior, not on top of a window or app target. */
fun Geometry.withFrieze(style: Architecture): Geometry {
    val band = when (style) {
        Architecture.TEEN -> 110f
        Architecture.KIDS -> 76f
        Architecture.GIRLY, Architecture.GEOMETRY -> 43f
        Architecture.VOXEL -> 24f
        else -> 0f
    }
    return copy(top = top + band * (height - top - bottom).coerceAtLeast(0f) / (Frame.HEIGHT + band))
}

data class Neon(val key: androidx.compose.ui.graphics.Color, val fill: androidx.compose.ui.graphics.Color)
fun NeonTheme.colors() = when (this) {
    NeonTheme.SONIC -> Neon(rgb(0x3dc9ff), rgb(0x4550ff))
    NeonTheme.ASTRAL -> Neon(rgb(0xffc164), rgb(0xbc61ff))
    NeonTheme.CORRIDOR -> Neon(rgb(0xff405d), rgb(0x961d62))
}
