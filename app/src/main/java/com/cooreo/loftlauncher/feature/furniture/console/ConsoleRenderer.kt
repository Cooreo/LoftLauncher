package com.cooreo.loftlauncher.feature.furniture.console

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun ConsoleRenderer(state: Artwork) = Illustration(state) {
    val open = state.pose.part
    val dark = rgb(0x292738)
    oval(4,83,93,14,p.shade.a(.37f)); legs(13,88,76,20)
    tile(2,7,96,74,p.wood,4); rect(6,16,88,55,p.shade,2)
    val colors = listOf(Ice,p.accent,p.trim,p.glow,rgb(0xaf6399))
    for (i in 0..9) {
        val x=9+i*4
        rect(x,24,3.5f,43,colors[i%5],1); rect(x,30,3,6,dark.a(.65f)); rect(x,58,3,5,p.trim.a(.65f))
    }
    tile(52,22,39,43,dark,4); rect(56,33,30,4,Color.Black,2); filament(84,53,2,Ice)
    move(-open*26,0) {
        tile(5,14,44,58,p.wood.light(.17f),2); outline(9,19,36,47,p.shade.a(.24f),1)
        oval(41,35,3,18,p.glow)
    }
    move(0,-16*open) {
        oval(13,-5,25,23,dark); rect(17,-6,18,15,dark,4)
        line(18,3,24,3,p.trim,1.3f); line(21,-1,21,7,p.trim,1.3f)
        dot(30,6,1.7f,Ice); dot(33,0,1.6f,Coral)
    }
    tile(0,3,100,8,p.wood,2)
}
