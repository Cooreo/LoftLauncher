package com.cooreo.loftlauncher.feature.furniture.nighttable

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import com.cooreo.loftlauncher.core.system.LocalPhone
import com.cooreo.loftlauncher.core.system.PhoneState

@Composable
internal fun NightTableRenderer(state: Artwork) {
    val phone = LocalPhone.current
    val timer = cycle(state.active && phone != PhoneState.IDLE, 1050)
    Illustration(state) {
        val t = timer.value
        val lifted = state.pose.part
        oval(1,90,99,10,p.shade.a(.26f)); legs(15,84,85,13)
        tile(7,56,85,34,p.wood,3)
        repeat(2) { i ->
            val y = 60+i*14
            tile(12,y,75,12,p.wood.light(.12f),2); line(19,y+8,37,y+8,p.shade.a(.09f),.5f)
            oval(45,y+4,10,3,p.shade.a(.35f)); oval(45,y+3,10,3,p.glow)
        }
        poly(p.wood.light(),10,47,90,47,98,55,2,55); tile(2,53,96,5,p.wood,2)
        // Brass standard, pleated shade and a pool of light on the tabletop.
        cone(30,24,44,37,p.glow.a(.74f)); bloom(29,19,40,p.glow.a(.62f))
        oval(12,47,37,5,p.shade.a(.45f)); oval(15,45,31,5,p.glow.dark(.38f)); oval(17,44,27,4,p.glow)
        rect(27,21,6,25,p.wood.dark(.42f),2); line(29,27,29,45,p.trim,1.5f)
        filament(30,23,4); line(45,21,45,34,p.shade,.5f); knob(45,34,1.3f)
        poly(p.accent,14,4,46,4,55,24,5,24)
        poly(p.glow.light(.39f),19,4,41,4,48,24,12,24)
        repeat(7) { i -> line(15+i*5,5,8+i*7,22,p.wood.a(.27f),1.2f) }
        oval(5,22,50,4,p.glow); oval(9,22,42,2,p.trim); oval(14,3,32,2,p.trim)
        // Separate handset and coil keep the keypad still during a ring.
        val red = rgb(0xb1483c)
        val shake = if (phone == PhoneState.RINGING) wave(t*8)*3 else 0f
        oval(48,50,47,4,p.shade.a(.55f)); tile(50,34,43,17,red,4)
        rect(57,35,27,15,p.shade,2)
        for (row in 0..3) for (col in 0..2) {
            val x = 59+col*8; val y = 36+row*3.4f
            rect(x,y,6,2.5f,p.trim,.7f); dot(x+3,y+1,.6f,p.shade)
        }
        for (i in 0..10) oval(47+wave(i*.14f)*2,30+i*2-11*lifted*(10-i)/10,6,2.3f,p.shade)
        move(shake,-13*lifted) {
            rotateAt(-14f*lifted+shake,72,29) {
                rect(49,26,45,5,red.dark(),3); rect(51,25,41,4,red.light(.08f),3)
                for (x in listOf(46,82)) {
                    rect(x,26,14,8,red,3); rect(x,31,14,3,red.dark(.48f),1)
                }
                line(57,26,83,26,p.trim.a(.64f),.8f)
            }
        }
        if (phone == PhoneState.RINGING) {
            repeat(3) { i ->
                val r = 12 + i*7
                arc(71-r,23-r,r*2,r*2,210f,120f,p.glow.light().a(.7f+.27f*wave(t-i*.2f)),1.8f)
            }
            filament(88,41,2)
        }
        if (phone == PhoneState.ACTIVE) {
            bloom(73,17,21,rgb(0x36ff90).a(.46f))
            repeat(13) { i ->
                val amp = 2f+4f*wave(t*3+i*.24f)
                line(54+i*3,17-amp,54+i*3,17+amp,rgb(0x44ff98),1.8f)
            }
        }
    }
}
