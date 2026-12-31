package com.driveui.carlauncher.data

import com.driveui.carlauncher.model.AppDescriptor

object AppOrdering {

    private val exactPriorityPackages: List<List<String>> = listOf(
        // 1. Navigation
        listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.sygic.aura",
            "net.osmand",
            "net.osmand.plus",
            "com.here.app.maps"
        ),
        // 2. Music & Radio
        listOf(
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.apple.android.music",
            "com.maxmpz.audioplayer",
            "com.amazon.mp3",
            "com.pandora.android",
            "com.soundcloud.android"
        ),
        // 3. Phone, CarLink & Head Unit Integration
        listOf(
            "com.google.android.dialer",
            "com.android.dialer",
            "gb.xxy.hr", // Headunit Reloaded
            "cn.manstep.phonemirrorBox" // AutoKit / Carlinkit
        )
    )

    private val keywordPriorityGroups: List<List<String>> = listOf(
        listOf("maps", "waze", "navi", "gps"),
        listOf("spotify", "music", "audio", "radio", "fm", "player", "podcast"),
        listOf("zlink", "tlink", "carlink", "autokit", "carletter", "headunit", "phone", "dialer", "bluetooth"),
        listOf("equalizer", "dsp", "dvr", "dashcam", "torque", "obd", "settings", "youtube", "chrome")
    )

    fun scoreForCarRelevance(app: AppDescriptor): Int {
        val pkgLower = app.packageName.lowercase()
        val labelLower = app.label.lowercase()

        exactPriorityPackages.forEachIndexed { groupIdx, packages ->
            if (packages.any { it == pkgLower }) {
                return groupIdx * 10
            }
        }

        keywordPriorityGroups.forEachIndexed { groupIdx, keywords ->
            if (keywords.any { kw -> pkgLower.contains(kw) || labelLower.contains(kw) }) {
                return (groupIdx * 10) + 5
            }
        }

        return 100
    }

    fun sortVisibleApps(
        allApps: List<AppDescriptor>,
        hiddenIds: Set<String>,
        promotedIds: List<String>
    ): List<AppDescriptor> {
        val visible = allApps.filterNot { it.id in hiddenIds }
        val promotedOrder = promotedIds.withIndex().associate { it.value to it.index }

        return visible.sortedWith { a, b ->
            val aPromoted = promotedOrder[a.id]
            val bPromoted = promotedOrder[b.id]
            when {
                aPromoted != null && bPromoted != null -> aPromoted.compareTo(bPromoted)
                aPromoted != null -> -1
                bPromoted != null -> 1
                else -> {
                    val scoreDiff = scoreForCarRelevance(a).compareTo(scoreForCarRelevance(b))
                    if (scoreDiff != 0) scoreDiff else a.label.lowercase().compareTo(b.label.lowercase())
                }
            }
        }
    }

    fun resolveDockApps(
        allApps: List<AppDescriptor>,
        dockSlotIds: List<String?>,
        slotCount: Int = 3
    ): List<AppDescriptor?> {
        if (allApps.isEmpty()) return List(slotCount) { null }

        val byId = allApps.associateBy { it.id }
        val result = MutableList<AppDescriptor?>(slotCount) { null }
        val usedIds = mutableSetOf<String>()

        // First fill explicitly pinned slots
        for (i in 0 until slotCount) {
            val pinnedId = dockSlotIds.getOrNull(i)
            val app = if (pinnedId != null) byId[pinnedId] else null
            if (app != null && usedIds.add(app.id)) {
                result[i] = app
            }
        }

        // Fill remaining open slots with smart automotive picks (Nav, Media/Radio, Phone/CarLink)
        val fallbackPickers = listOf<(AppDescriptor) -> Boolean>(
            { app -> matchesAny(app, listOf("maps", "waze", "navi", "gps")) },
            { app -> matchesAny(app, listOf("spotify", "music", "radio", "fm", "audio", "player")) },
            { app -> matchesAny(app, listOf("phone", "dialer", "bluetooth", "zlink", "tlink", "carlink", "autokit", "settings")) }
        )

        for (i in 0 until slotCount) {
            if (result[i] != null) continue
            val matcher = fallbackPickers.getOrNull(i)
            val picked = if (matcher != null) {
                allApps.firstOrNull { it.id !in usedIds && matcher(it) }
            } else {
                null
            } ?: allApps.firstOrNull { it.id !in usedIds }

            if (picked != null) {
                usedIds.add(picked.id)
                result[i] = picked
            }
        }

        return result
    }

    fun <T> paginate(items: List<T>, pageSize: Int): List<List<T>> {
        val safePageSize = pageSize.coerceAtLeast(1)
        if (items.isEmpty()) return listOf(emptyList())
        return items.chunked(safePageSize)
    }

    private fun matchesAny(app: AppDescriptor, keywords: List<String>): Boolean {
        val pkg = app.packageName.lowercase()
        val label = app.label.lowercase()
        return keywords.any { kw -> pkg.contains(kw) || label.contains(kw) }
    }
}
