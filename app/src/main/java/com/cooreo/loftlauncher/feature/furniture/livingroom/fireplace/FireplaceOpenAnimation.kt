package com.cooreo.loftlauncher.feature.furniture.livingroom.fireplace

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun FireplaceOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .09f*t, part = t.phase(0f,.85f),
)
