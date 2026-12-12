package com.cooreo.loftlauncher.feature.furniture.tv

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.core.designsystem.Pill
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope

@Composable
internal fun PanelScope.TvPanel() = Apps("Choose a display for your video apps.") {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Pill("CRT", item.crt) { change { it.copy(crt = true) } }
        Pill("OLED", !item.crt) { change { it.copy(crt = false) } }
    }
}
