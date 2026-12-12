package com.cooreo.loftlauncher.feature.furniture.gaming.gamingpc

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun GamingPcOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .12f*t, lift = .05f*t, part = t.phase(.15f,.96f),
)
