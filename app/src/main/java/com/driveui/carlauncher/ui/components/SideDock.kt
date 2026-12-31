package com.driveui.carlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.driveui.carlauncher.model.BluetoothStatus
import com.driveui.carlauncher.model.CarAppItem
import com.driveui.carlauncher.model.SystemStatusSnapshot
import com.driveui.carlauncher.ui.theme.CarColors

@Composable
fun SideDock(
    status: SystemStatusSnapshot,
    dockApps: List<CarAppItem?>,
    isCompactHeight: Boolean,
    onLaunchApp: (CarAppItem) -> Unit,
    onLongPressDockSlot: (slotIndex: Int, app: CarAppItem?) -> Unit,
    onHomeGridClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockWidth: Dp = if (isCompactHeight) 82.dp else 94.dp
    val dockIconSize: Dp = if (isCompactHeight) 46.dp else 54.dp
    val timeFontSize = if (isCompactHeight) 20.sp else 23.sp
    val dockShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .width(dockWidth)
            .fillMaxHeight()
            .clip(dockShape)
            .background(CarColors.DockGlass)
            .border(1.dp, CarColors.GlassBorder, dockShape)
            .padding(vertical = if (isCompactHeight) 10.dp else 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Clock & connectivity status (CarPlay style)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = status.formattedTime.ifBlank { "--:--" },
                    color = CarColors.TextPrimary,
                    fontSize = timeFontSize,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (status.amPmLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = status.amPmLabel,
                        color = CarColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            if (!isCompactHeight && status.formattedDate.isNotBlank()) {
                Text(
                    text = status.formattedDate,
                    color = CarColors.TextMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 5.dp else 7.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (status.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = "Wi-Fi",
                    tint = if (status.isWifiConnected) CarColors.AccentBlue else CarColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
                val (btIcon, btTint) = when (status.bluetoothStatus) {
                    BluetoothStatus.CONNECTED -> Icons.Rounded.BluetoothConnected to CarColors.AccentGreen
                    BluetoothStatus.ON -> Icons.Rounded.Bluetooth to CarColors.AccentBlue
                    BluetoothStatus.OFF -> Icons.Rounded.BluetoothDisabled to CarColors.TextMuted
                    BluetoothStatus.UNKNOWN -> Icons.Rounded.Bluetooth to CarColors.TextMuted
                }
                Icon(
                    imageVector = btIcon,
                    contentDescription = "Bluetooth",
                    tint = btTint,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        HorizontalDivider(
            color = CarColors.SubtleDivider,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // 3 Pinned / Recent Quick-Access Dock Apps
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
        ) {
            dockApps.forEachIndexed { index, app ->
                if (app != null) {
                    CarSquircleAppIcon(
                        app = app,
                        size = dockIconSize,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressDockSlot(index, app) }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(dockIconSize)
                            .clip(RoundedCornerShape(dockIconSize * 0.25f))
                            .background(Color(0x16FFFFFF))
                            .border(1.dp, CarColors.SubtleDivider, RoundedCornerShape(dockIconSize * 0.25f))
                            .clickable { onLongPressDockSlot(index, null) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", color = CarColors.TextMuted, fontSize = 18.sp)
                    }
                }
            }
        }

        HorizontalDivider(
            color = CarColors.SubtleDivider,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        // CarPlay Grid Home + Settings
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCompactHeight) 38.dp else 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x22FFFFFF))
                    .clickable(onClick = onHomeGridClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "App Grid",
                    tint = CarColors.TextPrimary,
                    modifier = Modifier.size(if (isCompactHeight) 20.dp else 23.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(if (isCompactHeight) 34.dp else 38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onSettingsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Launcher Settings",
                    tint = CarColors.TextSecondary,
                    modifier = Modifier.size(if (isCompactHeight) 18.dp else 20.dp)
                )
            }
        }
    }
}
