package com.cooreo.loftlauncher.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.data.AppCatalog
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.core.system.*
import com.cooreo.loftlauncher.feature.furniture.common.AppIcon
import com.cooreo.loftlauncher.feature.furniture.window.WeatherLocation
import com.cooreo.loftlauncher.feature.room.*
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class Category(val title: String) {
    UPDATE("Updates"), ROOM("Room"), TIME("Time of day"), DRAWER("Apps"), POWER("Charging"),
    DEVICE("System"), BACKUP("Backup"), NEWS("What’s new")
}
private enum class Dialog { PLACE, MIRROR, RESTORE }

@Composable
fun SettingsScreen(
    app: LoftApplication, config: LoftConfig, room: Room, catalog: AppCatalog,
    close: () -> Unit, manageRooms: () -> Unit, preview: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val state = rememberLazyListState()
    val backups = rememberBackupActions(app)
    val updater = remember(app,config.alpha) { UpdateState(app,scope) }
    val collapsed = remember { mutableStateMapOf<Category,Boolean>() }
    var dialog by remember { mutableStateOf<Dialog?>(null) }
    val hour = LocalHour.current
    fun edit(change: (Room) -> Room) = app.save { it.changeRoom(room.id,change) }
    FloatingPanel("Settings", close) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            items(Category.entries) { section ->
                Pill(section.title, state.firstVisibleItemIndex == section.ordinal) {
                    collapsed[section] = false
                    scope.launch { state.animateScrollToItem(section.ordinal) }
                }
            }
        }
        LazyColumn(Modifier.weight(1f), state, verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)) {
            items(Category.entries, key = { it.name }) { section ->
                val expanded = collapsed[section] != true
                Glass(Modifier.fillMaxWidth(), lens = false, opacity = .55f, radius = 22.dp) {
                    Column(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().clickable { collapsed[section] = expanded }.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(section.title, Modifier.weight(1f), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Mark(if (expanded) Glyph.UP else Glyph.DOWN)
                        }
                        AnimatedVisibility(expanded) {
                            Column(Modifier.padding(start = 16.dp,end = 16.dp,bottom = 17.dp),
                                verticalArrangement = Arrangement.spacedBy(13.dp)) {
                                when (section) {
                                    Category.UPDATE -> UpdateCard(updater,config.alpha) { on -> app.save { it.copy(alpha = on) } }
                                    Category.ROOM -> Appearance(room,config.schedule,hour,::edit,manageRooms)
                                    Category.TIME -> Scheduler(config.schedule) { change -> app.save { it.copy(schedule = change(it.schedule)) } }
                                    Category.DRAWER -> DrawerOptionsCard(config.drawer,catalog) { change -> app.save { it.copy(drawer = change(it.drawer)) } }
                                    Category.POWER -> {
                                        Toggle("Animate on charge",config.chargingEnabled) { on -> app.save { it.copy(chargingEnabled = on) } }
                                        Caption("When you plug in or wake your screen while charging.")
                                        Choices(ChargingEffect.entries,config.charging,ChargingEffect::title) { effect -> app.save { it.copy(charging = effect) } }
                                        Pill("Play preview",true,onClick = preview)
                                    }
                                    Category.DEVICE -> {
                                        HomeRole()
                                        HorizontalDivider(color = Color.White.a(.14f))
                                        Toggle("Home wallpaper mirror", config.mirror) { on ->
                                            if (on) dialog = Dialog.MIRROR else app.save { it.copy(mirror = false) }
                                        }
                                        if (config.mirror) Overscan(config.mirrorOverscan) { n -> app.save { it.copy(mirrorOverscan = n) } }
                                        HorizontalDivider(color = Color.White.a(.14f))
                                        CallOptIn(config.calls) { on -> app.save { it.copy(calls = on) } }
                                        Pill(if (config.place == null) "Set weather location" else "Change weather location") { dialog = Dialog.PLACE }
                                    }
                                    Category.BACKUP -> {
                                        Caption("JSON includes the layout, app shortcuts, coordinates and photo references. Keep it private. Photos and apps aren’t copied.")
                                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                            Pill("Export JSON",true,onClick = backups.export)
                                            Pill("Restore") { dialog = Dialog.RESTORE }
                                        }
                                    }
                                    Category.NEWS -> {
                                        Text("1.0   /   Welcome to Loft",color = Ice, fontWeight = FontWeight.SemiBold)
                                        Caption("Four furnished rooms, 23 interactive objects, six interiors and ten color palettes. Hold any object to rearrange it.")
                                        Caption("Swipe up for All apps. Pin favorites, sort recent launches or slide along the alphabet to jump.")
                                        Caption("Opt into a weather window, call-state phone, charging lights or a matching Home wallpaper.")
                                        Pill("Replay welcome tour") { app.save { it.copy(onboarded = false) }; close() }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    val hide = { dialog = null }
    when (dialog) {
        Dialog.PLACE -> WeatherLocation(config.place, hide) { loc -> app.save { it.copy(place = loc) } }
        Dialog.MIRROR -> FloatingPanel("Mirror this home?", hide) {
            Caption("Replaces the system Home wallpaper with a still of each settled room. Android may show this art outside Loft. No lock-screen wallpaper is requested. Turning this off won’t restore your previous picture.")
            Pill("Enable mirroring",true) { app.save { it.copy(mirror = true) }; hide() }
        }
        Dialog.RESTORE -> FloatingPanel("Replace your layout?", hide) {
            Caption("A valid backup replaces rooms, favorites and preferences. Weather location, call state, wallpaper access and update channel stay as set on this device.")
            Pill("Choose JSON file",true) { hide(); backups.restore() }
        }
        null -> Unit
    }
}

@Composable
private fun Appearance(room: Room, schedule: Schedule, hour: Int, edit: ((Room) -> Room) -> Unit, manage: () -> Unit) {
    val shown = room.atHour(schedule,hour)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        RoomPreview(shown,Modifier.size(100.dp,172.dp))
        Column(Modifier.weight(1f),verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(room.name, color = Ice, fontWeight = FontWeight.Bold)
            Caption("${shown.style.title}\n${shown.palette.title}")
            Pill("Rooms",onClick = manage)
        }
    }
    Choices(Architecture.entries,room.style,Architecture::title) { style -> edit { it.copy(style = style) } }
    if (room.style == Architecture.GEOMETRY) Choices(NeonTheme.entries,room.neon,NeonTheme::title) { theme -> edit { it.copy(neon = theme) } }
    if (room.style == Architecture.TEEN) {
        val pick = rememberPhotoPicker { uri -> edit { it.copy(posters = (it.posters + uri).takeLast(3)) } }
        Caption("Gallery · ${room.posters.size} of 3 photos. Adding a fourth replaces the oldest.")
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Pill("Add poster",onClick = pick)
            if (room.posters.isNotEmpty()) Pill("Clear") { edit { it.copy(posters = emptyList()) } }
        }
    }
    Caption(if (schedule.enabled) "Manual palette · overridden by time of day" else "Color palette")
    PaletteRow(room.palette) { palette -> edit { it.copy(palette = palette) } }
}

@Composable
private fun Scheduler(schedule: Schedule, edit: ((Schedule) -> Schedule) -> Unit) {
    Toggle("Use a daily palette",schedule.enabled) { on -> edit { it.copy(enabled = on) } }
    if (schedule.enabled) {
        Caption("6 AM   /   Morning"); PaletteRow(schedule.morning) { p -> edit { it.copy(morning = p) } }
        Caption("3 PM   /   Afternoon"); PaletteRow(schedule.afternoon) { p -> edit { it.copy(afternoon = p) } }
        Caption("9 PM   /   Night"); PaletteRow(schedule.night) { p -> edit { it.copy(night = p) } }
    } else Caption("Choose different colors for all rooms at 6 AM, 3 PM and 9 PM local time.")
}

@Composable
private fun DrawerOptionsCard(options: DrawerOptions, catalog: AppCatalog, edit: ((DrawerOptions) -> DrawerOptions) -> Unit) {
    var scale by remember(options.scale) { mutableFloatStateOf(options.scale.toFloat()) }
    Caption("Drawer scale · ${scale.roundToInt()}%")
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(10.dp,Alignment.CenterHorizontally)) {
        catalog.entries.take(3).forEach { AppIcon(it,catalog,Modifier.size((48*scale/100).dp)) }
    }
    Slider(scale, { scale = it }, valueRange = 75f..140f, steps = 12, onValueChangeFinished = {
        val value=scale.roundToInt(); edit { it.copy(scale = value) }
    })
    Choices(listOf(true,false),options.grid,{ if (it) "Grid" else "List" }) { grid -> edit { it.copy(grid = grid) } }
    Choices(AppSort.entries,options.sort,AppSort::title) { sort -> edit { it.copy(sort = sort) } }
    if (options.recent.isNotEmpty()) Pill("Clear recent launches") { edit { it.copy(recent = emptyList()) } }
}

@Composable
private fun Overscan(value: Int, set: (Int) -> Unit) {
    var n by remember(value) { mutableFloatStateOf(value.toFloat()) }
    val auto = remember { ((systemZoom()-1f)*100).roundToInt() }
    Caption("System zoom correction · " + if (n<0) "Auto ($auto%)" else "${n.roundToInt()}%")
    Slider(n, { n = it }, valueRange = -1f..20f,steps = 20,onValueChangeFinished = { set(n.roundToInt()) })
    Caption("Adjust only if your device crops the edges of Home wallpaper.")
}
