package com.cooreo.loftlauncher.feature.furniture.stickynote

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun StickyNoteOpenAnimation(t: Float) = Pose(
    progress = t, lift = .15f*t, scale = 1f + .27f*t, tilt = -11f*pulse(t), part = t.phase(.22f,1f),
)
