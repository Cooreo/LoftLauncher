package com.cooreo.loftlauncher.feature.furniture.kitchen.fridge

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun FridgeOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .04f*t, part = t.phase(0f,.94f),
)
