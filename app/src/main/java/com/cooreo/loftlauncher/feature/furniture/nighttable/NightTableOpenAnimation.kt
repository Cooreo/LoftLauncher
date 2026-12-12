package com.cooreo.loftlauncher.feature.furniture.nighttable

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun NightTableOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .09f*t, lift = .05f*t, tilt = wave(t*2)*3f, part = t.phase(.08f,.74f),
)
