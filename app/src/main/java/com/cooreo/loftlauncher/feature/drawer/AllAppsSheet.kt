package com.cooreo.loftlauncher.feature.drawer

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.data.AppCatalog
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlinx.coroutines.CancellationException
import kotlin.math.abs

/** Always composed and measured. Closed: skip the entire display list, remove semantics and hit targets. */
@Composable
@OptIn(ExperimentalLayoutApi::class)
fun AllAppsSheet(visible: Boolean, app: LoftApplication, config: LoftConfig, catalog: AppCatalog, dismiss: () -> Unit) {
    val options = config.drawer
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val density = LocalDensity.current
    val drawerScene = rememberScene()
    val grid = rememberLazyGridState()
    val latestClose by rememberUpdatedState(dismiss)
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppFilter.ALL) }
    var action by remember { mutableStateOf<AppEntry?>(null) }
    val entries = remember(catalog, config.rooms, options, filter, query) {
        filteredApps(catalog.entries, config.rooms, options, filter, query)
    }
    fun change(edit: (DrawerOptions) -> DrawerOptions) = app.save { it.copy(drawer = edit(it.drawer)) }
    fun open(entry: AppEntry) { app.open(entry); dismiss() }
    fun menu(entry: AppEntry) { focus.clearFocus(); action = entry }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val height = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val motion = remember(height, density) { DrawerMotion(height, density.density, scope) { latestClose() } }
        val nested = remember(motion) { DrawerScroll(motion, grid) }
        val hidden by remember(motion) { derivedStateOf { motion.y >= height } }
        LaunchedEffect(visible, motion) {
            motion.setVisible(visible)
            if (!visible) {
                if (searching) focus.clearFocus()
                action = null
            }
        }
        LaunchedEffect(filter, query, options.sort) { grid.scrollToItem(0) }
        PredictiveBackHandler(enabled = visible && action == null) { gesture ->
            try {
                gesture.collect { motion.back(it.progress) }
                latestClose()
            } catch (cancel: CancellationException) {
                motion.setVisible(true)
                throw cancel
            }
        }
        val input = if (visible) Modifier.pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
            }
        } else Modifier.clearAndSetSemantics { }
        Box(Modifier.fillMaxSize().then(input).drawBehind {
            if (!hidden) drawRect(Color.Black.a(.42f * (1f - motion.y / height)))
        }) {
            Box(Modifier.fillMaxSize().graphicsLayer { translationY = motion.y }
                .drawWithContent { if (!hidden) drawContent() }.recordScene(drawerScene)
                .statusBarsPadding().padding(top = 7.dp)) {
                Glass(Modifier.fillMaxSize(), 36.dp, opacity = .82f) {
                    Column(Modifier.fillMaxSize().navigationBarsPadding().imePadding().padding(top = 10.dp)) {
                        Column(Modifier.fillMaxWidth().dragSheet(motion).padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(Modifier.align(Alignment.CenterHorizontally).size(42.dp,4.dp).background(Color.White.a(.56f),CircleShape))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Headline("All apps", Modifier.weight(1f))
                                Pill(options.sort.title) { change { it.copy(sort = AppSort.entries[(it.sort.ordinal + 1) % AppSort.entries.size]) } }
                                Tool(if (options.grid) Glyph.LIST else Glyph.GRID, "Switch layout") { change { it.copy(grid = !it.grid) } }
                                Tool(Glyph.DOWN, "Dismiss", onClick = dismiss)
                            }
                            BasicTextField(query, { query = it }, singleLine = true, textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                                cursorBrush = SolidColor(Ice), modifier = Modifier.fillMaxWidth().onFocusChanged { searching = it.hasFocus }, decorationBox = { inputField ->
                                    Row(Modifier.background(Color.White.a(.11f), CircleShape).height(46.dp).padding(start = 14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Mark(Glyph.SEARCH, color = Mist)
                                        Box(Modifier.weight(1f)) {
                                            if (query.isBlank()) Text("Search ${catalog.entries.size} apps", color = Mist)
                                            inputField()
                                        }
                                        if (query.isNotEmpty()) Tool(Glyph.CLOSE, "Clear search") { query = "" }
                                    }
                                })
                            Filters(filter) { filter = it }
                            Spacer(Modifier.height(1.dp))
                        }
                        val zoom = remember(density, options.scale) { Density(density.density * options.scale / 100f, density.fontScale) }
                        CompositionLocalProvider(LocalDensity provides zoom, LocalOverscrollFactory provides null) {
                            Row(Modifier.weight(1f).padding(start = 10.dp, bottom = 5.dp)) {
                                if (entries.isEmpty()) {
                                    Box(Modifier.fillMaxSize().dragSheet(motion), contentAlignment = Alignment.Center) {
                                        Caption(if (!catalog.loaded) "Warming up apps…" else "No matching apps")
                                    }
                                } else {
                                    LazyVerticalGrid(
                                        if (options.grid) GridCells.Adaptive(73.dp) else GridCells.Fixed(1),
                                        state = grid, modifier = Modifier.weight(1f).fillMaxHeight().nestedScroll(nested),
                                        contentPadding = PaddingValues(bottom = 12.dp),
                                    ) {
                                        items(entries, key = AppEntry::id) { entry ->
                                            AppTile(entry, catalog, asRow = !options.grid, longPress = { menu(entry) }) { open(entry) }
                                        }
                                    }
                                    if (options.sort == AppSort.AZ) AlphabetRail(entries, grid)
                                    else Spacer(Modifier.width(10.dp))
                                }
                            }
                            val pins = options.pinned.mapNotNull(catalog.byId::get)
                            if (pins.isNotEmpty() && !WindowInsets.isImeVisible) {
                                Glass(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp), lens = false, opacity = .6f) {
                                    LazyRow(Modifier.fillMaxWidth().dragSheet(motion), horizontalArrangement = Arrangement.Center) {
                                        items(pins, key = AppEntry::id) { entry ->
                                            AppTile(entry, catalog, Modifier.width(73.dp), longPress = { menu(entry) }) { open(entry) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        val entry = action
        if (visible && entry != null) CompositionLocalProvider(LocalScene provides drawerScene) {
            FloatingPanel(entry.label, { action = null }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AppIcon(entry, catalog, Modifier.size(58.dp))
                    Caption(entry.packageName)
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Pill("Open", true) { action = null; open(entry) }
                    Pill(if (entry.id in options.pinned) "Unpin" else "Pin favorite") {
                        change { it.pin(entry.id) }; action = null
                    }
                    Pill("App info") {
                        runCatching { app.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", entry.packageName, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        action = null
                    }
                }
            }
        }
    }
}

@Composable
private fun Filters(active: AppFilter, select: (AppFilter) -> Unit) {
    val index by animateFloatAsState(active.ordinal.toFloat(), GlassSpring, label = "Filter lens")
    Box(Modifier.horizontalScroll(rememberScrollState()).background(Color.Black.a(.17f), CircleShape)) {
        Box(Modifier.size(86.dp,40.dp).graphicsLayer {
            translationX = index * size.width
            scaleX = 1f + abs(index - active.ordinal).coerceAtMost(1f)*.14f
        }.background(Brush.verticalGradient(listOf(Ice.light(), Ice.dark(.12f))),CircleShape).border(1.dp,Color.White.a(.72f),CircleShape))
        Row {
            AppFilter.entries.forEach { filter ->
                val color by animateColorAsState(if (abs(index - filter.ordinal) < .55f) Color(0xff0b302c) else Color.White, label = "Ink")
                Box(Modifier.size(86.dp,40.dp).clip(CircleShape).clickable { select(filter) }, contentAlignment = Alignment.Center) {
                    Text(filter.title, color = color, maxLines = 1, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.graphicsLayer { scaleX = 1.06f - .06f * abs(index - filter.ordinal).coerceAtMost(1f) })
                }
            }
        }
    }
}
