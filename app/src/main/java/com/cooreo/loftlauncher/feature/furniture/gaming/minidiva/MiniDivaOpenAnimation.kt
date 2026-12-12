package com.cooreo.loftlauncher.feature.furniture.gaming.minidiva

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun MiniDivaOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .38f*t, lift = .23f*t, tilt = wave(t)*12f, part = t.phase(.08f,.82f),
)
