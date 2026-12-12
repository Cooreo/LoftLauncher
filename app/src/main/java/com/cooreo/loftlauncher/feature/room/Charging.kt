package com.cooreo.loftlauncher.feature.room

import android.content.*
import android.os.BatteryManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlin.math.*

/** Observe only for the lifetime of the HOME composition. A battery percentage tick is not a new plug event. */
@Composable
fun ChargingHost(config: LoftConfig, room: Room, preview: Int) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var event by remember { mutableIntStateOf(0) }
    var pending by remember { mutableStateOf(false) }
    var percent by remember { mutableIntStateOf(0) }
    val enabled by rememberUpdatedState(config.chargingEnabled && config.onboarded)
    LifecycleResumeEffect(lifecycle) {
        if (pending && enabled) event++
        pending = false
        onPauseOrDispose { }
    }
    DisposableEffect(context, lifecycle) {
        val observer = object : BroadcastReceiver() {
            private var plugged = false
            override fun onReceive(context: Context, intent: Intent) {
                val previous = plugged
                if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    percent = (intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / scale).coerceIn(0, 100)
                    plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
                }
                if (!plugged) pending = false
                if (enabled && plugged && (!previous || intent.action == Intent.ACTION_SCREEN_ON)) {
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) event++ else pending = true
                }
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED).apply { addAction(Intent.ACTION_SCREEN_ON) }
        ContextCompat.registerReceiver(context, observer, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(observer) }
    }
    val progress = remember { Animatable(1f) }
    val showing by remember { derivedStateOf { progress.value < 1f } }
    LaunchedEffect(event, preview) {
        if (event == 0 && preview == 0) return@LaunchedEffect
        if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f,tween(3600, easing = LinearEasing))
    }
    if (!showing) return
    val ink = remember(room.palette) { room.palette.ink() }
    Box(Modifier.fillMaxSize().graphicsLayer {
        alpha = min(progress.value*7f, (1-progress.value)*5f).coerceIn(0f,1f)
    }.background(Color.Black.a(.58f)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1f)) {
            val t = progress.value
            art(ink, 400f, 400f) {
                bloom(200,200,185,p.glow.a(.31f))
                when (config.charging) {
                    ChargingEffect.MATCH -> when (room.style) {
                        Architecture.VOXEL -> redstone(t)
                        Architecture.GEOMETRY -> plasma(t, room.neon.colors().key)
                        Architecture.GIRLY, Architecture.TEEN -> ribbons(t, p.accent)
                        Architecture.KIDS -> orbit(t, p.glow)
                        Architecture.COZY -> orb(t,percent,p.glow)
                    }
                    ChargingEffect.ORB -> orb(t,percent,Ice)
                    ChargingEffect.AURORA -> ribbons(t,rgb(0x85ffd4))
                    ChargingEffect.PLASMA -> plasma(t,rgb(0x8fc5ff))
                    ChargingEffect.ORBIT -> orbit(t,rgb(0xceafff))
                    ChargingEffect.VOXEL -> redstone(t)
                }
            }
        }
        Glass(radius = 46.dp) {
            Column(Modifier.padding(horizontal = 27.dp, vertical = 17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$percent%", fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
                Caption("Charging")
            }
        }
    }
}

private fun Art.orb(t: Float, percent: Int, c: Color) {
    bloom(200,200,158,c.a(.6f)); ring(200,200,122,c,.95f); ring(200,200,126,c.a(.6f),3f)
    val path = Path()
    for (i in -120..120 step 2) {
        val r=sqrt((120*120-i*i).toFloat())
        val top=(120-percent*2.4f + wave(i*.006f+t*3)*8).coerceIn(-r,r)
        if (i == -120) path.moveTo(80f,200f) else path.lineTo(i+200f,200+top)
    }
    for (i in 120 downTo -120 step 2) path.lineTo(i+200f,200+sqrt((120*120-i*i).toFloat()))
    path.close(); d.drawPath(path, Brush.verticalGradient(listOf(c.light().a(.62f),c.a(.25f)),75f,320f))
    arc(86,86,228,228,205f,64f,Color.White.a(.76f),3.6f)
    repeat(14) { i -> dot(122+(i*89)%159,281-(i*39+t*210)%174,2+i%4,Color.White.a(.52f)) }
}

private fun Art.ribbons(t: Float, color: Color) {
    for (i in 0..12) {
        val c = lerp(color,rgb(0x9b7cff),i/12f)
        val path = Path().apply {
            moveTo(-8f,224f+i*5)
            cubicTo(89f,50+wave(t+i*.02f)*112,264f,386+wave(t*2+i*.04f)*122,410f,103+i*9f)
        }
        d.drawPath(path,c.a(.33f),style = androidx.compose.ui.graphics.drawscope.Stroke(10f))
        d.drawPath(path,c,style = androidx.compose.ui.graphics.drawscope.Stroke(1.35f))
    }
}

private fun Art.plasma(t: Float, c: Color) {
    for (i in 0..2) rotateAt(355*t+i*12,200,200) {
        val path = Path()
        for (j in 0..180) {
            val angle=j*PI/90
            val r=119+wave(i*.2f+t*5+j/18f)*14 + wave(t*12+j/4.5f)*7
            val x=200+r*cos(angle).toFloat(); val y=200+r*sin(angle).toFloat()
            if (j==0) path.moveTo(x,y) else path.lineTo(x,y)
        }
        d.drawPath(path,c.a(.21f),style = androidx.compose.ui.graphics.drawscope.Stroke(12f))
        d.drawPath(path,c,style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
    }
}

private fun Art.orbit(t: Float, c: Color) {
    repeat(4) { i -> rotateAt(45*i+t*65,200,200) {
        val a=t*PI*3+i*PI/2
        arc(38,126,324,148,0f,360f,c.a(.84f),1.6f)
        filament((200+162*cos(a)).toInt(),(200+74*sin(a)).toInt(),7,c)
    } }
    repeat(42) { i -> dot(i*131%393,i*71%387,1+i%3,c.a(.6f+.38f*wave(t*4+i*.2f))) }
}

private fun Art.redstone(t: Float) {
    val c=rgb(0xff3948)
    for (i in 0..23) {
        val x = (200+round(cos(i*PI/12)*6)*22).toInt()
        val y = (200+round(sin(i*PI/12)*6)*22).toInt()
        val intensity=.54f+.42f*wave(i/8f-t*4)
        rect(x-10,y-10,20,20,c.dark()); rect(x-8,y-8,14,12,c.light(intensity*.6f)); bloom(x,y,28,c.a(intensity))
    }
}
