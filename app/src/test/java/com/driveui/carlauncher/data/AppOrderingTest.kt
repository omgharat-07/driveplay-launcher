package com.driveui.carlauncher.data

import com.driveui.carlauncher.model.AppDescriptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppOrderingTest {

    private fun app(pkg: String, label: String, cls: String = "MainActivity") =
        AppDescriptor(
            id = "$pkg/$cls",
            label = label,
            packageName = pkg,
            className = cls
        )

    @Test
    fun sortVisibleApps_prioritizesCarAppsAndPromotedOrder() {
        val calc = app("com.android.calculator2", "Calculator")
        val maps = app("com.google.android.apps.maps", "Maps")
        val spotify = app("com.spotify.music", "Spotify")
        val zlink = app("com.zjinnova.zlink", "ZLink")
        val hiddenBloat = app("com.vendor.factorytest", "FactoryTest")

        val sorted = AppOrdering.sortVisibleApps(
            allApps = listOf(calc, hiddenBloat, zlink, spotify, maps),
            hiddenIds = setOf(hiddenBloat.id),
            promotedIds = listOf(calc.id)
        )

        assertEquals(
            listOf(calc.id, maps.id, spotify.id, zlink.id),
            sorted.map { it.id }
        )
    }

    @Test
    fun resolveDockApps_respectsPinsAndAutoFillsRemainingSlots() {
        val maps = app("com.google.android.apps.maps", "Maps")
        val spotify = app("com.spotify.music", "Spotify")
        val phone = app("com.android.dialer", "Phone")
        val youtube = app("com.google.android.youtube", "YouTube")

        val dock = AppOrdering.resolveDockApps(
            allApps = listOf(youtube, phone, spotify, maps),
            dockSlotIds = listOf(youtube.id, null, null),
            slotCount = 3
        )

        assertEquals(youtube.id, dock[0]?.id)
        assertEquals(spotify.id, dock[1]?.id)
        assertEquals(phone.id, dock[2]?.id)
    }

    @Test
    fun resolveDockApps_handlesEmptyAppListGracefully() {
        val dock = AppOrdering.resolveDockApps(
            allApps = emptyList(),
            dockSlotIds = listOf("missing/id", null, null),
            slotCount = 3
        )

        assertEquals(3, dock.size)
        assertNull(dock[0])
        assertNull(dock[1])
        assertNull(dock[2])
    }

    @Test
    fun paginate_chunksByGridSizeAndPreservesSingleEmptyPage() {
        val apps = (1..10).map { i -> app("com.example.app$i", "App $i") }

        val pages8 = AppOrdering.paginate(apps, 8)
        assertEquals(2, pages8.size)
        assertEquals(8, pages8[0].size)
        assertEquals(2, pages8[1].size)

        val emptyPages = AppOrdering.paginate(emptyList<AppDescriptor>(), 8)
        assertEquals(1, emptyPages.size)
        assertEquals(0, emptyPages[0].size)
    }
}
