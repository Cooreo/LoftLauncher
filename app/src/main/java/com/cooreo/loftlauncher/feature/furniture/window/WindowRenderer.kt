package com.cooreo.loftlauncher.feature.furniture.window

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.core.system.*
import kotlin.math.roundToInt

@Composable
internal fun WindowRenderer(state: Artwork) {
    val weather = LocalWeather.current
    val day = weather?.daylight ?: (LocalHour.current in 6..19 && !state.ink.night)
    val sky = weather?.sky ?: Sky.SUN
    val glaze = weather?.glaze ?: Glaze.CLEAR
    val time = cycle(state.active && (glaze == Glaze.SHIMMER || sky in listOf(Sky.RAIN, Sky.STORM, Sky.SNOW)), 5300)
    val backdrop = if (weather != null && state.active) rememberScene() else null
    Box(Modifier.fillMaxSize()) {
        Illustration(state, if (backdrop == null) Modifier else Modifier.recordScene(backdrop)) {
            val t = time.value
            val ajar = state.pose.part
            val horizon = if (day) rgb(0xffd9ac) else rgb(0x766697)
            val upper = when {
                !day -> rgb(0x17264e)
                sky == Sky.SUN -> rgb(0x69bfea)
                else -> rgb(0x8c9cb1)
            }
            if (day) poly(p.glow.a(.13f),9,88,93,86,167,168,63,168)
            tile(4,1,92,94,p.wood.dark(.27f),3); rect(7,3,86,89,p.trim,1)
            grad(10,5,80,84,upper,horizon)
            d.clipRect(10f,5f,90f,89f) {
                if (!day) {
                    repeat(26) { i -> dot(13+i*19%78,8+i*13%47,.55f,p.trim.a(.86f)) }
                    bloom(66,24,16,Ice.a(.42f)); dot(66,24,8,p.trim); dot(70,21,7,upper.light(.08f))
                } else if (sky == Sky.SUN) {
                    bloom(68,25,25,p.glow); filament(68,25,6,rgb(0xffdc79))
                }
                if (day || sky != Sky.SUN) {
                    repeat(if (sky == Sky.SUN) 2 else 6) { i ->
                        move(6+i*37%72,19+i*19%31) {
                            val cloud = if (sky == Sky.SUN) Color.White.a(.71f) else upper.light(.3f).a(.83f)
                            oval(2,5,31,6,cloud); oval(9,0,12,9,cloud); oval(17,3,12,6,cloud)
                        }
                    }
                }
                val foothill = if (day) rgb(0x789687) else rgb(0x33485c)
                poly(foothill.light(.1f),8,47,29,37,56,57,74,41,95,53,96,87,7,87)
                poly(foothill.dark(),8,58,27,46,55,64,83,51,95,61,95,90,8,90)
                for (i in 0..8) {
                    val x = 9+i*11; val y = 62+i*19%16
                    rect(x,y,11,24,if (i%2==0) foothill.dark(.38f) else foothill.dark(.2f))
                    poly(p.shade, x-1,y,x+6,y-5,x+12,y)
                    repeat(3) { j -> rect(x+2,y+2+j*5,3,3,if (day) upper else p.glow) }
                }
                if (sky == Sky.FOG) rect(10,5,80,85,Color.White.a(.42f))
                if (sky == Sky.RAIN || sky == Sky.STORM || sky == Sky.SNOW) {
                    repeat(46) { i ->
                        val x = 10+i*47%81
                        val y = (i*19+t*180)%90
                        if (sky == Sky.SNOW) dot(x,y,1,Color.White) else line(x,y,x-2,y+6,Ice.a(.56f),.8f)
                    }
                }
                when (glaze) {
                    Glaze.ICE -> {
                        grad(10,5,80,84,Ice.a(.1f),Color.White.a(.59f))
                        repeat(12) { i ->
                            val x = 11+(i*7)%80
                            val height = 6+(i*11)%22
                            poly(Color.White.a(.7f),x-6,89,x,89-height,x+5,89)
                            line(x,89-height,x,89,Ice,.8f)
                            repeat(3) { j -> line(x,88-height/2+j*3,x+3,84-height/2+j*3,Color.White,.7f) }
                        }
                    }
                    Glaze.CONDENSATION -> {
                        grad(10,5,80,84,Color.White.a(.09f),Color.White.a(.44f))
                        repeat(42) { i ->
                            val x = 11+(i*17)%80; val y = 8+i*37%80
                            oval(x,y,1.7f,2.3f,upper.a(.33f)); dot(x+.6f,y,.55f,Color.White.a(.8f))
                        }
                    }
                    Glaze.SHIMMER -> move(-60+155*t,0) { poly(Color.White.a(.26f),30,0,45,0,10,100,-5,100) }
                    Glaze.CLEAR -> Unit
                }
                poly(Color.White.a(.12f),22,5,34,5,12,71,4,71)
                rect(10,43,80,3,p.trim); rect(48,4,4,86,p.trim)
                if (ajar > 0f) {
                    rect(48-39*ajar,5,39*ajar,84,Color.White.a(.1f)); rect(48-39*ajar,5,4,84,p.trim)
                }
            }
            tile(0,90,100,6,p.trim,2); rect(3,96,94,2,p.wood.dark(),1)
            plant(81,89,1.15f)
        }
        if (weather != null && backdrop != null) CompositionLocalProvider(LocalScene provides backdrop) {
            Glass(Modifier.align(Alignment.TopEnd).padding(5.dp), radius = 20.dp, opacity = .67f) {
                Text("${weather.temperature.roundToInt()}°C", color = Color.White, maxLines = 1, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
        }
    }
}
