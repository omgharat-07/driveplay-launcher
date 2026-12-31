package com.driveui.carlauncher.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.driveui.carlauncher.model.AppDescriptor
import com.driveui.carlauncher.model.CarAppItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val appContext = context.applicationContext
    private val pm: PackageManager = appContext.packageManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _apps = MutableStateFlow<List<CarAppItem>>(emptyList())
    val apps: StateFlow<List<CarAppItem>> = _apps.asStateFlow()

    private var receiverRegistered = false

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    fun start() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_PACKAGE_ADDED)
                addAction(Intent.ACTION_PACKAGE_REMOVED)
                addAction(Intent.ACTION_PACKAGE_REPLACED)
                addAction(Intent.ACTION_PACKAGE_CHANGED)
                addDataScheme("package")
            }
            ContextCompat.registerReceiver(
                appContext,
                packageReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            receiverRegistered = true
        }
        refreshApps()
    }

    fun stop() {
        if (receiverRegistered) {
            try {
                appContext.unregisterReceiver(packageReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
    }

    fun refreshApps() {
        scope.launch {
            val loaded = loadInstalledApps()
            _apps.value = loaded
        }
    }

    fun launchApp(app: AppDescriptor): Boolean {
        return try {
            val component = ComponentName(app.packageName, app.className)
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setComponent(component)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            appContext.startActivity(intent)
            true
        } catch (_: Exception) {
            launchPackageFallback(app.packageName)
        }
    }

    fun launchPackageFallback(packageName: String): Boolean {
        return try {
            val intent = pm.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            } ?: return false
            appContext.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private suspend fun loadInstalledApps(): List<CarAppItem> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val selfPackage = appContext.packageName
        val seenIds = mutableSetOf<String>()

        resolveInfos
            .asSequence()
            .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
            .mapNotNull { info ->
                val activityInfo = info.activityInfo
                val component = ComponentName(activityInfo.packageName, activityInfo.name)
                val id = component.flattenToString()
                if (!seenIds.add(id)) return@mapNotNull null

                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { activityInfo.packageName }

                val drawable = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }

                val isAdaptive = drawable is AdaptiveIconDrawable
                val iconBitmap = drawable?.let { renderDrawableToBitmap(it, ICON_TARGET_PX) }

                CarAppItem(
                    descriptor = AppDescriptor(
                        id = id,
                        label = label,
                        packageName = activityInfo.packageName,
                        className = activityInfo.name
                    ),
                    icon = iconBitmap,
                    isAdaptiveIcon = isAdaptive
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun renderDrawableToBitmap(drawable: Drawable, sizePx: Int): ImageBitmap? {
        return try {
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val ICON_TARGET_PX = 168
    }
}
