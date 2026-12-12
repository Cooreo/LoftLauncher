package com.cooreo.loftlauncher.feature.furniture.clock

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import androidx.compose.runtime.produceState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import java.time.LocalTime
import kotlinx.coroutines.delay

@Composable
internal fun ClockRenderer(state: Artwork) {
    val owner = LocalLifecycleOwner.current
    val time = produceState(LocalTime.now(), state.active, owner) {
        if (state.active) owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = LocalTime.now()
                delay(1000L - System.currentTimeMillis()%1000L)
            }
        }
    }
    Illustration(state) {
        val now = time.value
        dot(51,53,46,p.shade.a(.32f)); dot(50,50,47,p.wood.dark()); dot(50,50,43,p.trim)
        ring(50,50,44,p.glow,2.4f); ring(50,50,41,p.wood.a(.52f),1f)
        repeat(60) { i -> rotateAt(i*6f,50,50) {
            line(50,13,50,if (i%5==0) 19 else 15,p.shade,if (i%5==0) 2.9f else 1f)
        } }
        rotateAt((now.hour%12)*30f+now.minute*.5f,50,50) { line(50,52,50,29,p.shade,5f) }
        rotateAt(now.minute*6f+now.second*.1f,50,50) { line(50,53,50,20,p.shade,3.1f) }
        rotateAt(now.second*6f+state.pose.progress*360,50,50) { line(50,59,50,16,rgb(0xcc5944),1.4f) }
        knob(50,50,3.4f); arc(10,10,80,80,198f,86f,Color.White.a(.54f),2.2f)
    }
}
