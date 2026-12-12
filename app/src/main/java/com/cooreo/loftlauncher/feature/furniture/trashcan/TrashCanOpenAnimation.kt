package com.cooreo.loftlauncher.feature.furniture.trashcan

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun TrashCanOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .12f*t, lift = .045f*t, tilt = -3f*pulse(t), part = t.phase(.11f,.84f),
)
