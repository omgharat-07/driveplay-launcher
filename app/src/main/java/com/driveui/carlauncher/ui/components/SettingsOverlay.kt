package com.driveui.carlauncher.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.driveui.carlauncher.model.CarAppItem
import com.driveui.carlauncher.model.GridDensity
import com.driveui.carlauncher.model.LauncherSettings
import com.driveui.carlauncher.model.WallpaperPreset
import com.driveui.carlauncher.ui.theme.CarColors
import com.driveui.carlauncher.ui.theme.CarWallpaperBackground

private enum class SettingsTab(val title: String, val icon: ImageVector) {
    DISPLAY("Display", Icons.Rounded.Tune),
    WALLPAPER("Wallpaper", Icons.Rounded.Wallpaper),
    APPS_DOCK("Dock & Apps", Icons.Rounded.Apps),
    SYSTEM("Stereo Setup", Icons.Rounded.Home)
}

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    allApps: List<CarAppItem>,
    hasMediaAccess: Boolean,
    onDismiss: () -> Unit,
    onGridDensityChange: (GridDensity) -> Unit,
    onShowMediaBarChange: (Boolean) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit,
    onNightDimmerEnabledChange: (Boolean) -> Unit,
    onNightDimmerStrengthChange: (Float) -> Unit,
    onWallpaperChange: (WallpaperPreset) -> Unit,
    onResetDock: () -> Unit,
    onResetOrder: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onUnhideAll: () -> Unit,
    onOpenMediaAccessSettings: () -> Unit,
    onRefreshApps: () -> Unit
) {
    var activeTab by remember { mutableStateOf(SettingsTab.DISPLAY) }
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val shellShape = RoundedCornerShape(28.dp)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .clip(shellShape)
                .background(CarColors.ModalSurface)
                .border(1.dp, CarColors.GlassBorder, shellShape)
        ) {
            // Left Navigation Sidebar
            Column(
                modifier = Modifier
                    .width(188.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF0E121B))
                    .padding(14.dp)
            ) {
                Text(
                    text = "DrivePlay",
                    color = CarColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Launcher Settings",
                    color = CarColors.TextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SettingsTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) CarColors.AccentBlue else Color(0x14FFFFFF))
                                .clickable { activeTab = tab }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else CarColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tab.title,
                                color = if (selected) Color.White else CarColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = CarColors.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Done", color = CarColors.TextPrimary)
                }
            }

            // Right Detail Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(20.dp)
            ) {
                when (activeTab) {
                    SettingsTab.DISPLAY -> DisplaySettingsTab(
                        settings = settings,
                        onGridDensityChange = onGridDensityChange,
                        onShowMediaBarChange = onShowMediaBarChange,
                        onUse24HourChange = onUse24HourChange,
                        onImmersiveModeChange = onImmersiveModeChange,
                        onNightDimmerEnabledChange = onNightDimmerEnabledChange,
                        onNightDimmerStrengthChange = onNightDimmerStrengthChange
                    )

                    SettingsTab.WALLPAPER -> WallpaperSettingsTab(
                        selected = settings.wallpaper,
                        onSelect = onWallpaperChange
                    )

                    SettingsTab.APPS_DOCK -> DockAndAppsTab(
                        allApps = allApps,
                        hiddenIds = settings.hiddenIds,
                        onResetDock = onResetDock,
                        onResetOrder = onResetOrder,
                        onUnhideApp = onUnhideApp,
                        onUnhideAll = onUnhideAll
                    )

                    SettingsTab.SYSTEM -> SystemSetupTab(
                        hasMediaAccess = hasMediaAccess,
                        onOpenHomeSettings = { openDefaultHomeSettings(context) },
                        onOpenMediaAccessSettings = onOpenMediaAccessSettings,
                        onRefreshApps = onRefreshApps
                    )
                }
            }
        }
    }
}

@Composable
private fun DisplaySettingsTab(
    settings: LauncherSettings,
    onGridDensityChange: (GridDensity) -> Unit,
    onShowMediaBarChange: (Boolean) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onImmersiveModeChange: (Boolean) -> Unit,
    onNightDimmerEnabledChange: (Boolean) -> Unit,
    onNightDimmerStrengthChange: (Float) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionTitle("App Grid Layout")
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GridDensity.entries.forEach { density ->
                    val selected = settings.gridDensity == density
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) CarColors.AccentBlue else Color(0x19FFFFFF))
                            .border(
                                1.dp,
                                if (selected) Color.White.copy(alpha = 0.4f) else CarColors.SubtleDivider,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onGridDensityChange(density) }
                            .padding(vertical = 14.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = density.displayName,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            SettingToggleCard(
                title = "Universal Media Bar",
                subtitle = "Show Now Playing controls at the top of the home screen",
                checked = settings.showMediaBar,
                onCheckedChange = onShowMediaBarChange
            )
        }

        item {
            SettingToggleCard(
                title = "Full-Screen CarPlay Mode",
                subtitle = "Hide Android status bar and navigation bar",
                checked = settings.immersiveMode,
                onCheckedChange = onImmersiveModeChange
            )
        }

        item {
            SettingToggleCard(
                title = "24-Hour Clock",
                subtitle = "Display dock clock in 24-hour format",
                checked = settings.use24HourClock,
                onCheckedChange = onUse24HourChange
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x16FFFFFF))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Night Driving Dimmer",
                            color = CarColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Software dark tint overlay to reduce glare at night",
                            color = CarColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.nightDimmerEnabled,
                        onCheckedChange = onNightDimmerEnabledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CarColors.AccentBlue
                        )
                    )
                }

                if (settings.nightDimmerEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dim Level: ${(settings.nightDimmerStrength * 100).toInt()}%",
                        color = CarColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.nightDimmerStrength,
                        onValueChange = onNightDimmerStrengthChange,
                        valueRange = 0.1f..0.7f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = CarColors.AccentBlue
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun WallpaperSettingsTab(
    selected: WallpaperPreset,
    onSelect: (WallpaperPreset) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SectionTitle("CarPlay Gradient Wallpapers")
        Spacer(modifier = Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(WallpaperPreset.entries) { preset ->
                val isSelected = preset == selected
                val shape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .height(118.dp)
                        .clip(shape)
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) CarColors.AccentBlue else CarColors.GlassBorder,
                            shape = shape
                        )
                        .clickable { onSelect(preset) }
                ) {
                    CarWallpaperBackground(preset = preset)
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(CarColors.AccentBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color(0x88090C12))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = preset.displayName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockAndAppsTab(
    allApps: List<CarAppItem>,
    hiddenIds: Set<String>,
    onResetDock: () -> Unit,
    onResetOrder: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onUnhideAll: () -> Unit
) {
    val hiddenApps = remember(allApps, hiddenIds) {
        allApps.filter { it.id in hiddenIds }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionTitle("Quick Actions")
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onResetDock,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset Side Dock", color = CarColors.TextPrimary)
                }
                Button(
                    onClick = onResetOrder,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x22FFFFFF)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset App Order", color = CarColors.TextPrimary)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tip: Long-press any app icon on the home screen to pin it to a dock slot, move it to Page 1, or hide it.",
                color = CarColors.TextMuted,
                fontSize = 12.sp
            )
        }

        item {
            HorizontalDivider(color = CarColors.SubtleDivider)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("Hidden Apps (${hiddenApps.size})")
                if (hiddenApps.isNotEmpty()) {
                    Button(
                        onClick = onUnhideAll,
                        colors = ButtonDefaults.buttonColors(containerColor = CarColors.AccentBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Show All", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        if (hiddenApps.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x14FFFFFF))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "No apps are hidden. Long-press any factory/bloatware app on the grid to hide it.",
                        color = CarColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(hiddenApps, key = { it.id }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x18FFFFFF))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CarSquircleAppIcon(app = app, size = 40.dp, onClick = {})
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            color = CarColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            color = CarColors.TextMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onUnhideApp(app.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x283A9BFF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = CarColors.AccentBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Show", color = CarColors.AccentBlue, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemSetupTab(
    hasMediaAccess: Boolean,
    onOpenHomeSettings: () -> Unit,
    onOpenMediaAccessSettings: () -> Unit,
    onRefreshApps: () -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SectionTitle("Car Stereo Integration")
        }

        item {
            ActionSetupCard(
                icon = Icons.Rounded.Home,
                title = "Set as Default Home Launcher",
                subtitle = "Opens Android Default Apps so DrivePlay replaces your stock home screen",
                buttonLabel = "Open Home Settings",
                accent = CarColors.AccentBlue,
                onClick = onOpenHomeSettings
            )
        }

        item {
            ActionSetupCard(
                icon = Icons.Rounded.NotificationsActive,
                title = if (hasMediaAccess) {
                    "Media Sync Enabled"
                } else {
                    "Enable Universal Media Sync"
                },
                subtitle = if (hasMediaAccess) {
                    "DrivePlay can read active track metadata and control Spotify, YT Music & BT"
                } else {
                    "Required once for album art, track titles, and active session controls"
                },
                buttonLabel = if (hasMediaAccess) "Manage Access" else "Grant Access",
                accent = if (hasMediaAccess) CarColors.AccentGreen else CarColors.AccentAmber,
                onClick = onOpenMediaAccessSettings
            )
        }

        item {
            ActionSetupCard(
                icon = Icons.Rounded.Refresh,
                title = "Reload Installed Apps",
                subtitle = "Rescan installed stereo & Play Store apps",
                buttonLabel = "Refresh Now",
                accent = CarColors.AccentBlue,
                onClick = onRefreshApps
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x14FFFFFF))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Aftermarket Head Unit Note",
                    color = CarColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "If your stereo reverts to the factory home screen after rebooting (common on FYT, TopWay, or TS10 units), open your stereo's Car Settings / Factory Settings menu and check for a Default Launcher or UI option.",
                    color = CarColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = CarColors.TextPrimary,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x16FFFFFF))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = CarColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = CarColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CarColors.AccentBlue
            )
        )
    }
}

@Composable
private fun ActionSetupCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x16FFFFFF))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                color = CarColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = CarColors.TextSecondary,
                fontSize = 12.sp
            )
        }
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(buttonLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

private fun openDefaultHomeSettings(context: Context) {
    val homeIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(homeIntent)
    } catch (_: Exception) {
        try {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        } catch (_: Exception) {
        }
    }
}
