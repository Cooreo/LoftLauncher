package com.cooreo.loftlauncher

import com.cooreo.loftlauncher.core.data.*
import com.cooreo.loftlauncher.core.model.*
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ConfigStoreTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun concurrentMutationsAccumulateAndRoundTrip() = runBlocking {
        val store = ConfigStore(tmp.root)
        coroutineScope {
            repeat(24) { index -> launch { store.update { it.copy(drawer = it.drawer.pin("app$index")) } } }
        }
        val saved = ConfigStore(tmp.root).load()
        assertEquals(24, saved.drawer.pinned.distinct().size)
        val out = ByteArrayOutputStream()
        store.exportTo(out)
        val other = ConfigStore(tmp.newFolder())
        other.restore(out.toByteArray().inputStream())
        assertEquals(saved, other.load())
    }

    @Test fun truncatedPrimaryRecoversAndRepairsThePreviousCommit() = runBlocking {
        val store = ConfigStore(tmp.root)
        store.update { it.copy(onboarded = true) }
        val before = store.load()
        store.update { it.copy(alpha = true) }
        File(tmp.root, "loft_config.json").writeText("{\"rooms\":[")
        assertEquals(before, ConfigStore(tmp.root).load())
        File(tmp.root, "loft_config.json.bak").delete()
        assertEquals(before, ConfigStore(tmp.root).load())
    }

    @Test fun rejectsBadImportsWithoutMutatingLiveData() = runBlocking {
        val store = ConfigStore(tmp.root)
        val before = store.load()
        for (bad in listOf("{}", """{"rooms":[]}""", "{".repeat(ConfigCodec.LIMIT + 1))) {
            assertTrue(runCatching { store.restore(bad.byteInputStream()) }.isFailure)
        }
        assertEquals(before, store.load())
    }

    @Test fun enumsBoundsAndOptInsAreSafe() = runBlocking {
        val store = ConfigStore(tmp.root)
        store.restore("""{"future":123,"calls":true,"mirror":true,"drawer":{"scale":999,"sort":"SIZE"},
            "rooms":[{"id":"a","name":"Study","style":"FUTURE_STYLE","items":[{"kind":"ALIEN"}]}]}""".byteInputStream())
        val c = store.load()
        assertFalse(c.calls || c.mirror)
        assertEquals(140, c.drawer.scale)
        assertEquals(AppSort.AZ, c.drawer.sort)
        assertEquals(Architecture.COZY, c.rooms.single().style)
        assertTrue(c.rooms.single().items.isEmpty())
        assertNull(safeWebAddress("intent://malicious"))
        assertEquals("https://example.com", safeWebAddress("https://example.com"))
    }

    @Test fun automaticVersusManualAssignmentsAndTrash() {
        val phone = LoftConfig.initial().rooms.first().items.first { it.kind == FurnitureKind.NIGHT_TABLE }
        val chat = AppEntry("p/c", "p", "Chat", 1L, classify(-1, "com.whatsapp", "WhatsApp"))
        val game = chat.copy(id = "g/c", kind = AppKind.GAME)
        val room = Room("a", "Bedroom", listOf(phone))
        assertFalse(Assignments(listOf(room)).unsorted(chat))
        assertTrue(Assignments(listOf(room)).unsorted(game))
        val changed = room.change(phone.id) { it.copy(apps = listOf(game.id)) }
        assertTrue(Assignments(listOf(changed)).unsorted(chat))
        assertFalse(Assignments(listOf(changed)).unsorted(game))
    }
}
