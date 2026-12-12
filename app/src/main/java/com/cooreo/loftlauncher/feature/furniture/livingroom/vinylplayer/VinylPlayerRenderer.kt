package com.cooreo.loftlauncher.feature.furniture.livingroom.vinylplayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun VinylPlayerRenderer(state: Artwork) = Illustration(state) {
    val t = state.pose.part
    val black = rgb(0x212334)
    oval(3,83,95,14,p.shade.a(.3f)); tile(3,13,94,74,p.wood,6)
    tile(6,9,88,65,p.wood.light(),4); tile(8,13,83,56,black.light(.08f),4)
    stretch(1f,.86f,40,40) {
        dot(40,40,30,black)
        for (r in 12..28 step 2) ring(40,40,r,Color.White.a(.17f),.7f)
        rotateAt(t*332,40,40) {
            poly(Color.White.a(.11f),40,40,12,32,25,16)
            dot(40,40,11,p.accent); line(37,33,44,33,p.trim,1.4f); dot(40,40,2,p.trim)
        }
    }
    rotateAt(27f*t,82,20) {
        line(82,20,77,50,p.trim,2.1f); line(77,50,69,58,p.trim,2f); tile(65,54,8,7,p.glow)
    }
    knob(82,20,4.5f,p.trim); knob(82,60,3.1f,p.accent)
    repeat(7) { i -> line(10+i*6,80,13+i*6,80,p.shade,2f) }
    filament(87,80,1,Ice)
}
