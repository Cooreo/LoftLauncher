package com.cooreo.loftlauncher.feature.settings

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.Palette

@Composable
internal fun Toggle(title: String, value: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(value, role = Role.Switch, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Medium)
        Switch(checked = value, onCheckedChange = null)
    }
}

@Composable
internal fun <T> Choices(options: List<T>, current: T, title: (T) -> String, choose: (T) -> Unit) {
    LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(options) { choice -> Pill(title(choice), current == choice) { choose(choice) } }
    }
}

@Composable
internal fun PaletteRow(value: Palette, choose: (Palette) -> Unit) {
    LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items(Palette.entries) { palette ->
            val ink = palette.ink()
            val selected = value == palette
            Row(Modifier.clip(CircleShape).background(if (selected) Ice else Color.White.a(.1f))
                .clickable { choose(palette) }.padding(horizontal = 11.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(24.dp).background(Brush.linearGradient(listOf(ink.wall, ink.fabric, ink.accent)), CircleShape)
                    .border(1.dp, Color.White.a(.6f), CircleShape))
                Text(palette.title, color = if (selected) Color.Black else Color.White)
            }
        }
    }
}

@Composable
internal fun HomeRole() {
    val context = LocalContext.current
    Pill("Choose default home", true) {
        runCatching {
            val role = if (Build.VERSION.SDK_INT >= 29) context.getSystemService(RoleManager::class.java) else null
            val intent = if (Build.VERSION.SDK_INT >= 29 && role != null && role.isRoleAvailable(RoleManager.ROLE_HOME) && !role.isRoleHeld(RoleManager.ROLE_HOME)) {
                role.createRequestRoleIntent(RoleManager.ROLE_HOME)
            } else Intent(Settings.ACTION_HOME_SETTINGS)
            context.startActivity(intent)
        }.onFailure { Toast.makeText(context,"Choose Loft in Android’s Default apps settings",Toast.LENGTH_LONG).show() }
    }
}
