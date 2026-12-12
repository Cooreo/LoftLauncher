package com.cooreo.loftlauncher.feature.furniture.kitchen.kitchencounter

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun KitchenCounterOpenAnimation(t: Float) = Pose(
    progress = t, lift = .04f*t, scale = 1f + .045f*t, part = t.phase(.08f,.82f),
)
