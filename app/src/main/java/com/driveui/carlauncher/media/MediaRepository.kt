package com.driveui.carlauncher.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.app.NotificationManagerCompat
import com.driveui.carlauncher.model.MediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaRepository(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val listenerComponent = ComponentName(appContext, MediaNotificationListener::class.java)
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val pm: PackageManager = appContext.packageManager

    private val _mediaState = MutableStateFlow(MediaState())
    val mediaState: StateFlow<MediaState> = _mediaState.asStateFlow()

    private var activeController: MediaController? = null
    private var sessionsListenerRegistered = false

    private val activeSessionsListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            attachBestController(controllers.orEmpty())
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishFromController(activeController)
        }

        override fun onSessionDestroyed() {
            refreshSessionState()
        }
    }

    fun start() {
        refreshSessionState()
    }

    fun stop() {
        detachController()
        if (sessionsListenerRegistered) {
            try {
                mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener)
            } catch (_: SecurityException) {
            }
            sessionsListenerRegistered = false
        }
    }

    fun hasNotificationAccess(): Boolean {
        return try {
            NotificationManagerCompat.getEnabledListenerPackages(appContext)
                .contains(appContext.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun refreshSessionState() {
        val permitted = hasNotificationAccess()
        if (!permitted) {
            detachController()
            if (sessionsListenerRegistered) {
                try {
                    mediaSessionManager?.removeOnActiveSessionsChangedListener(activeSessionsListener)
                } catch (_: SecurityException) {
                }
                sessionsListenerRegistered = false
            }
            _mediaState.value = MediaState(hasPermission = false)
            return
        }

        val manager = mediaSessionManager ?: run {
            _mediaState.value = MediaState(hasPermission = true)
            return
        }

        if (!sessionsListenerRegistered) {
            try {
                manager.addOnActiveSessionsChangedListener(
                    activeSessionsListener,
                    listenerComponent,
                    mainHandler
                )
                sessionsListenerRegistered = true
            } catch (_: SecurityException) {
                _mediaState.value = MediaState(hasPermission = false)
                return
            }
        }

        try {
            val sessions = manager.getActiveSessions(listenerComponent)
            attachBestController(sessions)
        } catch (_: SecurityException) {
            _mediaState.value = MediaState(hasPermission = false)
        }
    }

    fun togglePlayPause() {
        val controller = activeController
        if (controller != null) {
            val state = controller.playbackState?.state
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
    }

    fun skipNext() {
        val controller = activeController
        if (controller != null) {
            controller.transportControls.skipToNext()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun skipPrevious() {
        val controller = activeController
        if (controller != null) {
            controller.transportControls.skipToPrevious()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun openActivePlayer(): Boolean {
        val pkg = _mediaState.value.sourcePackageName ?: return false
        return try {
            val intent = pm.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            } ?: return false
            appContext.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openNotificationAccessSettings() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    private fun attachBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull { controller ->
            val state = controller.playbackState?.state
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            detachController()
            activeController = chosen
            chosen?.registerCallback(controllerCallback, mainHandler)
        }
        publishFromController(activeController)
    }

    private fun detachController() {
        try {
            activeController?.unregisterCallback(controllerCallback)
        } catch (_: Exception) {
        }
        activeController = null
    }

    private fun publishFromController(controller: MediaController?) {
        val permitted = hasNotificationAccess()
        if (controller == null) {
            _mediaState.value = MediaState(hasPermission = permitted, isActiveSession = false)
            return
        }

        val metadata = controller.metadata
        val playbackState = controller.playbackState

        val stateCode = playbackState?.state ?: PlaybackState.STATE_NONE
        val isPlaying = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_BUFFERING

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: ""
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM).orEmpty()
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L

        val rawBitmap = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val art = rawBitmap?.let { scaleDownBitmap(it, MAX_ART_PX) }

        val sourcePkg = controller.packageName
        val sourceLabel = resolveAppLabel(sourcePkg)

        _mediaState.value = MediaState(
            hasPermission = permitted,
            isActiveSession = true,
            isPlaying = isPlaying,
            title = title.ifBlank { sourceLabel.ifBlank { "Now Playing" } },
            artist = artist,
            album = album,
            sourceAppName = sourceLabel,
            sourcePackageName = sourcePkg,
            albumArt = art,
            durationMs = duration.coerceAtLeast(0L),
            positionMs = (playbackState?.position ?: 0L).coerceAtLeast(0L),
            lastUpdateElapsedMs = playbackState?.lastPositionUpdateTime ?: SystemClock.elapsedRealtime(),
            playbackSpeed = playbackState?.playbackSpeed ?: 1f
        )
    }

    private fun resolveAppLabel(packageName: String?): String {
        if (packageName.isNullOrBlank()) return ""
        return try {
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (_: Exception) {
            packageName
        }
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxSize: Int): ImageBitmap? {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            if (width <= 0 || height <= 0) return null
            if (width <= maxSize && height <= maxSize) {
                return bitmap.asImageBitmap()
            }
            val ratio = minOf(maxSize.toFloat() / width, maxSize.toFloat() / height)
            val targetW = (width * ratio).toInt().coerceAtLeast(1)
            val targetH = (height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(bitmap, targetW, targetH, true).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val manager = audioManager ?: return
        try {
            val now = SystemClock.uptimeMillis()
            manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            manager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val MAX_ART_PX = 256
    }
}
