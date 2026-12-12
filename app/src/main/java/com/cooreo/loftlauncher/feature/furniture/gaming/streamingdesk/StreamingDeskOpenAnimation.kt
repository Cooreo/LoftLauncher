package com.cooreo.loftlauncher.feature.furniture.gaming.streamingdesk

import com.cooreo.loftlauncher.feature.furniture.common.*

internal fun StreamingDeskOpenAnimation(t: Float) = Pose(
    progress = t, camera = .36f*t.phase(0f,.77f), part = t.phase(.15f,.88f),
)
