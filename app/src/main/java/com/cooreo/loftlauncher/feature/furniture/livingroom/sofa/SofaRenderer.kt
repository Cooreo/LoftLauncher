package com.cooreo.loftlauncher.feature.furniture.livingroom.sofa

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun SofaRenderer(state: Artwork) = Illustration(state) {
    val spread = state.pose.part
    oval(2,82,96,15,p.shade.a(.36f)); legs(11,90,78,17)
    tile(6,6,88,70,p.fabric.dark(.28f),11)
    for (i in 0..2) {
        val x = 9+i*28
        tile(x,8,27,51,p.fabric,7)
        outline(x+2,11,23,44,p.trim.a(.28f),6,.6f)
        for (j in 0..1) {
            val dx = x+8+j*11
            dot(dx,27,1.6f,p.shade.a(.37f)); dot(dx,26,1,p.fabric.light(.28f))
            line(dx-2,23,dx,26,p.shade.a(.2f),.8f); line(dx,27,dx+2,30,p.shade.a(.2f),.8f)
        }
    }
    tile(5,58,90,26,p.fabric.dark(.17f),6)
    for (x in listOf(10,50)) tile(x,49,39,22,p.fabric.light(.05f),5)
    for (x in listOf(1,86)) tile(x,32,13,52,p.fabric,6)
    rotateAt(-14f-23*spread,24,42) {
        tile(15,25,18,35,p.accent,4)
        for (x in 18..30 step 4) line(x,28,x,57,p.trim.a(.42f),.9f)
    }
    rotateAt(17f+20*spread,72,44) {
        tile(63,26,19,34,p.trim,4)
        for (i in 0..2) {
            val y=29+i*9
            line(66,y,72,y+6,p.accent,1.3f); line(72,y+6,79,y,p.accent,1.3f)
        }
    }
    if (spread > 0f) move(0,-spread*16) {
        rect(38,30,22,27,p.trim.a(spread),5); repeat(3) { i -> dot(44+i*5,44,1.4f,p.shade.a(spread)) }
    }
}
