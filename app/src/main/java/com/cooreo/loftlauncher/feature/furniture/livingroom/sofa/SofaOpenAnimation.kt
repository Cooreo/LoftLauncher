package com.cooreo.loftlauncher.feature.furniture.livingroom.sofa

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun SofaOpenAnimation(t: Float) = Pose(
    progress = t, scale = 1f + .06f*t, lift = .03f*pulse(t), part = t.phase(.2f,.98f),
)
