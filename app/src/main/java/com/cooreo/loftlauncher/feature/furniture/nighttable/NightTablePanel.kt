package com.cooreo.loftlauncher.feature.furniture.nighttable

import androidx.compose.runtime.Composable
import com.cooreo.loftlauncher.core.system.CallOptIn
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope

@Composable
internal fun PanelScope.NightTablePanel() = Apps {
    CallOptIn(config.calls) { enabled -> app.save { it.copy(calls = enabled) } }
}
