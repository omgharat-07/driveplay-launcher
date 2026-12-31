package com.driveui.carlauncher.model

import androidx.compose.ui.graphics.ImageBitmap

data class AppDescriptor(
    val id: String,
    val label: String,
    val packageName: String,
    val className: String
)

data class CarAppItem(
    val descriptor: AppDescriptor,
    val icon: ImageBitmap?,
    val isAdaptiveIcon: Boolean
) {
    val id: String get() = descriptor.id
    val label: String get() = descriptor.label
    val packageName: String get() = descriptor.packageName
    val className: String get() = descriptor.className
}

enum class GridDensity(
    val columns: Int,
    val rows: Int,
    val displayName: String
) {
    FOUR_BY_TWO(columns = 4, rows = 2, displayName = "4 x 2 (Large Icons)"),
    FIVE_BY_TWO(columns = 5, rows = 2, displayName = "5 x 2 (Widescreen)");

    val pageSize: Int get() = columns * rows
}

enum class WallpaperPreset(
    val id: String,
    val displayName: String
) {
    MIDNIGHT_AURORA("midnight_aurora", "Midnight Aurora"),
    CARPLAY_BLUE("carplay_blue", "CarPlay Ocean"),
    SUNSET_DRIVE("sunset_drive", "Sunset Horizon"),
    EMERALD_DASH("emerald_dash", "Emerald Night"),
    CARBON_STEALTH("carbon_stealth", "Carbon Stealth");

    companion object {
        fun fromId(id: String?): WallpaperPreset =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_AURORA
    }
}

data class LauncherSettings(
    val dockSlotIds: List<String?> = listOf(null, null, null),
    val hiddenIds: Set<String> = emptySet(),
    val promotedIds: List<String> = emptyList(),
    val wallpaper: WallpaperPreset = WallpaperPreset.MIDNIGHT_AURORA,
    val gridDensity: GridDensity = GridDensity.FOUR_BY_TWO,
    val showMediaBar: Boolean = true,
    val use24HourClock: Boolean = false,
    val immersiveMode: Boolean = true,
    val nightDimmerEnabled: Boolean = false,
    val nightDimmerStrength: Float = 0.35f
)

data class MediaState(
    val hasPermission: Boolean = false,
    val isActiveSession: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val sourceAppName: String = "",
    val sourcePackageName: String? = null,
    val albumArt: ImageBitmap? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val lastUpdateElapsedMs: Long = 0L,
    val playbackSpeed: Float = 1f
)

enum class BluetoothStatus {
    OFF,
    ON,
    CONNECTED,
    UNKNOWN
}

data class SystemStatusSnapshot(
    val formattedTime: String = "",
    val amPmLabel: String = "",
    val formattedDate: String = "",
    val isWifiConnected: Boolean = false,
    val bluetoothStatus: BluetoothStatus = BluetoothStatus.UNKNOWN
)
