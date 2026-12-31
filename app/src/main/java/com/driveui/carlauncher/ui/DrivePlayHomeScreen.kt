package com.driveui.carlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.driveui.carlauncher.data.AppOrdering
import com.driveui.carlauncher.data.AppRepository
import com.driveui.carlauncher.data.LauncherPrefs
import com.driveui.carlauncher.media.MediaRepository
import com.driveui.carlauncher.model.CarAppItem
import com.driveui.carlauncher.system.SystemStatusRepository
import com.driveui.carlauncher.ui.components.AppActionDialog
import com.driveui.carlauncher.ui.components.CarPlayAppGrid
import com.driveui.carlauncher.ui.components.ExpandedMediaDialog
import com.driveui.carlauncher.ui.components.SettingsOverlay
import com.driveui.carlauncher.ui.components.SideDock
import com.driveui.carlauncher.ui.components.UniversalMediaBar
import com.driveui.carlauncher.ui.theme.CarWallpaperBackground
import kotlinx.coroutines.launch

@Composable
fun DrivePlayHomeScreen(
    prefs: LauncherPrefs,
    appRepository: AppRepository,
    mediaRepository: MediaRepository,
    systemStatusRepository: SystemStatusRepository,
    homeTrigger: Int
) {
    val settings by prefs.settings.collectAsStateWithLifecycle()
    val allApps by appRepository.apps.collectAsStateWithLifecycle()
    val mediaState by mediaRepository.mediaState.collectAsStateWithLifecycle()
    val systemStatus by systemStatusRepository.status.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()

    var showSettings by remember { mutableStateOf(false) }
    var showExpandedMedia by remember { mutableStateOf(false) }
    var selectedAppForMenu by remember { mutableStateOf<CarAppItem?>(null) }

    val appsById = remember(allApps) { allApps.associateBy { it.id } }

    val visibleApps = remember(allApps, settings.hiddenIds, settings.promotedIds) {
        val sortedDescriptors = AppOrdering.sortVisibleApps(
            allApps = allApps.map { it.descriptor },
            hiddenIds = settings.hiddenIds,
            promotedIds = settings.promotedIds
        )
        sortedDescriptors.mapNotNull { appsById[it.id] }
    }

    val dockApps = remember(allApps, settings.dockSlotIds) {
        val dockDescriptors = AppOrdering.resolveDockApps(
            allApps = allApps.map { it.descriptor },
            dockSlotIds = settings.dockSlotIds,
            slotCount = 3
        )
        dockDescriptors.map { desc -> desc?.let { appsById[it.id] } }
    }

    val pages = remember(visibleApps, settings.gridDensity) {
        AppOrdering.paginate(visibleApps, settings.gridDensity.pageSize)
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { pages.size.coerceAtLeast(1) }
    )

    // Keep clock format synchronized with SystemStatusRepository
    LaunchedEffect(settings.use24HourClock) {
        systemStatusRepository.setUse24HourClock(settings.use24HourClock)
    }

    // Clamp current page if hiding apps or switching density reduces page count
    LaunchedEffect(pages.size) {
        if (pagerState.currentPage >= pages.size) {
            pagerState.scrollToPage((pages.size - 1).coerceAtLeast(0))
        }
    }

    // Hardware Home button resets back to Page 1 and closes overlays
    LaunchedEffect(homeTrigger) {
        if (homeTrigger > 0) {
            showSettings = false
            showExpandedMedia = false
            selectedAppForMenu = null
            if (pagerState.currentPage != 0) {
                pagerState.animateScrollToPage(0)
            }
        }
    }

    // Absorb system Back press so launcher behaves like a true Android Home app
    BackHandler(enabled = true) {
        when {
            selectedAppForMenu != null -> selectedAppForMenu = null
            showExpandedMedia -> showExpandedMedia = false
            showSettings -> showSettings = false
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CarWallpaperBackground(preset = settings.wallpaper)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .then(if (settings.immersiveMode) Modifier else Modifier.safeDrawingPadding())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val isCompactHeight = maxHeight < 440.dp

            Row(modifier = Modifier.fillMaxSize()) {
                SideDock(
                    status = systemStatus,
                    dockApps = dockApps,
                    isCompactHeight = isCompactHeight,
                    onLaunchApp = { app -> appRepository.launchApp(app.descriptor) },
                    onLongPressDockSlot = { _, app ->
                        if (app != null) {
                            selectedAppForMenu = app
                        } else {
                            showSettings = true
                        }
                    },
                    onHomeGridClick = {
                        scope.launch {
                            if (pagerState.currentPage != 0) {
                                pagerState.animateScrollToPage(0)
                            }
                        }
                    },
                    onSettingsClick = { showSettings = true }
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (settings.showMediaBar) {
                        UniversalMediaBar(
                            mediaState = mediaState,
                            isCompactHeight = isCompactHeight,
                            onPrevious = { mediaRepository.skipPrevious() },
                            onTogglePlayPause = { mediaRepository.togglePlayPause() },
                            onNext = { mediaRepository.skipNext() },
                            onOpenSourceApp = { mediaRepository.openActivePlayer() },
                            onGrantMediaPermission = { mediaRepository.openNotificationAccessSettings() },
                            onExpandPlayer = { showExpandedMedia = true }
                        )
                        Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))
                    }

                    CarPlayAppGrid(
                        pages = pages,
                        pagerState = pagerState,
                        density = settings.gridDensity,
                        isCompactHeight = isCompactHeight,
                        showMediaBar = settings.showMediaBar,
                        onLaunchApp = { app -> appRepository.launchApp(app.descriptor) },
                        onLongPressApp = { app -> selectedAppForMenu = app },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (showExpandedMedia) {
            ExpandedMediaDialog(
                mediaState = mediaState,
                onDismiss = { showExpandedMedia = false },
                onPrevious = { mediaRepository.skipPrevious() },
                onTogglePlayPause = { mediaRepository.togglePlayPause() },
                onNext = { mediaRepository.skipNext() },
                onOpenSourceApp = { mediaRepository.openActivePlayer() }
            )
        }

        selectedAppForMenu?.let { app ->
            AppActionDialog(
                app = app,
                dockSlotIds = settings.dockSlotIds,
                onDismiss = { selectedAppForMenu = null },
                onPinToDockSlot = { slot -> prefs.setDockSlot(slot, app.id) },
                onPromoteToFront = { prefs.promoteAppToFront(app.id) },
                onHideApp = { prefs.hideApp(app.id) },
                onOpenAppInfo = { appRepository.openAppInfo(app.packageName) }
            )
        }

        if (showSettings) {
            SettingsOverlay(
                settings = settings,
                allApps = allApps,
                hasMediaAccess = mediaState.hasPermission,
                onDismiss = { showSettings = false },
                onGridDensityChange = prefs::setGridDensity,
                onShowMediaBarChange = prefs::setShowMediaBar,
                onUse24HourChange = prefs::setUse24HourClock,
                onImmersiveModeChange = prefs::setImmersiveMode,
                onNightDimmerEnabledChange = prefs::setNightDimmerEnabled,
                onNightDimmerStrengthChange = prefs::setNightDimmerStrength,
                onWallpaperChange = prefs::setWallpaper,
                onResetDock = prefs::resetDockSlots,
                onResetOrder = prefs::resetAppOrder,
                onUnhideApp = prefs::unhideApp,
                onUnhideAll = prefs::unhideAllApps,
                onOpenMediaAccessSettings = mediaRepository::openNotificationAccessSettings,
                onRefreshApps = appRepository::refreshApps
            )
        }

        // Software night dimmer scrim (non-touch-blocking)
        if (settings.nightDimmerEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = settings.nightDimmerStrength))
            )
        }
    }
}
