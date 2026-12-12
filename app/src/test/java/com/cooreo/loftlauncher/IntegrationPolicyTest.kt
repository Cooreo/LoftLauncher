package com.cooreo.loftlauncher

import com.cooreo.loftlauncher.core.model.*
import com.cooreo.loftlauncher.core.system.*
import com.cooreo.loftlauncher.feature.room.*
import org.junit.Assert.*
import org.junit.Test

class IntegrationPolicyTest {
    @Test fun scheduleUsesLocalHalfOpenBoundaries() {
        val schedule=Schedule(enabled = true)
        val actual = listOf(0,5,6,14,15,20,21,23).map { schedule.paletteAt(it,Palette.SAGE) }
        assertEquals(listOf(schedule.night,schedule.night,schedule.morning,schedule.morning,
            schedule.afternoon,schedule.afternoon,schedule.night,schedule.night),actual)
        assertEquals(Palette.SAGE,Schedule().paletteAt(9,Palette.SAGE))
    }

    @Test fun everyStyleReservesItsOwnInterior() {
        val screen = Geometry(1080f,2240f,290f,280f)
        for (style in Architecture.entries) {
            val g = screen.withFrieze(style)
            assertTrue(g.top >= screen.top)
            assertEquals(screen.height-screen.bottom,g.top+g.sy*Frame.HEIGHT,.01f)
        }
    }

    @Test fun homeMirrorInvertsCenterZoomWithoutDoubleCountingInsets() {
        val w = 1080; val h = 2400
        for (zoom in listOf(1f,1.07f,1.2f)) {
            val transform = mirrorTransform(w,h,0f,48f,zoom)
            val screenX = w*.5f+(transform.dx+528*transform.scale-w*.5f)*zoom
            val screenY = h*.5f+(transform.dy+262*transform.scale-h*.5f)*zoom
            assertEquals(528f,screenX,.01f)
            assertEquals(310f,screenY,.01f)
        }
    }

    @Test fun channelAndRepositoryAreBothEnforced() {
        fun release(tag: String, draft: Boolean = false, prerelease: Boolean = false, repo: String = "Cooreo/LoftLauncher") =
            """{"tag_name":"$tag","draft":$draft,"prerelease":$prerelease,
                "assets":[{"size":4096,"browser_download_url":"https://github.com/$repo/releases/download/$tag/Loft.apk"}]}"""
        val body = listOf(release("v3.0.0", draft = true), release("v1.2.0"),release("v1.10.0"),
            release("v2.0.0-alpha.2",prerelease = true),release("v2.0.0-alpha.11", prerelease = true),
            release("v2.1.0",prerelease = true), release("v5.0.0",repo = "other/repo"),release("v6.0.0-beta.3")).joinToString(",","[","]")
        assertEquals("v1.10.0",Releases.select(body,"1.0.0",false)?.tag)
        assertEquals("v2.0.0-alpha.11",Releases.select(body,"1.0.0",true)?.tag)
        assertNull(Releases.select(body,"2.0.0",true))
    }

    @Test fun installRequiresExactSignerSetPackageAndMonotonicVersion() {
        fun check(id: String = "loft", code: Long = 2, keys: Set<String> = setOf("a"), version: String = "1.0.1") =
            trustedUpgrade("loft",id,1L,code,setOf("a"),keys,"v1.0.1",version)
        assertTrue(check())
        assertFalse(check(id = "other"))
        assertFalse(check(code = 1))
        assertFalse(check(keys = emptySet()))
        assertFalse(check(keys = setOf("a","b")))
        assertFalse(check(keys = setOf("b")))
        assertFalse(check(version = "1.0.0"))
    }
}
