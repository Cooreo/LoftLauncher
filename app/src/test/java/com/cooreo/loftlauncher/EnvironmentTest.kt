package com.cooreo.loftlauncher

import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.core.system.*
import com.cooreo.loftlauncher.feature.furniture.common.*
import org.junit.Assert.*
import org.junit.Test

class EnvironmentTest {
    @Test fun skyAndGlazeChangeAtExactThresholds() {
        fun weather(code: Int, temp: Float, day: Int = 1) = OpenMeteo.parse(
            """{"current":{"weather_code":$code,"temperature_2m":$temp,"is_day":$day}}"""
        )
        assertEquals(Glaze.ICE, weather(71, -.1f).glaze)
        assertEquals(Glaze.CONDENSATION, weather(3, 0f).glaze)
        assertEquals(Glaze.CONDENSATION, weather(0, 9.99f).glaze)
        assertEquals(Glaze.SHIMMER, weather(0, 10f).glaze)
        assertEquals(Glaze.CLEAR, weather(0, 11f, 0).glaze)
        assertEquals(Sky.SNOW, weather(85, -4f).sky)
        assertEquals(Sky.STORM, weather(95, 24f).sky)
        assertEquals(Sky.RAIN, weather(61, 17f).sky)
    }

    @Test fun motionIsFiniteAndBookPopsBeforeOpening() {
        for (kind in FurnitureKind.entries) for (frame in 0..100) {
            val pose = kind.module().open(frame / 100f)
            assertTrue(pose.camera in 0f..1f && pose.scale in .5f..2f && pose.part in 0f..1f)
        }
        assertEquals(1f, FurnitureKind.SHELF.module().open(.46f).part, .001f)
        assertEquals(1f, FurnitureKind.TV.module().open(1f).camera, .001f)
        assertEquals(0f, FurnitureKind.TV.module().open(.3f).part, .001f)
    }

    @Test fun everyPluginHasAHomeAndIsWithinBounds() {
        val items = LoftConfig.initial().rooms.flatMap(Room::items)
        assertEquals(FurnitureKind.entries.toSet(), items.map(Furniture::kind).toSet())
        items.forEach { assertEquals(it.frame, it.frame.bounded()) }
    }
}
