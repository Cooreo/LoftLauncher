package com.cooreo.loftlauncher.feature.room

import com.cooreo.loftlauncher.core.model.*
import java.util.UUID
import kotlin.math.min

/** Pixel insets are outside the 412 × 600 interior; painting still extends to all four device edges. */
data class Geometry(val width: Float, val height: Float, val top: Float, val bottom: Float) {
    val sx = width.coerceAtLeast(1f) / Frame.WIDTH
    val sy = (height - top - bottom).coerceAtLeast(1f) / Frame.HEIGHT

    fun drag(frame: Frame, dx: Float, dy: Float, resize: Boolean): Frame {
        if (!resize) return frame.copy(x = frame.x + dx / sx, y = frame.y + dy / sy).bounded()
        return frame.copy(
            width = min(frame.width + dx / sx, Frame.WIDTH - frame.x),
            height = min(frame.height + dy / sy, Frame.HEIGHT - frame.y),
        ).bounded()
    }
}

private val defaultFrames by lazy { LoftConfig.initial().rooms.flatMap(Room::items).associate { it.kind to it.frame } }

fun FurnitureKind.create(): Furniture {
    val example = defaultFrames.getValue(this)
    return Furniture(UUID.randomUUID().toString(), this, example.copy(
        x = (Frame.WIDTH - example.width) / 2, y = (Frame.HEIGHT - example.height) / 2,
    ))
}
