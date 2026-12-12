package com.cooreo.loftlauncher.feature.furniture.bed

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun BedOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .045f*t, lift = .03f*pulse(t), part = t.phase(.12f,.95f),
)
