package com.cooreo.loftlauncher.feature.furniture.tv

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun TvOpenAnimation(t: Float) = Pose(
    progress = t, camera = t.phase(0f,.74f), part = t.phase(.38f,1f),
)
