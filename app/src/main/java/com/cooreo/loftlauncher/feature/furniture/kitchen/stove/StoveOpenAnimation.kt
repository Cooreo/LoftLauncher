package com.cooreo.loftlauncher.feature.furniture.kitchen.stove

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun StoveOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .075f*t, part = t.phase(.04f,.9f),
)
