package com.cooreo.loftlauncher.feature.furniture.clock

import android.content.Intent
import android.provider.AlarmClock
import androidx.compose.runtime.*
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope

@Composable
internal fun PanelScope.ClockPanel() {
    var fallback by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        runCatching { app.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onSuccess { close() }.onFailure { fallback = true }
    }
    if (fallback) Apps("Pick a clock app to see your alarms.")
}
