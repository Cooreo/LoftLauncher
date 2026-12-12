package com.cooreo.loftlauncher.feature.furniture.gaming.gamingpc

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun GamingPcRenderer(state: Artwork) = Illustration(state) {
    val t=state.pose.part
    val body=rgb(0x202034)
    val violet=rgb(0xae7cff)
    oval(1,90,98,10,p.shade.a(.51f)); legs(12,88,89,8)
    tile(4,3,92,90,body,4); rect(9,8,78,80,body.dark(.53f),3)
    for (i in 0..2) {
        val y=22+i*26
        val c = if (i==1) violet else Ice
        bloom(65,y,22,c.a(.41f+.42f*t))
        stretch(1.46f,1f,65,y) {
            ring(65,y,11,c,1.8f)
            repeat(7) { j -> rotateAt(51.4f*j+320*t,65,y) { oval(62,y-9,5,8,c.a(.44f)) } }
            dot(65,y,3,c.light())
        }
    }
    rect(14,13,27,29,body.light(.08f),2)
    for (i in 0..3) rect(17+i*6,17,3,21,if (i%2==0) Ice else violet,1)
    rect(11,46,36,9,body.light(.29f),1); rect(14,47,30*t+1,2,Ice,1)
    line(19,57,19,74,violet,1.6f); line(24,57,24,74,violet,1.6f); rect(13,74,29,10,body,1)
    poly(Color.White.a(.06f),9,8,59,8,24,87,9,87)
    line(91,13,91,80,Ice,1.1f); filament(90,8,1,Ice)
}
