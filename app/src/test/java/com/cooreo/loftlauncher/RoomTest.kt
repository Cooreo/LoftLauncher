package com.cooreo.loftlauncher

import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.room.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import org.junit.Assert.*
import org.junit.Test

class RoomTest {
    @Test fun dragIsIndependentOfDensityAndSystemInsets() {
        val frame = Frame(50f, 75f, 120f, 140f)
        assertEquals(Geometry(412f, 740f, 70f, 70f).drag(frame, 22f, 12f, false),
            Geometry(1236f, 2400f, 200f, 400f).drag(frame, 66f, 36f, false))
        val canvas = Geometry(412f, 600f, 0f, 0f)
        assertEquals(frame.copy(x = 0f, y = 460f), canvas.drag(frame, -2000f, 1000f, false))
        assertEquals(frame.copy(width = 362f, height = 44f), canvas.drag(frame, 700f, -400f, true))
    }

    @Test fun everyPluginHasBoundsAndAnIdlePose() {
        for (kind in FurnitureKind.entries) {
            val item = kind.create()
            assertEquals(item.frame, item.frame.bounded())
            val plugin = kind.module()
            assertEquals(kind, plugin.kind)
            assertEquals(1f, plugin.open(0f).scale, .001f)
            assertTrue(plugin.open(1f).progress > .99f)
        }
    }

    @Test fun editingAnItemOnlyAffectsTheChosenRoom() {
        val config = LoftConfig.initial()
        val updated = config.changeRoom("bedroom") { room -> room.change("WINDOW") { it.copy(apps = emptyList()) } }
        assertNotEquals(updated.rooms.first(), config.rooms.first())
        assertEquals(updated.rooms.drop(1), config.rooms.drop(1))
    }
}
