package com.cooreo.loftlauncher.feature.furniture.painting

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.core.designsystem.Pill
import com.cooreo.loftlauncher.core.system.rememberPhotoPicker
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope

@Composable
internal fun PanelScope.PaintingPanel() {
    val pick = rememberPhotoPicker { uri -> change { it.copy(photo = uri) } }
    Apps("Choose a gallery image for this frame.") {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Pill("Choose photo", true, onClick = pick)
            if (item.photo != null) Pill("Reset") { change { it.copy(photo = null) } }
        }
    }
}
