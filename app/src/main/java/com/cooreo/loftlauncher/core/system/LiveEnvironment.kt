package com.cooreo.loftlauncher.core.system

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.cooreo.loftlauncher.core.model.LoftConfig
import java.time.LocalTime
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.catch

val LocalPhone = compositionLocalOf { PhoneState.IDLE }
val LocalWeather = compositionLocalOf<Weather?> { null }
val LocalHour = compositionLocalOf { LocalTime.now().hour }

@Composable
fun LiveEnvironment(config: LoftConfig, content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val phone by produceState(PhoneState.IDLE, config.calls, owner) {
        value = PhoneState.IDLE
        if (config.calls) owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            phoneStates(context).catch { emit(PhoneState.IDLE) }.collect { value = it }
        }
    }
    val weather by produceState<Weather?>(null, config.place, owner) {
        value = null
        val place = config.place ?: return@produceState
        var next = 0L
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                delay((next - System.currentTimeMillis()).coerceIn(0L, 1_800_000L))
                value = try { OpenMeteo.current(place) } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    null
                }
                next = System.currentTimeMillis() + if (value == null) 300_000L else 1_800_000L
            }
        }
    }
    val hour by produceState(LocalTime.now().hour, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                value = LocalTime.now().hour
                delay(60_000L - System.currentTimeMillis() % 60_000L)
            }
        }
    }
    CompositionLocalProvider(LocalPhone provides phone, LocalWeather provides weather, LocalHour provides hour, content = content)
}
