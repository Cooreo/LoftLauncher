package com.cooreo.loftlauncher.feature.room

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.core.system.rememberPhoto
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlin.math.*

@Composable
internal fun Gallery(room: Room, g: Geometry, ink: Ink) {
    val density = LocalDensity.current
    for (i in 0..2) {
        val photo = rememberPhoto(room.posters.getOrNull(i))
        Box(Modifier.absoluteOffset { IntOffset(((48 + i*118)*g.sx).roundToInt(), (g.top-78*g.sy).roundToInt()) }
            .size(with(density) { (80*g.sx).toDp() }, with(density) { (76*g.sy).toDp() })
            .graphicsLayer { rotationZ = listOf(-5f,3f,-2f)[i] }) {
            Canvas(Modifier.fillMaxSize()) {
                art(ink) {
                    tile(0,0,100,100,p.trim,1)
                    val c = listOf(p.fabric, p.accent, p.shade)[i]
                    grad(6,6,88,82,c,c.dark(.26f))
                    when (i) {
                        0 -> { dot(50,42,26,p.glow); poly(p.shade,6,76,31,45,50,69,71,54,94,77,94,88,6,88) }
                        1 -> repeat(8) { j -> arc(14+j*4,18+j*4,72-8*j,72-8*j,180f,180f,if (j%2==0) p.trim else p.fabric,4f) }
                        else -> { dot(50,47,27,p.fabric); rotateAt(-25f,50,47) { arc(9,39,82,16,0f,360f,p.glow,3f) }; filament(76,20,3) }
                    }
                }
            }
            if (photo != null) Image(photo, null, Modifier.padding(with(density) { (5*g.sx).toDp() })
                .fillMaxSize(), contentScale = ContentScale.Crop)
            Canvas(Modifier.fillMaxSize()) { art(ink) { rect(32,-6,36,14,p.trim.a(.81f)) } }
        }
    }
}

internal fun Art.fairyLights(base: Int, ribbons: Boolean) {
    val colors = listOf(p.glow, p.trim, p.accent.light(), Ice)
    for (i in 0..24) {
        val x=i*17; val y=base+(pulse(i/8f%1f)*16).toInt()
        line(x,y,x+17,base+(pulse((i+1)/8f%1f)*16).toInt(),p.shade.a(.65f),1.3f)
        line(x,y,x,y+4,p.shade,1f)
        if (ribbons && i%4 == 2) {
            poly(p.accent,x-10,y-5,x+10,y+6,x+10,y-5,x-10,y+6)
            line(x,y+4,x-5,y+13,p.accent,2f); line(x,y+4,x+5,y+12,p.accent,2f)
        }
        filament(x,y+5,3,colors[i%4]); cone(x,y+6,16,41,p.glow.a(.26f))
    }
}

internal fun Art.playroom() {
    val colors = listOf(p.fabric, p.accent, p.glow, rgb(0x81b481), rgb(0xd66d67))
    for (i in 0..14) {
        val x=i*30
        val y=-75+(pulse(i/7f%1f)*18).toInt()
        line(x,y,x+30,-75+(pulse((i+1)/7f%1f)*18).toInt(),p.wood,2f)
        poly(colors[i%5], x+1,y,x+29,y,x+15,y+30)
    }
    tile(66,293,278,103,p.wood.light(),4)
    repeat(5) { i ->
        val x=72+i*54
        rect(x,301,48,87,p.shade.a(.56f),3)
        if (i%2==0) {
            dot(x+16,344,8,p.accent); dot(x+34,344,8,p.accent); dot(x+25,354,15,p.glow)
            dot(x+20,352,2,p.shade); dot(x+29,352,2,p.shade); oval(x+20,357,9,6,p.wood)
        } else {
            tile(x+8,329,21,20,p.trim); tile(x+20,310,19,19,p.accent)
        }
        tile(x+2,361,44,27,colors[(i+1)%5],3); rect(x+13,367,22,5,p.shade.a(.45f),2)
    }
    cone(206,-37,126,255,p.glow.a(.32f)); filament(206,-39,7)
}

internal fun Art.blocks(top: Int, bottom: Int) {
    val oak = lerp(p.wood,rgb(0xbd905a),.42f)
    for (row in 0..((410-top)/29)) {
        val y=410-row*29
        for (i in -1..4) {
            val x=i*96+row%2*48
            val c=if ((row+i)%3==1) oak else oak.dark(.1f)
            rect(x,y-28,95,27,c); rect(x,y-28,95,2,c.light(.22f)); rect(x,y-5,95,4,c.dark())
            rect(x+12,y-14,42,3,c.dark(.12f)); rect(x+66,y-22,21,4,c.light(.14f)); rect(x+33,y-23,11,4,c.dark(.16f))
        }
    }
    for (row in 0..((bottom-410)/35)) for (i in 0..8) {
        val x=i*53; val y=410+35*row
        rect(x,y,52,34,if ((i+row)%2==0) p.floor else p.floor.dark(.26f))
        rect(x+4,y+4,44,2,p.trim.a(.21f))
    }
    for (x in listOf(17,395)) {
        rect(x-5,31,11,61,p.wood.dark(.54f)); rect(x-5,18,11,18,p.shade)
        bloom(x,14,79,p.glow.a(.92f)); rect(x-9,8,19,22,rgb(0xe8652f)); rect(x-6,0,12,24,p.glow); rect(x-3,12,6,11,p.trim)
        rect(x-3,-14,5,6,p.glow); rect(x+5,-9,4,4,p.glow.light())
    }
}

internal fun Art.boudoir(top: Int) {
    for (i in 0..14) rect(i*30,top,14,396-top,p.trim.a(.32f))
    for (i in 0..8) for (j in 0..6) {
        val x = 26+60*j; val y=10+i*45
        dot(x,y,2,p.accent.a(.45f)); line(x,y-6,x,y+6,p.trim.a(.76f),.9f)
    }
    fairyLights(-40, true)
    oval(24,446,364,140,p.trim.a(.84f))
    repeat(56) { i ->
        val angle=2*PI*i/56
        val x=(206+180*cos(angle)).toFloat(); val y=(516+68*sin(angle)).toFloat()
        ring(x,y,8,p.trim,4f); dot(x,y,3,p.accent)
    }
    for (i in 0..6) arc(27+i*7,448+i*7,358-14*i,136-14*i,0f,360f,p.accent.a(.68f),1.4f)
    stretch(4f,4f,206,516) { heart(206,516,p.accent) }
}

internal fun Art.neonStage(theme: NeonTheme, top: Int, bottom: Int) {
    val (key, fill) = theme.colors()
    val bg = lerp(p.wall.dark(.84f),fill,.12f)
    grad(0,top,412,bottom-top,bg,Color.Black)
    bloom(179,205,285,fill.a(.37f))
    for (x in 0..412 step 42) line(x,top,x,409,key.a(.17f),1f)
    for (y in 407 downTo top step 42) line(0,y,412,y,fill.a(.27f),1f)
    for (i in -13..13) line(206+i*18,411,206+i*87,bottom,key.a(.68f),1.4f)
    var y=411f
    while (y < bottom) { line(0,y,412,y,key.a(.66f),1.55f); y += 11f+(y-411)*.22f }
    rect(0,405,412,9,fill); rect(0,408,412,3,key)
    for (x in listOf(6,406)) {
        line(x,top,x,412,key,3f); line(x,top,x,412,key.a(.13f),13f)
        for (i in 0..2) {
            val cy=37+i*152
            bloom(x,cy,72,key.a(.47f))
            repeat(14) { j -> rotateAt(360f*j/14f,x,cy) {
                poly(key,x-8,cy-25,x+4,cy-42,x+6,cy-25)
            } }
            dot(x,cy,30,key); dot(x,cy,27,bg); ring(x,cy,9,key,2.5f)
        }
    }
    for (i in 0..9) {
        val x=9+i*44
        rotateAt(45f,x,-17) { outline(x-10,-27,20,20,key,0,2f); rect(x-6,-23,12,12,fill) }
    }
}
