package com.cooreo.loftlauncher.feature.furniture.livingroom.fireplace

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun FireplaceRenderer(state: Artwork) {
    val flame = cycle(state.active, 2300)
    Illustration(state) {
        val t = flame.value
        val gold = rgb(0xffb54f)
        val brick = rgb(0x995041)
        tile(3,16,94,77,p.trim,3)
        for (row in 0..8) for (i in 0..5) {
            val x=5+14*i+row%2*5
            rect(x,20+row*8,13,7,if ((i+row)%3==2) brick.light(.09f) else brick,1)
        }
        tile(0,9,100,9,p.wood,2); tile(1,87,98,10,p.wood.dark(),2)
        rect(18,31,64,59,p.shade,15); rect(18,59,64,30,p.shade)
        rect(22,36,56,51,p.shade.dark(.42f),14)
        for (i in 0..2) line(29+i*4,80-i*5,72-i*4,77+i*3,p.wood.dark(.42f),6f)
        bloom(51,67,44+14*state.pose.part,gold.a(.64f+.08f*wave(t*3)))
        for (i in 0..4) {
            val x = 29+i*10
            val h = (12+9*wave(t*2+i*.63f)+i%3*5+state.pose.part*9).toInt()
            poly(rgb(0xe65222),x-6,76,x-4,65,x+3,63-h,x+6,69,x+8,76)
            poly(gold,x-5,76,x,70-h,x+3,67,x+6,76); dot(x+1,75,3,rgb(0xffe18b))
        }
        repeat(7) { i -> dot(30+(i*19)%42,75-((i*.34f+t)%1)*38,.8f,gold) }
        for (x in listOf(24,76)) rect(x,72,2,17,p.shade)
        rect(22,80,56,3,p.shade); plant(82,9,1.5f); rect(14,1,6,8,p.trim,2); filament(17,-1,2,gold)
    }
}
