package com.cooreo.loftlauncher.feature.furniture.console

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun ConsoleOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .1f*t, lift = .14f*t, part = t.phase(.14f,.82f),
)
