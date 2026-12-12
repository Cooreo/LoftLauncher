package com.cooreo.loftlauncher.feature.furniture.gaming.arcadecabinet

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun ArcadeCabinetRenderer(state: Artwork) = Illustration(state) {
    val t = state.pose.part
    val black = rgb(0x19142b)
    val neon = rgb(0xff68b7)
    oval(1,94,97,6,p.shade.a(.58f))
    tile(8,1,84,94,black,5); tile(3,1,94,14,p.fabric,2)
    rect(9,3,82,9,black,2); line(16,7,34,7,Ice,1f); line(65,7,84,7,Ice,1f)
    for (x in 42..58 step 8) poly(neon,x-3,4,x+3,7,x-3,10)
    tile(13,16,74,36,p.fabric.dark(.5f),3); grad(17,18,66,30,black,rgb(0x5b2e89),3)
    dot(53,28,7,rgb(0xffb378)); line(19,34,81,34,neon,.65f)
    for (i in -3..3) line(50+i*4,34,50+i*10,47,Ice.a(.8f),.65f)
    for (i in 0..3) line(18,35+i*3,82,35+i*3,Ice.a(.66f),.5f)
    if (t>0f) { bloom(50,33,28,neon.a(t*.68f)); move(17*t,-9*t) { poly(Ice,32,41,39,33,46,41,39,38) } }
    poly(p.fabric,10,50,90,50,99,60,0,60); tile(1,59,98,6,neon,2)
    line(26,56,25,50,p.trim,2f); oval(19,47,12,6,neon)
    repeat(3) { i -> oval(54+i*11,55-i%2*2,9,3,if (i==0) Ice else p.glow) }
    tile(18,68,64,22,p.fabric.dark(.52f),2); rect(41,70,18,13,black,2)
    rect(47,72,5,7,neon,1); filament(50,80,1,p.glow)
    if (t>0f && t<.95f) move(0,-15*(1-t)) { oval(46,72,8,6,p.glow) }
    line(10,65,10,92,Ice,1.5f); line(90,65,90,92,Ice,1.5f)
}
