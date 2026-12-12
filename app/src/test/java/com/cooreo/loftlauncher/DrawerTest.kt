package com.cooreo.loftlauncher

import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.feature.drawer.*
import org.junit.Assert.*
import org.junit.Test

class DrawerTest {
    private val entries = listOf(
        AppEntry("a", "com.example.a", "Álbum", 100L, AppKind.PHOTO),
        AppEntry("c", "com.example.c", "Café", 300L, AppKind.GAME),
        AppEntry("z", "org.unknown", "Zebra", 200L, AppKind.OTHER),
    )
    private val options = DrawerOptions().record("z").record("a").record("z").pin("c")
    private fun results(filter: AppFilter, sort: AppSort = AppSort.AZ, query: String = "") =
        filteredApps(entries, LoftConfig.initial().rooms, options.copy(sort = sort), filter, query).map(AppEntry::id)

    @Test fun filterSortAndSearchCompose() {
        assertEquals(listOf("c"), results(AppFilter.GAMES))
        assertEquals(listOf("c"), results(AppFilter.PINNED))
        assertEquals(listOf("z"), results(AppFilter.UNSORTED))
        assertEquals(listOf("z", "a"), results(AppFilter.RECENT, AppSort.RECENT))
        assertEquals(listOf("c", "z", "a"), results(AppFilter.ALL, AppSort.NEWEST))
        assertEquals(listOf("a", "c"), results(AppFilter.ALL, query = "  EXAMPLE"))
    }

    @Test fun railFoldsDiacriticsAndFillsMissingLetters() {
        val jumps = letterTargets(entries)
        assertEquals(0, jumps[LETTERS.indexOf('A')])
        assertEquals(1, jumps[LETTERS.indexOf('B')])
        assertEquals(2, jumps.last())
        assertEquals('#', initial("23"))
    }

    @Test fun nestedGestureConsumesOnlyTheDistanceItMoves() {
        assertEquals(0f, takeDelta(0f, 800f, 45f, false), .01f)
        assertEquals(45f, takeDelta(0f, 800f, 45f, true), .01f)
        assertEquals(-45f, takeDelta(45f, 800f, -75f, true), .01f)
        assertEquals(10f, takeDelta(790f, 800f, 45f, true), .01f)
        assertFalse(shouldDismiss(.1f, 70f))
        assertFalse(shouldDismiss(.35f, -780f))
        assertTrue(shouldDismiss(.35f, 0f))
        assertTrue(shouldDismiss(.03f, 1050f))
    }
}
