package com.cooreo.loftlauncher.feature.room

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.core.system.*
import com.cooreo.loftlauncher.feature.settings.*
import com.cooreo.loftlauncher.feature.drawer.AllAppsSheet
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlinx.coroutines.launch

@Composable
fun Launcher(app: LoftApplication, homeEvent: Int) {
    val config by app.config.state.collectAsStateWithLifecycle()
    val state = config
    if (state == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Headline("Loft") }
        return
    }
    LiveEnvironment(state) { Home(app, state, homeEvent) }
}

@Composable
private fun Home(app: LoftApplication, config: LoftConfig, homeEvent: Int) {
    val catalog by app.apps.catalog.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(pageCount = { config.rooms.size })
    val index = pager.currentPage.coerceIn(config.rooms.indices)
    val room = config.rooms[index]
    val hour = LocalHour.current
    val shown = room.atHour(config.schedule,hour)
    var preview by remember { mutableIntStateOf(0) }
    var overlay by remember(homeEvent) { mutableStateOf<Overlay?>(null) }
    var navigate by remember { mutableStateOf<String?>(null) }
    var editing by remember(homeEvent, room.id) { mutableStateOf(false) }
    var selection by remember(homeEvent, room.id) { mutableStateOf<String?>(null) }
    val selected = room.items.find { it.id == selection }
    var portal by remember(homeEvent, room.id) { mutableStateOf<String?>(null) }
    val opening = room.items.find { it.id == portal }
    val progress = remember(homeEvent, room.id) { Animatable(0f) }
    var panel by remember(portal) { mutableStateOf(false) }
    val scene = rememberScene()
    fun closePortal() {
        panel = false
        scope.launch {
            progress.animateTo(0f, tween(240))
            portal = null
        }
    }
    LaunchedEffect(navigate, config.rooms) {
        val target = config.rooms.indexOfFirst { it.id == navigate }
        if (target >= 0) { pager.scrollToPage(target); navigate = null }
    }
    LaunchedEffect(portal) {
        if (opening != null) {
            progress.animateTo(1f, tween(opening.kind.module().duration, easing = LinearEasing))
            panel = true
        }
    }
    BackHandler(enabled = editing || opening != null || overlay != null) {
        if (overlay != null) overlay = null else if (opening != null) closePortal() else editing = false
    }
    val ready = config.onboarded && overlay == null && opening == null && !editing
    Box(Modifier.fillMaxSize()) {
        HorizontalPager(pager, Modifier.fillMaxSize().recordScene(scene).pointerInput(ready) {
            if (ready) {
                var amount = 0f
                detectVerticalDragGestures(onDragStart = { amount = 0f }, onDragEnd = {
                    if (amount < -36.dp.toPx()) overlay = Overlay.APPS
                }) { _, delta -> amount += delta }
            }
        }, userScrollEnabled = ready, key = { config.rooms[it].id }) { page ->
            val current = config.rooms[page].atHour(config.schedule,hour)
            val active = index == page
            RoomPage(current, active, active && editing, if (active && editing) selection else null, if (active) opening else null,
                { progress.value }, { selection = it }, { id, frame ->
                    app.save { it.changeRoom(current.id) { r -> r.change(id) { f -> f.copy(frame = frame) } } }
                }, { if (ready && active) { editing = true; selection = it } },
                { if (ready && active && !pager.isScrollInProgress) portal = it.id })
        }
        if (config.mirror && config.onboarded) {
            WallpaperMirror(app,scene,shown,config.mirrorOverscan,
                !pager.isScrollInProgress && opening == null && !editing && overlay == null)
        }
        CompositionLocalProvider(LocalScene provides scene) {
            if (opening == null) {
                RoomControls(room, config, catalog, pager, editing, selected, { editing = !editing; selection = null }, { overlay = it },
                    { target -> scope.launch { pager.animateScrollToPage(target) } }, app::open)
            } else if (panel) {
                val host = PanelScope(opening, room, app, config, catalog, ::closePortal)
                opening.kind.module().panel.invoke(host)
            }
            RoomMenu(overlay, config, room, selected, { overlay = it }, { navigate = it }, { selection = it }, app::save)
            AllAppsSheet(overlay == Overlay.APPS, app, config, catalog) { overlay = null }
            if (overlay == Overlay.SETTINGS) SettingsScreen(app, config, room, catalog,
                { overlay = null }, { overlay = Overlay.ROOMS }, { preview++ })
            if (!config.onboarded) Welcome(app,config,catalog)
            ChargingHost(config,shown,preview)
        }
    }
}
