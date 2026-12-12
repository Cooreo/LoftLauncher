package com.cooreo.loftlauncher.feature.furniture.kitchen.coffeemaker

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun CoffeeMakerOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .11f*t, tilt = wave(t*3)*1.7f, part = t.phase(.13f,.9f),
)
