package com.cooreo.loftlauncher.feature.furniture.shelf

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun ShelfRenderer(state: Artwork) = Illustration(state) {
    val pop = state.pose.part
    val turn = state.pose.progress.phase(.46f,1f)
    val colors = listOf(p.accent, p.fabric, p.trim, rgb(0x9d5360), rgb(0x6a808d), p.glow)
    rect(4,80,94,15,p.shade.a(.18f),4)
    for (x in listOf(10,87)) poly(p.wood.dark(.35f),x,82,x+6,82,x,99)
    tile(1,72,98,12,p.wood,2)
    for (i in 0..10) {
        if (i == 6) continue
        val x = 5+i*6
        val y = 14+i*17%23
        rotateAt(if (i==10) -12f else 0f,x,72) {
            rect(x,y,5.6f,72-y,colors[i%colors.size],1)
            rect(x,y+3,5.6f,2,p.shade.a(.4f)); rect(x+1,53,3,10,p.trim.a(.66f),1)
            line(x+1,y+1,x+1,71,Color.White.a(.29f),.6f)
        }
    }
    stretch(.71f,1.5f,85,72) { plant(85,72,2.4f) }
    move(4*pop,-14*pop) {
        stretch(1+pop*.24f,1+pop*.33f,44,40) {
            tile(41,10,6,62,rgb(0x733842)); line(44,21,44,54,p.glow,.8f)
            rect(42,15,4,3,p.trim); rect(42,61,4,3,p.trim)
            if (pop > 0f) {
                val width = pop*23f
                rect(47,10,width,62,rgb(0x853843),1)
                rect(47,12,width*.93f,57,p.trim,1)
                repeat(7) { i -> line(48,20+i*6,48+width*.7f,20+i*6,p.wood.a(.6f),.75f) }
                // The cover rotates about the spine only after the volume clears its neighbors.
                stretch(1f-2f*turn,1f,44,41) {
                    rect(44,10,width+2,62,rgb(0x9d4355),1)
                    outline(45,14,width,54,p.glow,1,.7f)
                    if (turn < .5f) {
                        dot(44+width/2,36,4,p.glow); line(49,53,62,53,p.trim,1.3f)
                    } else {
                        rect(45,12,width,57,p.trim,1)
                        repeat(7) { i -> line(47,20+i*6,62,20+i*6,p.wood.a(.6f),.75f) }
                    }
                }
                if (turn > .5f) line(46,13,46,69,p.wood.a(.42f),1.3f)
            }
        }
    }
}
