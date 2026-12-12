package com.cooreo.loftlauncher.feature.furniture.gaming.trophyshelf

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun TrophyShelfOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .13f*t, lift = .05f*t, part = t.phase(0f,.86f),
)
