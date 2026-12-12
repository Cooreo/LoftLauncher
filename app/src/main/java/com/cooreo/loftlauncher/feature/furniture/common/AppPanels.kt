package com.cooreo.loftlauncher.feature.furniture.common

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.data.AppCatalog
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*

@Composable
fun AppIcon(entry: AppEntry, catalog: AppCatalog, modifier: Modifier = Modifier) {
    val icon = catalog.icons[entry.id]
    if (icon != null) Image(icon, null, modifier)
    else Box(modifier.clip(RoundedCornerShape(24)).background(Ice), contentAlignment = Alignment.Center) {
        Text(entry.label.take(1), color = Color.Black, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppTile(
    entry: AppEntry, catalog: AppCatalog, modifier: Modifier = Modifier,
    asRow: Boolean = false, selected: Boolean = false, longPress: (() -> Unit)? = null, open: () -> Unit,
) {
    val target = modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
        .background(if (selected) Ice.a(.24f) else Color.Transparent)
        .combinedClickable(role = Role.Button, onLongClick = longPress, onClick = open)
    if (asRow) {
        Row(target.padding(9.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AppIcon(entry, catalog, Modifier.size(42.dp))
            Text(entry.label, fontSize = 16.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        Column(target.padding(horizontal = 2.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AppIcon(entry, catalog, Modifier.size(48.dp))
            Spacer(Modifier.height(5.dp))
            Text(entry.label, color = Color.White, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.Center,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun ColumnScope.AppGrid(entries: List<AppEntry>, catalog: AppCatalog, selected: Set<String> = emptySet(), pick: (AppEntry) -> Unit) {
    if (!catalog.loaded) Caption("Warming up apps…")
    else if (entries.isEmpty()) Caption("No apps here yet.")
    else LazyVerticalGrid(GridCells.Adaptive(72.dp), Modifier.weight(1f, fill = false)) {
        items(entries, key = AppEntry::id) { entry ->
            AppTile(entry, catalog, selected = entry.id in selected) { pick(entry) }
        }
    }
}

class PanelScope(
    val item: Furniture,
    val room: Room,
    val app: LoftApplication,
    val config: LoftConfig,
    val catalog: AppCatalog,
    val close: () -> Unit,
) {
    fun change(edit: (Furniture) -> Furniture) = app.save { it.changeRoom(room.id) { r -> r.change(item.id, edit) } }

    @Composable
    fun Apps(note: String = "", controls: @Composable ColumnScope.() -> Unit = {}) {
        val entries = remember(config.rooms, item, catalog) {
            val assignments = Assignments(config.rooms)
            catalog.entries.filter { assignments.contains(item, it) }
        }
        var choosing by remember(item.id) { mutableStateOf(false) }
        if (choosing) {
            AssignApps(entries) { choosing = false }
        } else FloatingPanel(item.kind.title, close) {
            if (note.isNotEmpty()) Caption(note)
            controls()
            if (item.kind != FurnitureKind.TRASH_CAN) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Caption(if (item.apps == null) "Automatic · ${entries.size} apps" else "Custom · ${entries.size} apps", Modifier.weight(1f))
                    Pill("Choose apps") { choosing = true }
                }
            }
            AppGrid(entries, catalog) { app.open(it); close() }
        }
    }

    @Composable
    private fun AssignApps(current: List<AppEntry>, done: () -> Unit) {
        var selected by remember { mutableStateOf(current.map(AppEntry::id).toSet()) }
        var query by remember { mutableStateOf("") }
        FloatingPanel("Choose apps", done) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search apps") })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Pill("Automatic") { change { it.copy(apps = null) }; done() }
                Pill("Save · ${selected.size}", selected = true) { change { it.copy(apps = selected.toList()) }; done() }
            }
            AppGrid(catalog.entries.filter { it.label.contains(query, true) }, catalog, selected) {
                selected = if (it.id in selected) selected - it.id else selected + it.id
            }
        }
    }
}
