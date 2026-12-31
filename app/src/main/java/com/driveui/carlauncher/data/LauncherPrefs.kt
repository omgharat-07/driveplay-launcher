package com.driveui.carlauncher.data

import android.content.Context
import android.content.SharedPreferences
import com.driveui.carlauncher.model.GridDensity
import com.driveui.carlauncher.model.LauncherSettings
import com.driveui.carlauncher.model.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LauncherPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<LauncherSettings> = _settings.asStateFlow()

    fun setDockSlot(slotIndex: Int, appId: String?) {
        if (slotIndex !in 0 until DOCK_SLOT_COUNT) return
        val updated = _settings.value.dockSlotIds.toMutableList()
        while (updated.size < DOCK_SLOT_COUNT) updated.add(null)

        // Ensure the same app is not duplicated across two dock slots
        if (appId != null) {
            for (i in updated.indices) {
                if (updated[i] == appId && i != slotIndex) {
                    updated[i] = null
                }
            }
        }
        updated[slotIndex] = appId
        persistAndEmit(_settings.value.copy(dockSlotIds = updated))
    }

    fun resetDockSlots() {
        persistAndEmit(_settings.value.copy(dockSlotIds = listOf(null, null, null)))
    }

    fun hideApp(appId: String) {
        val updatedHidden = _settings.value.hiddenIds + appId
        val updatedDock = _settings.value.dockSlotIds.map { if (it == appId) null else it }
        val updatedPromoted = _settings.value.promotedIds.filterNot { it == appId }
        persistAndEmit(
            _settings.value.copy(
                hiddenIds = updatedHidden,
                dockSlotIds = updatedDock,
                promotedIds = updatedPromoted
            )
        )
    }

    fun unhideApp(appId: String) {
        persistAndEmit(_settings.value.copy(hiddenIds = _settings.value.hiddenIds - appId))
    }

    fun unhideAllApps() {
        persistAndEmit(_settings.value.copy(hiddenIds = emptySet()))
    }

    fun promoteAppToFront(appId: String) {
        val updated = listOf(appId) + _settings.value.promotedIds.filterNot { it == appId }
        persistAndEmit(_settings.value.copy(promotedIds = updated))
    }

    fun resetAppOrder() {
        persistAndEmit(_settings.value.copy(promotedIds = emptyList()))
    }

    fun setWallpaper(preset: WallpaperPreset) {
        persistAndEmit(_settings.value.copy(wallpaper = preset))
    }

    fun setGridDensity(density: GridDensity) {
        persistAndEmit(_settings.value.copy(gridDensity = density))
    }

    fun setShowMediaBar(show: Boolean) {
        persistAndEmit(_settings.value.copy(showMediaBar = show))
    }

    fun setUse24HourClock(use24h: Boolean) {
        persistAndEmit(_settings.value.copy(use24HourClock = use24h))
    }

    fun setImmersiveMode(enabled: Boolean) {
        persistAndEmit(_settings.value.copy(immersiveMode = enabled))
    }

    fun setNightDimmerEnabled(enabled: Boolean) {
        persistAndEmit(_settings.value.copy(nightDimmerEnabled = enabled))
    }

    fun setNightDimmerStrength(strength: Float) {
        persistAndEmit(_settings.value.copy(nightDimmerStrength = strength.coerceIn(0.1f, 0.7f)))
    }

    private fun readSettings(): LauncherSettings {
        val dockSlots = (0 until DOCK_SLOT_COUNT).map { idx ->
            prefs.getString("$KEY_DOCK_PREFIX$idx", null)
        }
        val hidden = prefs.getStringSet(KEY_HIDDEN_IDS, emptySet())?.toSet() ?: emptySet()
        val promotedRaw = prefs.getString(KEY_PROMOTED_IDS, "").orEmpty()
        val promoted = if (promotedRaw.isBlank()) {
            emptyList()
        } else {
            promotedRaw.split('\n').filter { it.isNotBlank() }
        }

        val wallpaper = WallpaperPreset.fromId(prefs.getString(KEY_WALLPAPER, null))
        val densityName = prefs.getString(KEY_GRID_DENSITY, GridDensity.FOUR_BY_TWO.name)
        val density = GridDensity.entries.firstOrNull { it.name == densityName }
            ?: GridDensity.FOUR_BY_TWO

        return LauncherSettings(
            dockSlotIds = dockSlots,
            hiddenIds = hidden,
            promotedIds = promoted,
            wallpaper = wallpaper,
            gridDensity = density,
            showMediaBar = prefs.getBoolean(KEY_SHOW_MEDIA_BAR, true),
            use24HourClock = prefs.getBoolean(KEY_USE_24H_CLOCK, false),
            immersiveMode = prefs.getBoolean(KEY_IMMERSIVE_MODE, true),
            nightDimmerEnabled = prefs.getBoolean(KEY_NIGHT_DIMMER, false),
            nightDimmerStrength = prefs.getFloat(KEY_NIGHT_DIMMER_STRENGTH, 0.35f)
        )
    }

    private fun persistAndEmit(next: LauncherSettings) {
        _settings.value = next
        prefs.edit().apply {
            for (i in 0 until DOCK_SLOT_COUNT) {
                val value = next.dockSlotIds.getOrNull(i)
                if (value == null) remove("$KEY_DOCK_PREFIX$i") else putString("$KEY_DOCK_PREFIX$i", value)
            }
            putStringSet(KEY_HIDDEN_IDS, HashSet(next.hiddenIds))
            putString(KEY_PROMOTED_IDS, next.promotedIds.joinToString("\n"))
            putString(KEY_WALLPAPER, next.wallpaper.id)
            putString(KEY_GRID_DENSITY, next.gridDensity.name)
            putBoolean(KEY_SHOW_MEDIA_BAR, next.showMediaBar)
            putBoolean(KEY_USE_24H_CLOCK, next.use24HourClock)
            putBoolean(KEY_IMMERSIVE_MODE, next.immersiveMode)
            putBoolean(KEY_NIGHT_DIMMER, next.nightDimmerEnabled)
            putFloat(KEY_NIGHT_DIMMER_STRENGTH, next.nightDimmerStrength)
        }.apply()
    }

    companion object {
        private const val PREFS_NAME = "driveplay_launcher_prefs"
        private const val DOCK_SLOT_COUNT = 3
        private const val KEY_DOCK_PREFIX = "dock_slot_"
        private const val KEY_HIDDEN_IDS = "hidden_ids"
        private const val KEY_PROMOTED_IDS = "promoted_ids"
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_GRID_DENSITY = "grid_density"
        private const val KEY_SHOW_MEDIA_BAR = "show_media_bar"
        private const val KEY_USE_24H_CLOCK = "use_24h_clock"
        private const val KEY_IMMERSIVE_MODE = "immersive_mode"
        private const val KEY_NIGHT_DIMMER = "night_dimmer_enabled"
        private const val KEY_NIGHT_DIMMER_STRENGTH = "night_dimmer_strength"
    }
}
