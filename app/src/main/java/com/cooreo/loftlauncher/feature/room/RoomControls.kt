package com.cooreo.loftlauncher.feature.room

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.core.data.AppCatalog
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import kotlin.math.abs

internal enum class Overlay { ROOMS, NEW_ROOM, RENAME, DELETE_ROOM, ADD, SWAP, REMOVE, SETTINGS, APPS }

@Composable
internal fun RoomControls(
    room: Room, config: LoftConfig, catalog: AppCatalog, pager: PagerState, editing: Boolean, selected: Furniture?,
    edit: () -> Unit, menu: (Overlay) -> Unit, go: (Int) -> Unit, launch: (AppEntry) -> Unit,
) {
    Box(Modifier.fillMaxSize().systemBarsPadding().displayCutoutPadding().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Glass { Tool(if (editing) Glyph.CHECK else Glyph.EDIT, if (editing) "Finish" else "Edit room", onClick = edit) }
            Glass(Modifier.weight(1f).padding(horizontal = 12.dp).widthIn(max = 290.dp), radius = 32.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Tool(Glyph.LEFT, "Previous room") { go((pager.currentPage + config.rooms.size - 1) % config.rooms.size) }
                    Column(Modifier.weight(1f).clickable { menu(Overlay.ROOMS) }.padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        AnimatedContent(room.name, transitionSpec = {
                            (fadeIn() + scaleIn(initialScale = .87f)) togetherWith fadeOut()
                        }, label = "Room title") { name ->
                            Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.graphicsLayer {
                                    val offset = pager.currentPageOffsetFraction
                                    scaleX = 1 - abs(offset)*.12f; translationX = -offset * size.width * .28f
                                })
                        }
                        Box(Modifier.width((config.rooms.size * 9 + 5).dp).height(5.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(config.rooms.size) { Box(Modifier.size(5.dp).background(Color.White.a(.36f), CircleShape)) }
                            }
                            val index by animateFloatAsState(pager.currentPage.toFloat(), GlassSpring, label = "Lens")
                            Box(Modifier.size(10.dp, 5.dp).graphicsLayer {
                                translationX = (index*9f - 2.5f).dp.toPx()
                                scaleX = 1f + abs(pager.currentPageOffsetFraction)*.65f
                            }.background(Ice, CircleShape))
                        }
                    }
                    Tool(Glyph.RIGHT, "Next room") { go((pager.currentPage + 1) % config.rooms.size) }
                }
            }
            Glass { Tool(Glyph.GEAR, "Settings") { menu(Overlay.SETTINGS) } }
        }
        Glass(Modifier.align(Alignment.BottomCenter), radius = 34.dp) {
            if (editing) Row(Modifier.horizontalScroll(rememberScrollState()).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill("+ Add", true, enabled = room.items.size < LoftConfig.MAX_ITEMS) { menu(Overlay.ADD) }
                if (selected == null) {
                    Pill("Rooms") { menu(Overlay.ROOMS) }
                } else {
                    Pill("Swap") { menu(Overlay.SWAP) }
                    Pill("Remove", danger = true) { menu(Overlay.REMOVE) }
                }
                Pill("Done", onClick = edit)
            } else Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                val favorites = config.drawer.pinned.mapNotNull(catalog.byId::get).take(3)
                favorites.forEach { entry ->
                    AppIcon(entry, catalog, Modifier.size(44.dp).clip(CircleShape).semantics { contentDescription = entry.label }
                        .clickable { launch(entry) }.padding(4.dp))
                }
                Row(Modifier.clip(CircleShape).clickable { menu(Overlay.APPS) }.padding(horizontal = 10.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Mark(Glyph.GRID); Text("All apps", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
internal fun RoomMenu(
    overlay: Overlay?, config: LoftConfig, room: Room, selected: Furniture?,
    show: (Overlay?) -> Unit, navigate: (String) -> Unit, select: (String?) -> Unit,
    update: ((LoftConfig) -> LoftConfig) -> Unit,
) {
    val close = { show(null) }
    when (overlay) {
        Overlay.ROOMS -> FloatingPanel("Rooms", close) {
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(config.rooms, key = Room::id) { page ->
                    Row(Modifier.fillMaxWidth().clickable { navigate(page.id); close() }.padding(vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(32.dp).background(page.palette.ink().wall, CircleShape))
                        Column(Modifier.weight(1f)) {
                            Text(page.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Caption("${page.style.title} · ${page.items.size} objects")
                        }
                        if (page.id == room.id) Mark(Glyph.CHECK, color = Ice)
                    }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Pill("+ New", true, enabled = config.rooms.size < LoftConfig.MAX_ROOMS) { show(Overlay.NEW_ROOM) }
                Pill("Rename") { show(Overlay.RENAME) }
                Pill("Remove", danger = true, enabled = config.rooms.size > 1) { show(Overlay.DELETE_ROOM) }
            }
        }
        Overlay.NEW_ROOM, Overlay.RENAME -> {
            val new = overlay == Overlay.NEW_ROOM
            var name by remember { mutableStateOf(if (new) "" else room.name) }
            FloatingPanel(if (new) "New room" else "Rename room", close) {
                OutlinedTextField(name, { name = it.take(32) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Room name") })
                Pill(if (new) "Create room" else "Save", true, enabled = name.isNotBlank()) {
                    val label = name.trim()
                    if (new) {
                        val page = Room.create(label)
                        update { it.copy(rooms = it.rooms + page) }
                        navigate(page.id)
                    } else update { it.changeRoom(room.id) { r -> r.copy(name = label) } }
                    close()
                }
            }
        }
        Overlay.DELETE_ROOM -> Confirm("Remove ${room.name}?", "Its furniture and layout will be removed. Installed apps are not affected.", close) {
            update { it.copy(rooms = it.rooms.filterNot { r -> r.id == room.id }) }
            select(null)
        }
        Overlay.ADD, Overlay.SWAP -> FloatingPanel(if (overlay == Overlay.ADD) "Add furniture" else "Swap ${selected?.kind?.title}", close) {
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(FurnitureKind.entries) { kind ->
                    Row(Modifier.fillMaxWidth().clickable {
                        val fresh = kind.create()
                        if (overlay == Overlay.SWAP && selected != null) {
                            update { it.changeRoom(room.id) { r -> r.change(selected.id) { old -> fresh.copy(id = old.id, frame = old.frame) } } }
                        } else {
                            update { it.changeRoom(room.id) { r -> r.copy(items = r.items + fresh) } }
                            select(fresh.id)
                        }
                        close()
                    }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        val sample = remember(kind) { kind.create() }
                        Box(Modifier.size(54.dp,48.dp)) {
                            kind.module().renderer(Artwork(sample,room,room.palette.ink(),Pose(),false))
                        }
                        Spacer(Modifier.width(16.dp))
                        Text(kind.title, Modifier.weight(1f), color = Color.White)
                        Mark(Glyph.PLUS, color = Ice)
                    }
                }
            }
        }
        Overlay.REMOVE -> if (selected != null) Confirm("Remove ${selected.kind.title}?", "Only the object is removed. Your apps stay installed.", close) {
            update { it.changeRoom(room.id) { r -> r.copy(items = r.items.filterNot { f -> f.id == selected.id }) } }
            select(null)
        }
        else -> Unit
    }
}
