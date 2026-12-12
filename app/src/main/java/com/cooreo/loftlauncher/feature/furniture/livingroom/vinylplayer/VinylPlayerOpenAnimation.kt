package com.cooreo.loftlauncher.feature.furniture.livingroom.vinylplayer

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun VinylPlayerOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .13f*t, lift = .05f*t, part = t.phase(.08f,.65f),
)
