package com.cooreo.loftlauncher.feature.furniture.stickynote

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun StickyNoteRenderer(state: Artwork) = Illustration(state) {
    rotateAt(7f,50,10) {
        grad(11,13,82,86,p.shade.a(.3f),p.shade.a(.08f),2)
        grad(8,9,84,84,rgb(0xffdf79),rgb(0xffefac),1)
        rect(8,9,84,14,p.wood.a(.11f))
        val curl = (19+23*state.pose.part).toInt()
        poly(p.wood.a(.44f),92,93-curl,92,93,92-curl,93)
        poly(rgb(0xfff6be),92-curl,93-curl,92,93-curl,92-curl,93)
        rect(27,2,44,14,p.trim.a(.75f),1)
        for (i in 0..2) line(20,35+i*12,73-6*i,34+i*12,p.shade.a(.58f),3f)
        heart(26,76,rgb(0xd35459))
        if (state.item.url.isNotEmpty()) { line(53,75,76,52,p.fabric,3f); line(62,52,76,52,p.fabric,3f); line(76,52,76,67,p.fabric,3f) }
    }
}
