package com.driveui.carlauncher.ui.components

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.driveui.carlauncher.model.CarAppItem
import com.driveui.carlauncher.model.GridDensity
import com.driveui.carlauncher.ui.theme.CarColors
import kotlinx.coroutines.launch

@Composable
fun CarPlayAppGrid(
    pages: List<List<CarAppItem>>,
    pagerState: PagerState,
    density: GridDensity,
    isCompactHeight: Boolean,
    showMediaBar: Boolean,
    onLaunchApp: (CarAppItem) -> Unit,
    onLongPressApp: (CarAppItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val iconSize: Dp = when {
        isCompactHeight && showMediaBar -> 62.dp
        isCompactHeight && !showMediaBar -> 72.dp
        !isCompactHeight && showMediaBar -> 74.dp
        else -> 82.dp
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { pageIndex ->
            val pageApps = pages.getOrElse(pageIndex) { emptyList() }
            if (pageApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No visible apps — check Hidden Apps in Settings",
                        color = CarColors.TextSecondary,
                        fontSize = 15.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (row in 0 until density.rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (col in 0 until density.columns) {
                                val index = row * density.columns + col
                                val app = pageApps.getOrNull(index)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app != null) {
                                        CarAppTile(
                                            app = app,
                                            iconSize = iconSize,
                                            isCompactHeight = isCompactHeight,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { onLongPressApp(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // CarPlay Page Indicator Dots
        if (pages.size > 1) {
            Row(
                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.indices.forEach { idx ->
                    val selected = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 20.dp else 7.dp,
                        label = "pageDotWidth"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (selected) Color.White else Color(0x55FFFFFF))
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(idx) }
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun CarAppTile(
    app: CarAppItem,
    iconSize: Dp,
    isCompactHeight: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        CarSquircleAppIcon(
            app = app,
            size = iconSize,
            onClick = onClick,
            onLongClick = onLongClick
        )
        Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 6.dp))
        Text(
            text = app.label,
            style = TextStyle(
                color = CarColors.TextPrimary,
                fontSize = if (isCompactHeight) 12.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                shadow = Shadow(
                    color = Color(0xB3000000),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AppActionDialog(
    app: CarAppItem,
    dockSlotIds: List<String?>,
    onDismiss: () -> Unit,
    onPinToDockSlot: (slotIndex: Int) -> Unit,
    onPromoteToFront: () -> Unit,
    onHideApp: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        val shape = RoundedCornerShape(26.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(CarColors.ModalSurface)
                .border(1.dp, CarColors.GlassBorder, shape)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarSquircleAppIcon(
                    app = app,
                    size = 52.dp,
                    onClick = {}
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        color = CarColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = app.packageName,
                        color = CarColors.TextMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0x1EFFFFFF))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = CarColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Pin to Side Dock",
                color = CarColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (slot in 0 until 3) {
                    val isPinnedHere = dockSlotIds.getOrNull(slot) == app.id
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isPinnedHere) CarColors.AccentBlue else Color(0x1EFFFFFF))
                            .clickable {
                                onPinToDockSlot(slot)
                                onDismiss()
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isPinnedHere) "Slot ${slot + 1} ✓" else "Slot ${slot + 1}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ActionRowButton(
                icon = Icons.Rounded.ArrowUpward,
                title = "Move to Page 1",
                tint = CarColors.TextPrimary,
                onClick = {
                    onPromoteToFront()
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActionRowButton(
                icon = Icons.Rounded.VisibilityOff,
                title = "Hide from Home Screen",
                tint = CarColors.AccentAmber,
                onClick = {
                    onHideApp()
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ActionRowButton(
                icon = Icons.Rounded.Info,
                title = "Android App Info",
                tint = CarColors.TextSecondary,
                onClick = {
                    onOpenAppInfo()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun ActionRowButton(
    icon: ImageVector,
    title: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x18FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, color = tint, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
