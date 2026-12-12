package com.cooreo.loftlauncher.feature.furniture.kitchen.kitchencounter

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun KitchenCounterRenderer(state: Artwork) = Illustration(state) {
    val t = state.pose.part
    rect(4,75,92,22,p.wood.dark(.48f)); tile(2,7,96,84,p.fabric,2)
    tile(0,2,100,8,p.trim,2)
    for (i in listOf(6,51)) {
        tile(i,34,43,52,p.fabric.light(.11f),2)
        outline(i+5,39,33,42,p.shade.a(.26f),2,1.4f)
        outline(i+6,40,33,42,p.trim.a(.39f),2,1.1f)
    }
    knob(43,41,2.4f); knob(57,41,2.4f)
    rect(6,12,88,17,p.shade,3)
    repeat(6) { i -> tile(12+i*13,13,10,12,if (i%2==0) p.trim else p.wood,1) }
    move(0,t*16) {
        tile(6,12,88,17,p.fabric.light(.17f),2)
        rect(35,17,30,5,p.wood.dark(),3); line(36,18,64,18,p.glow,2.5f)
    }
    for (x in listOf(84,95)) { tile(x-6,-4,9,8,p.wood,1); rect(x-5,-6,7,2,p.trim,1) }
}
