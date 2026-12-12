package com.cooreo.loftlauncher

import android.graphics.Bitmap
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
        press("+ Add")
        press("Bed")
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
        tool("Dismiss")
        ui.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }
}
