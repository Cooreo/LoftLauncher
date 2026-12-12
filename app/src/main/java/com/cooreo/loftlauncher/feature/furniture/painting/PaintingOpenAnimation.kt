package com.cooreo.loftlauncher.feature.furniture.painting

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun PaintingOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .16f*t, lift = .07f*t, tilt = wave(t)*5f, part = t.phase(.12f,.94f),
)
