package com.cooreo.loftlauncher.feature.furniture.clock

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun ClockOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .15f*pulse(t), tilt = wave(t*2)*9f, part = t.phase(.1f,.7f),
)
