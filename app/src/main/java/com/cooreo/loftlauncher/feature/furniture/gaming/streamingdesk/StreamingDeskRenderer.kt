package com.cooreo.loftlauncher.feature.furniture.gaming.streamingdesk

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun StreamingDeskRenderer(state: Artwork) = Illustration(state) {
    val t=state.pose.part
    val black=rgb(0x25203b)
    val neon=rgb(0x9977f6)
    rect(6,53,5,43,black,2); rect(89,53,5,43,black,2)
    line(10,87,91,87,black,4f); tile(1,48,98,7,black,2); line(1,53,99,53,neon,1.4f)
    cone(53,28,52,50,neon.a(.31f)); bloom(48,29,44,neon.a(.43f))
    for (i in 0..1) {
        val x = 5+i*46
        rect(x+19,36,4,10,black); rect(x+13,45,16,2,black)
        tile(x,12,43,27,black,2); grad(x+2,14,39,23,p.fabric.dark(),neon,1)
        if (i==0) {
            poly(p.shade,x+2,33,x+12,24,x+23,32,x+31,22,x+41,31,x+41,37,x+2,37)
            dot(x+14,20,3,p.glow); line(x+6,35,x+36,35,Ice,1f)
        } else {
            rect(x+4,16,25,15,p.shade,1); poly(Ice,x+14,20,x+21,23,x+14,27)
            repeat(5) { j -> line(x+31,17+j*3,x+37,17+j*3,Ice.a(.74f),.8f) }
            rect(x+4,33,34*t+2,1.4f,Ice)
        }
    }
    rect(20,9,10,4,black,2); filament(25,11,1,if (t>0f) Coral else Ice)
    line(86,45,96,33,black,2.8f); line(96,33,83,27,black,2f)
    tile(78,23,7,12,black,4); line(79,27,84,27,neon,1f)
    tile(28,44,39,5,black,1); repeat(12) { i -> rect(30+i*3,45,2,2,if(i%2==0) Ice else neon) }
    line(61,81,61,95,black,5f); line(49,95,73,95,black,3f)
    move(-11*t,0) {
        tile(44,60,35,26,black,7); rect(48,59,27,8,p.fabric,3); line(51,68,51,82,neon,2f)
        line(72,68,72,82,neon,2f); poly(Ice,57,70,62,75,67,70,62,78)
    }
}
