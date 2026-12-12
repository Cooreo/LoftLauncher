package com.cooreo.loftlauncher.feature.furniture.window

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun WindowOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .07f*t, part = t.phase(0f,.81f),
)
