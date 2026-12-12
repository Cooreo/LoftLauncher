package com.cooreo.loftlauncher

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.cooreo.loftlauncher.core.model.*
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LauncherDeviceTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun snapshot(name: String) {
        val output = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        val image = ui.onRoot().captureToImage().asAndroidBitmap()
        File(output, "$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG,100,it) }
    }

    @Test fun tourRoomsPortalsEditorAndDrawer() {
        val app = ui.activity.application as LoftApplication
        fun change(edit: (LoftConfig) -> LoftConfig) {
            runBlocking { app.config.update(edit) }
            ui.waitForIdle()
        }
        fun press(label: String) = ui.onNodeWithText(label).assertIsDisplayed().performClick()
        fun tool(description: String) = ui.onNodeWithContentDescription(description).assertIsDisplayed().performClick()
        change { LoftConfig.initial() }
        repeat(3) { press("Next") }
        press("Enter Loft")
        ui.waitUntil(10_000) { app.config.state.value?.onboarded == true && app.apps.catalog.value.loaded }
        snapshot("bedroom")
        tool("Television")
        ui.onNodeWithText("OLED").assertIsDisplayed()
        tool("Close")
        tool("Edit room")
        fun tv() = app.config.state.value!!.rooms.first().items.first { it.kind == FurnitureKind.TV }.frame
        val original = tv()
        ui.onNodeWithContentDescription("Television").performTouchInput {
            swipe(center,center-Offset(width*.18f,height*.18f),480)
        }
        ui.waitUntil(5_000) { tv().x < original.x && tv().y < original.y }
        ui.onNodeWithContentDescription("Drag to resize",useUnmergedTree = true).performTouchInput {
            swipe(center,center+Offset(width*1.25f,height*1.25f),480)
        }
        ui.waitUntil(5_000) { tv().width > original.width && tv().height > original.height }
        press("+ Add")
        press("Night table")
        ui.waitUntil(10_000) { app.config.state.value!!.rooms.first().items.size == 11 }
        press("Remove")
        ui.onAllNodesWithText("Remove").onLast().performClick()
        ui.waitUntil(10_000) { app.config.state.value!!.rooms.first().items.size == 10 }
        press("Done")
        for (name in listOf("Living Room","Kitchen","Gaming Room","Bedroom")) {
            tool("Next room")
            ui.onNodeWithText(name).assertIsDisplayed()
            snapshot(name.lowercase().replace(' ','-'))
        }
        for (style in Architecture.entries) {
            change { it.changeRoom("bedroom") { r -> r.copy(style = style) } }
            ui.onNodeWithContentDescription("Night table").assertIsDisplayed()
            snapshot(style.name.lowercase())
        }
        tool("Settings")
        ui.onNodeWithText("Check now").assertIsDisplayed()
        snapshot("settings")
        tool("Close")
        press("All apps")
        tool("Switch layout")
        ui.waitUntil(10_000) { !app.config.state.value!!.drawer.grid }
        snapshot("drawer")
        // Drag down from the list, not the handle. The nested-scroll interceptor should own the drag.
        ui.onRoot().performTouchInput { swipe(Offset(width*.42f,height*.38f),Offset(width*.42f,height*.88f),500) }
        ui.onNodeWithContentDescription("Dismiss").assertDoesNotExist()
        // Swipe up on the canvas, then dismiss directly from the glass header.
        ui.onRoot().performTouchInput { swipe(Offset(width*.55f,height*.72f),Offset(width*.55f,height*.35f),470) }
        ui.onNodeWithContentDescription("Dismiss").assertIsDisplayed().performTouchInput {
            swipe(center,center+Offset(0f,height*10f),550)
        }
        ui.onNodeWithContentDescription("Dismiss").assertDoesNotExist()
        ui.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }
}
