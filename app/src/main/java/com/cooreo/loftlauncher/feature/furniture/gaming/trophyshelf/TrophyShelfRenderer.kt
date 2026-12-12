package com.cooreo.loftlauncher.feature.furniture.gaming.trophyshelf

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun TrophyShelfRenderer(state: Artwork) = Illustration(state) {
    val gold = rgb(0xffca56)
    val t = state.pose.part
    tile(2,82,96,13,p.wood.dark(.24f),2); line(4,91,96,91,Ice,2f)
    for (i in 0..2) {
        val x = 14+20*i
        val c = listOf(p.trim,gold,p.accent)[i]
        move(0,if (i==1) -17*t else 0f) {
            tile(x-7,71,14,10,p.shade,2); rect(x-3,74,6,4,c,1)
            rect(x-1,55,2,16,c)
            arc(x-9,32,18,20,0f,180f,c,1.4f)
            poly(c,x-7,25,x+7,25,x+4,52,x,61,x-4,52)
            rect(x-7,24,14,4,c.light(.58f),1); line(x-4,29,x-2,47,c.light(.65f),1.5f)
            if (i==1) { bloom(x,30,17,gold.a(.47f)); filament(x+6,25,1,p.trim) }
        }
    }
}
