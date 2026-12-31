package com.driveui.carlauncher.media

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.driveui.carlauncher.DrivePlayApp

class MediaNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        (application as? DrivePlayApp)?.mediaRepository?.refreshSessionState()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        (application as? DrivePlayApp)?.mediaRepository?.refreshSessionState()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Active media sessions are tracked directly via MediaSessionManager.
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        // Active media sessions are tracked directly via MediaSessionManager.
    }
}
