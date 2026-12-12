package com.cooreo.loftlauncher.feature.furniture.gaming.arcadecabinet

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun ArcadeCabinetOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .1f*t, tilt = wave(t*2)*2f, part = t.phase(.07f,.88f),
)
