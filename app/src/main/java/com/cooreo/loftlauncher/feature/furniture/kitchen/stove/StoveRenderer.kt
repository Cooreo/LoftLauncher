package com.cooreo.loftlauncher.feature.furniture.kitchen.stove

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun StoveRenderer(state: Artwork) = Illustration(state) {
    val door = state.pose.part
    val metal = rgb(0xb5b4ab)
    val dark = rgb(0x34323b)
    legs(12,88,89,9); tile(3,24,94,70,metal,4)
    rect(1,22,98,5,dark,2)
    for (x in listOf(10,59)) {
        oval(x,20,31,3,p.shade); line(x,21,x+29,21,p.shade,2.3f)
    }
    tile(12,8,33,13,p.accent,4); rect(9,6,39,3,p.wood.dark(),2); knob(28,4,2.4f,dark)
    line(12,13,5,13,dark,2.1f); line(45,13,52,13,dark,2.1f)
    for (x in 12..90 step 15) knob(x,32,3.8f,dark)
    rect(10,39,80,43,p.shade,4)
    if (door>0f) {
        repeat(3) { i -> line(14,51+i*7,87,51+i*7,p.trim.dark(),1.3f) }
        bloom(51,55,34,p.glow.a(.66f*door)); oval(25,48,49,10,p.glow)
        repeat(3) { i -> line(38+i*11,50,35+i*11,54,p.wood,1.6f) }
    }
    stretch(1f,1f-.84f*door,50,82) {
        tile(9,38,82,45,dark,4); rect(17,48,66,30,p.shade.dark(.53f),4)
        poly(Color.White.a(.11f),22,49,55,49,41,77,18,77)
        line(19,43,81,43,metal,3.5f); line(21,42,79,42,Color.White,.66f)
    }
    for (i in 0..3) line(17+i*19,88,30+i*19,88,dark,.9f)
}
