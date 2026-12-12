package com.cooreo.loftlauncher.feature.furniture.stickynote

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.core.data.safeWebAddress
import com.cooreo.loftlauncher.core.designsystem.Pill
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope

@Composable
internal fun PanelScope.StickyNotePanel() {
    var text by remember(item.url) { mutableStateOf(item.url) }
    val address = safeWebAddress(text)
    Apps {
        OutlinedTextField(text, { text = it.take(2048) }, Modifier.fillMaxWidth(), singleLine = true,
            label = { Text("Website · https://…") }, isError = text.isNotBlank() && address == null)
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Pill("Save", enabled = text.isBlank() || address != null) {
                change { it.copy(url = address.orEmpty()) }
            }
            Pill("Visit site", true, enabled = address != null) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(address ?: return@Pill)).addCategory(Intent.CATEGORY_BROWSABLE)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { app.startActivity(intent) }.onSuccess { close() }
                    .onFailure { Toast.makeText(app, "No browser found", Toast.LENGTH_SHORT).show() }
            }
        }
    }
}
