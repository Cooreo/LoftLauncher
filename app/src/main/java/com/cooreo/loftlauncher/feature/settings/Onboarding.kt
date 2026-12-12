package com.cooreo.loftlauncher.feature.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.cooreo.loftlauncher.LoftApplication
import com.cooreo.loftlauncher.core.data.AppCatalog
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import com.cooreo.loftlauncher.feature.room.RoomPreview
import com.cooreo.loftlauncher.feature.room.create
import kotlin.math.roundToInt

@Composable
fun Welcome(app: LoftApplication, config: LoftConfig, catalog: AppCatalog) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf("Welcome to Loft", "Make it yours", "Keep favorites close", "Move in")
    fun finish() = app.save { it.copy(onboarded = true) }
    FloatingPanel(titles[step], ::finish) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(4) { i -> Box(Modifier.weight(1f).height(4.dp).background(if (i<=step) Ice else Mist.a(.25f), CircleShape)) }
        }
        AnimatedContent(step,Modifier.weight(1f,fill = false),label = "Tour") { page ->
            Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (page) {
                    0 -> {
                        Caption("Swipe between rooms. Tap a piece of furniture to open its apps and tools.")
                        val pages = rememberPagerState(pageCount = { config.rooms.size })
                        HorizontalPager(pages,Modifier.fillMaxWidth().height(234.dp),
                            pageSize = PageSize.Fixed(142.dp), pageSpacing = 14.dp) { i ->
                            RoomPreview(config.rooms[i],Modifier.fillMaxSize())
                        }
                        Text(config.rooms[pages.currentPage.coerceIn(config.rooms.indices)].name,color = Ice,fontWeight = FontWeight.Bold)
                    }
                    1 -> {
                        Caption("Hold any object to enter edit mode. Drag it to move, pull the corner to resize. Try moving this note.")
                        PracticeArea(config.rooms.first())
                        Caption("Use the room name at the top to add a room. The pencil opens the furniture catalog and layout tools.")
                    }
                    2 -> {
                        Caption("Swipe up for All apps. Hold an app there to pin it. Tap a few here to start your dock.")
                        LazyRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            items(catalog.entries, key = AppEntry::id) { entry ->
                                AppTile(entry,catalog,Modifier.width(74.dp),selected = entry.id in config.drawer.pinned) {
                                    app.save { it.copy(drawer = it.drawer.pin(entry.id)) }
                                }
                            }
                        }
                        Caption("${config.drawer.pinned.size} pinned · You can change this anytime.")
                    }
                    3 -> {
                        val room=config.rooms.first()
                        Row(horizontalArrangement = Arrangement.spacedBy(15.dp),verticalAlignment = Alignment.CenterVertically) {
                            RoomPreview(room,Modifier.size(90.dp,153.dp))
                            Caption("Pick a palette for ${room.name}. Choose Loft as your default Home app now or later in Settings.",Modifier.weight(1f))
                        }
                        PaletteRow(room.palette) { p -> app.save { it.changeRoom(room.id) { r -> r.copy(palette = p) } } }
                        HomeRole()
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            Pill(if (step==0) "Skip" else "Back") { if (step==0) finish() else step-- }
            Pill(if (step==3) "Enter Loft" else "Next",true) { if (step==3) finish() else step++ }
        }
    }
}

@Composable
private fun PracticeArea(room: Room) {
    val note = remember { FurnitureKind.STICKY_NOTE.create() }
    BoxWithConstraints(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.a(.09f))) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        var position by remember { mutableStateOf(Offset(w*.28f,h*.2f)) }
        Box(Modifier.offset { IntOffset(position.x.roundToInt(),position.y.roundToInt()) }.size(94.dp)
            .pointerInput(w,h) {
                detectDragGestures { change, delta ->
                    change.consume()
                    position = Offset((position.x+delta.x).coerceIn(0f,(w-size.width).coerceAtLeast(0).toFloat()),
                        (position.y+delta.y).coerceIn(0f,(h-size.height).coerceAtLeast(0).toFloat()))
                }
            }) {
            note.kind.module().renderer(Artwork(note,room,room.palette.ink(),Pose(),false))
        }
    }
}
