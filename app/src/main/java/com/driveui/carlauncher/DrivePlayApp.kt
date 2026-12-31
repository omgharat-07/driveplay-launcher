package com.driveui.carlauncher

import android.app.Application
import com.driveui.carlauncher.data.AppRepository
import com.driveui.carlauncher.data.LauncherPrefs
import com.driveui.carlauncher.media.MediaRepository
import com.driveui.carlauncher.system.SystemStatusRepository

class DrivePlayApp : Application() {

    lateinit var launcherPrefs: LauncherPrefs
        private set

    lateinit var appRepository: AppRepository
        private set

    lateinit var mediaRepository: MediaRepository
        private set

    lateinit var systemStatusRepository: SystemStatusRepository
        private set

    override fun onCreate() {
        super.onCreate()
        launcherPrefs = LauncherPrefs(this)
        appRepository = AppRepository(this).apply { start() }
        mediaRepository = MediaRepository(this).apply { start() }
        systemStatusRepository = SystemStatusRepository(this).apply {
            setUse24HourClock(launcherPrefs.settings.value.use24HourClock)
            start()
        }
    }
}
