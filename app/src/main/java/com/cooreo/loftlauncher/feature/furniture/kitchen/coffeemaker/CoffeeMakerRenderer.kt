package com.cooreo.loftlauncher.feature.furniture.kitchen.coffeemaker

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun CoffeeMakerRenderer(state: Artwork) = Illustration(state) {
    val t = state.pose.part
    val chrome = rgb(0xd4d8ca)
    val espresso = rgb(0x622f21)
    oval(2,88,96,11,p.shade.a(.42f))
    tile(19,4,62,17,espresso,4); repeat(6) { i -> oval(24+i*9,6+i%3*2,7,4,p.wood) }
    tile(7,14,86,78,p.accent,8); rect(15,34,70,48,p.shade,5)
    tile(14,17,72,18,chrome,3); knob(24,26,5.3f,p.accent); knob(75,26,5.3f,p.shade)
    rect(37,21,24,9,p.shade,2); filament(45,26,1,Ice); filament(54,26,1,Ice)
    rect(38,36,24,8,chrome,2); rect(46,43,7,5,chrome.dark(.2f),1)
    if (t>0f) { line(49,47,49,47+18*t,espresso,2.6f); line(50,47,50,47+18*t,p.glow,.8f) }
    tile(10,82,80,9,chrome,3)
    arc(60,61,17,15,260f,212f,p.trim,4f); tile(31,60,33,21,p.trim,5)
    oval(31,56,33,9,chrome); oval(34,58,27,5,espresso.light(.35f*t))
    heart(47,71,p.accent)
    repeat(3) { i -> arc(24+i*12,52-7*t,9,9,108f,135f,Color.White.a(.62f*t),1.2f) }
}
