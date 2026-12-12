package com.cooreo.loftlauncher.feature.room

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import kotlin.math.ceil

@Composable
fun RoomArt(room: Room, ink: Ink, geometry: Geometry) {
    Canvas(Modifier.fillMaxSize()) {
        translate(top = geometry.top) {
            scale(geometry.sx, geometry.sy, androidx.compose.ui.geometry.Offset.Zero) {
                val top = -ceil(geometry.top / geometry.sy).toInt()
                val bottom = 600 + ceil(geometry.bottom / geometry.sy).toInt()
                with(Art(this, ink)) {
                    if (room.style == Architecture.GEOMETRY) {
                        neonStage(room.neon, top, bottom)
                    } else {
                        if (room.palette == Palette.OLED) rect(0,top,412,415-top,Color.Black) else wall(top)
                        floor(bottom)
                        when (room.style) {
                            Architecture.TEEN -> { rug(); fairyLights(-108, false) }
                            Architecture.KIDS -> { rug(); playroom() }
                            Architecture.VOXEL -> blocks(top, bottom)
                            Architecture.GIRLY -> boudoir(top)
                            else -> { rug(); lighting(top) }
                        }
                    }
                }
            }
        }
    }
    if (room.style == Architecture.TEEN) Gallery(room, geometry, ink)
}

private fun Art.wall(top: Int) {
    grad(0,top,412,418-top,p.wall.dark(.13f),p.wall.light(.1f))
    bloom(210,118,252,p.trim.a(.12f))
    for (x in 0..412 step 34) {
        line(x,top,x,411,p.shade.a(.035f),.7f)
        line(x+1,top,x+1,411,p.trim.a(.08f),1.3f)
    }
    // Crown moulding, recessed back wall and a panelled dado.
    grad(0,top,412,20-top,p.shade.a(.52f),Color.Transparent)
    for (x in 9..411 step 66) {
        outline(x,306,60,87,p.shade.a(.13f),3,2f)
        outline(x+1,307,60,87,p.trim.a(.23f),3,1.5f)
    }
    grad(0,289,412,14,p.shade.a(.2f),Color.Transparent)
    rect(0,287,412,4,p.trim.a(.4f)); rect(0,286,412,1,p.trim.a(.65f))
    for (side in 0..1) stretch(if (side==0) 1f else -1f,1f,206,0) {
        poly(p.shade.a(.12f), 0,top, 15,top, 15,410, 0,438)
        line(16,top,16,406,p.shade.a(.1f),2f)
        line(17,top,17,406,p.trim.a(.22f))
    }
    grad(0,396,412,17,p.trim.dark(.05f),p.wood.dark(.26f)); rect(0,396,412,2,p.trim)
    rect(0,401,412,1,p.shade.a(.2f)); rect(0,411,412,5,p.shade.a(.8f))
}

private fun Art.floor(bottom: Int) {
    grad(0,414,412,bottom-413,p.floor.dark(.19f),p.floor.light(.09f))
    for (i in -6..6) {
        val x = 206 + i * 41
        val u = x + (bottom - 414) * i / 9
        line(x,414,u,bottom,p.shade.a(.48f),1.1f)
        line(x+2,414,u+2,bottom,p.trim.a(.21f),1.2f)
        repeat(4) { j ->
            line(x+8+j*8,414,u+10+j*12,bottom,p.shade.a(.06f),1f+j*.25f)
        }
        val y = 460 + (i+6)*57%135
        val k = x + (y-414)*i/9
        line(k,y,k+41+(y-414)/9,y,p.shade.a(.3f),1.3f)
    }
    grad(0,414,412,34,p.shade.a(.52f),Color.Transparent)
    grad(0,561,412,(bottom-560).coerceAtLeast(1),Color.Transparent,p.shade.a(.57f))
}

private fun Art.rug() {
    oval(34,451,346,131,p.shade.a(.37f))
    oval(32,445,346,131,p.fabric.dark(.45f))
    oval(33,443,346,130,p.fabric)
    for (i in 0..4) {
        val r = 4+i*4
        arc(33+r,443+r,346-2*r,130-2*r,0f,360f,p.trim.a(if (i%2==0) .55f else .2f),1.7f)
    }
    repeat(11) { i ->
        val x = 81+i*25
        poly(p.trim.a(.36f), x-9,508,x,502,x+9,508,x,514)
    }
}

private fun Art.lighting(top: Int) {
    for (x in listOf(54,358)) {
        cone(x,0,89,238,p.glow.a(.42f))
        bloom(x,40,130,p.glow.a(.23f))
        line(x,top,x,-8,p.shade,.95f)
        filament(x,1,5)
        poly(p.shade,x-14,0,x-6,-12,x+6,-12,x+14,0)
        oval(x-14,-2,28,4,p.glow.light(.42f))
    }
}
