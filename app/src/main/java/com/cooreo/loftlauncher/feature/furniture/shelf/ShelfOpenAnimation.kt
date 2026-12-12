package com.cooreo.loftlauncher.feature.furniture.shelf

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun ShelfOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .11f*t, lift = .06f*t, part = t.phase(0f,.46f),
)
