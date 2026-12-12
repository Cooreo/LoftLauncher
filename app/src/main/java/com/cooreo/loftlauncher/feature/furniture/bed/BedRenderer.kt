package com.cooreo.loftlauncher.feature.furniture.bed

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import com.cooreo.loftlauncher.core.model.Architecture

@Composable
internal fun BedRenderer(state: Artwork) = Illustration(state) {
    val girly = state.room.style == Architecture.GIRLY
    val voxel = state.room.style == Architecture.VOXEL
    val rise = state.pose.part
    val sheet = if (girly) rgb(0xe895b7) else p.fabric
    val round = if (voxel) 0 else 5
    oval(2,76,98,23,p.shade.a(.27f))
    legs(13,91,79,17)
    tile(4,4,91,57,if (girly) sheet.dark(.16f) else p.wood,round)
    if (girly) {
        for (i in 0..5) oval(4+i*15,-1,16,21,sheet.dark(.15f))
        for (row in 0..1) for (i in 0..8) {
            val x = 10+i*9+row*4; val y = 12+row*12
            line(x-4,y-6,x+4,y+6,p.trim.a(.32f),.7f); line(x-4,y+6,x+4,y-6,p.shade.a(.3f),.65f)
            dot(x,y,1,p.trim)
        }
    } else {
        for (i in 0..10) { val x=9+i*8; line(x,9,x,42,p.shade.a(.38f),.8f); line(x+1,9,x+1,42,p.trim.a(.3f),.6f) }
        rect(5,20,89,2,p.wood.dark(.18f))
    }
    poly(p.trim,10,30,89,30,98,62,2,62); tile(2,56,96,29,p.trim,round)
    for (x in listOf(12,52)) rotateAt(if (x<50) -4f else 5f,x+18,28) {
        tile(x,19,36,25,p.trim,round); outline(x+2,21,32,21,p.wood.a(.23f),round,.5f)
        line(x+2,25,x+6,27,p.wood.a(.2f)); line(x+34,38,x+30,36,p.wood.a(.2f))
    }
    if (girly) stretch(2.3f,3.4f,50,32) { heart(50,32,rgb(0xd04975)); heart(50,31,rgb(0xfa7e98)) }
    else rotateAt(8f,54,34) { tile(44,25,19,20,p.accent,round); knob(53,34,1.4f,p.trim) }
    move(0,8*rise) {
        poly(sheet,7,39,93,39,99,67,1,67)
        grad(1,57,98,24,sheet,sheet.dark(.29f),round)
        repeat(7) { i ->
            val x=7+14*i
            line(x,61,x-1,79,p.shade.a(.2f),1.3f); line(x+1,60,x+1,78,Color.White.a(.15f),1.1f)
        }
        tile(5,38,90,10,sheet.light(.23f),round)
        line(3,73,97,73,p.trim.a(.66f),2f); line(3,76,97,76,p.trim.a(.4f),.65f)
        for (i in 0..8) { val x=10+10*i; poly(p.trim.a(.38f),x-3,55,x,51,x+3,55,x,59) }
    }
    tile(4,82,92,8,p.wood,2)
    if (rise > 0f) {
        bloom(50,30,29,p.glow.a(.59f*rise))
        repeat(3) { i -> move(32+i*10,27-rise*(i+1)*11) {
            val c=p.trim.a(rise); line(0,0,5,0,c,1.4f); line(5,0,0,7,c,1.4f); line(0,7,5,7,c,1.4f)
        } }
    }
}
