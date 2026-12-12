package com.cooreo.loftlauncher.feature.furniture.livingroom.coffeetable

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun CoffeeTableOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .07f*t, lift = .08f*t, part = t.phase(.1f,.83f),
)
