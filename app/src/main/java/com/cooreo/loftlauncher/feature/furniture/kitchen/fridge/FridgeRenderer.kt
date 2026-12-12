package com.cooreo.loftlauncher.feature.furniture.kitchen.fridge

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun FridgeRenderer(state: Artwork) = Illustration(state) {
    val t=state.pose.part
    val mint = p.fabric.light(.29f)
    oval(2,95,98,5,p.shade.a(.39f)); legs(14,85,92,6)
    tile(4,2,93,92,p.shade,6); rect(8,32,83,59,p.trim,4)
    if (t>0f) {
        bloom(45,47,34,Ice.a(t*.64f))
        repeat(3) { row ->
            val y=39+row*17
            rect(10,y+11,80,2,p.fabric)
            for (i in 0..3) {
                val x=14+18*i
                if (row==0) { tile(x,y+3,13,8,p.accent); rect(x+3,y,7,4,p.glow) }
                if (row==1) { oval(x,y+5,13,6,rgb(0xe97852)); rect(x+3,y+4,5,2,p.fabric) }
                if (row==2) tile(x,y,12,11,if(i%2==0) p.fabric else Ice,3)
            }
        }
    }
    tile(5,2,89,26,mint,6); rect(15,12,29,2,p.trim,1); rect(17,16,17,1,p.trim,1)
    tile(79,13,6,11,p.trim,2)
    stretch(1-t*.89f,1f,5,31) {
        tile(5,30,89,64,mint,5); tile(79,36,6,16,p.trim,2)
        line(11,34,11,86,p.trim.a(.55f),1.2f)
        rotateAt(-6f,34,44) {
            tile(22,40,36,17,p.trim,1); rect(25,41,30,11,p.fabric)
            poly(p.accent,25,52,36,45,44,50,49,46,55,52); oval(33,38,9,4,rgb(0xd04e43))
        }
        stretch(1.5f,.8f,57,64) { heart(57,64,Coral) }
        rect(20,87,52,1,p.shade.a(.24f),1)
    }
}
