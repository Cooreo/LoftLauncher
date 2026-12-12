package com.cooreo.loftlauncher.feature.furniture.tv

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*

@Composable
internal fun TvRenderer(state: Artwork) = Illustration(state) {
    val crt = state.item.crt
    val power = state.pose.part
    val charcoal = rgb(0x252635)
    val r = if (crt) 9 else 2
    oval(6,90,90,8,p.shade.a(.38f))
    line(23,78,16,94,charcoal,4f); line(78,78,85,94,charcoal,4f)
    tile(1,4,98,84,if (crt) p.wood.dark(.34f) else charcoal,r)
    tile(3,5,94,79,charcoal,r)
    val bezel = if (crt) 7 else 4
    val screen = rgb(0x0d1426)
    grad(bezel,8,100-bezel*2,73,screen.light(.11f),screen,r)
    if (power > 0f) {
        bloom(50,44,56,Ice.a(power*.48f))
        val h = if (crt) 1.2f + power.phase(.19f,.92f)*68 else 69f
        val w = if (crt) power.phase(0f,.19f)*82f else 90f
        grad(50-w/2,44-h/2,w,h,rgb(0x98eff3).a(power),rgb(0x5756ac).a(power),r)
        if (crt) {
            line(50-w/2,44,50+w/2,44,Color.White.a(1-power),1.4f)
            repeat(22) { i -> line(12,12+i*3,88,12+i*3,screen.a(power*.3f),.55f) }
        }
        if (power > .55f) {
            repeat(4) { i -> poly(p.trim.a(power), 33+i*10,56, 42+i*10,39-i*4, 56+i*10,56) }
            dot(34,31,5,p.glow.a(power))
        }
    }
    poly(Color.White.a(.08f),14,11,50,11,22,76,10,76,10,24)
    poly(Color.White.a(.075f),55,11,60,11,31,76,26,76)
    outline(bezel,8,100-bezel*2,73,Color.Black.a(.68f),r,1.4f)
    filament(89,84,1,if (power > .1f) Ice else Coral)
    line(46,84,54,84,p.trim.a(.6f),1f)
}
