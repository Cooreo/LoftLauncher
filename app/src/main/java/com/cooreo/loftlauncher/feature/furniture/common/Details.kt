package com.cooreo.loftlauncher.feature.furniture.common

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import kotlin.math.*

/** Read the returned state in the draw lambda so idle rooms never recompose on animation ticks. */
@Composable
fun cycle(active: Boolean, millis: Int): State<Float> {
    if (!active) return remember { mutableFloatStateOf(0f) }
    return rememberInfiniteTransition(label = "Local motion").animateFloat(0f, 1f,
        infiniteRepeatable(tween(millis, easing = LinearEasing)), label = "Cycle")
}

fun pulse(t: Float) = sin(t * PI).toFloat()
fun wave(t: Float) = sin(t * 2 * PI).toFloat()

fun Art.legs(left: Int, right: Int, y: Int, length: Int) {
    for (x in listOf(left, right)) {
        poly(p.wood.dark(.35f), x-3,y,x+4,y,x+2,y+length,x-2,y+length)
        line(x-2,y+1,x-1,y+length-1,p.trim.a(.35f))
    }
}

fun Art.knob(x: Int, y: Int, radius: Float = 1.8f, c: Color = p.glow) {
    dot(x,y+1,radius*1.2f,p.shade.a(.57f)); dot(x,y,radius,c.dark(.15f)); dot(x-.5f,y-.5f,radius*.55f,c.light(.46f))
}

fun Art.plant(x: Int, y: Int, size: Float) = move(x,y) {
    stretch(size,size,0,0) {
        for (i in -2..2) rotateAt(i*25f,0,-3) {
            oval(-2,-13,4,10,if (i%2==0) rgb(0x5a9571) else rgb(0x85b684)); line(0,-4,0,-11,p.trim.a(.35f),.5f)
        }
        poly(p.accent, -5,-6,5,-6,3,0,-3,0); rect(-6,-7,12,2,p.accent.light(),1)
    }
}

fun Art.heart(x: Int, y: Int, color: Color) = move(x,y) {
    dot(-2,-1,2.6f,color); dot(2,-1,2.6f,color); poly(color,-5,-1,5,-1,0,5)
}
