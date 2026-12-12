package com.cooreo.loftlauncher.feature.furniture.livingroom.coffeetable

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun CoffeeTableRenderer(state: Artwork) = Illustration(state) {
    val t=state.pose.part
    oval(4,73,94,24,p.shade.a(.3f)); legs(17,84,49,41); legs(28,72,42,33)
    oval(1,24,98,41,p.wood.dark(.35f)); oval(1,17,98,40,p.wood)
    arc(4,20,92,34,0f,360f,p.trim.a(.48f),1.2f)
    for (i in 0..3) line(18+i,32+i*4,44+i,32+i*4,p.shade.a(.19f),.9f)
    rotateAt(-4f-7*t,45,31) {
        poly(p.fabric,26,12,42,16,56,9,68,13,68,41,55,38,41,46,26,40)
        for (i in 0..2) line(29+i*12,16,30+i*12,38,p.trim,1.1f)
        line(31,34,49,21,p.glow,2f); line(49,21,62,32,p.glow,2f)
        move(0,-12*t) { dot(53,18,4,Coral); poly(Coral,49,19,57,19,53,29); dot(53,18,1.6f,p.trim) }
    }
    oval(68,31,19,10,p.trim.dark()); arc(79,16,10,14,260f,222f,p.trim,2f)
    tile(70,14,13,20,p.trim,4); oval(70,11,13,7,p.trim); oval(71,12,11,5,p.wood.dark(.6f))
    repeat(2) { i -> arc(73+i*3,1-4*t,4,9,94f,150f,Color.White.a(.57f),.8f) }
}
