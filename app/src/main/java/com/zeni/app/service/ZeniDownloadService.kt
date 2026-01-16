package com.zeni.app.service

import android.app.Notification
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.PlatformScheduler
import androidx.media3.exoplayer.scheduler.Scheduler
import com.zeni.app.R
import com.zeni.app.di.DownloadModule
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

// Note: Hilt injection in Service is possible but DownloadService instantiates itself differently sometimes.
// For simplicity, we might access the dependency via EntryPoint if @AndroidEntryPoint fails,
// but typically for DownloadService, we just need to override getDownloadManager.

@AndroidEntryPoint
class ZeniDownloadService : DownloadService(
    FOREGROUND_NOTIFICATION_ID,
    DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL,
    "ZeniChannel",
    R.string.app_name, // fallback
    0 // fallback
) {
    @Inject
    lateinit var downloadManager: DownloadManager

    override fun getDownloadManager(): DownloadManager {
        return downloadManager
    }

    override fun getScheduler(): Scheduler? {
        return PlatformScheduler(this, JOB_ID)
    }

    override fun getForegroundNotification(
        downloads: MutableList<Download>,
        notMetRequirements: Int
    ): Notification {
        return DownloadNotificationHelper(this, "ZeniChannel")
            .buildProgressNotification(
                this,
                R.mipmap.ic_launcher, // Placeholder icon
                null,
                null,
                downloads,
                notMetRequirements
            )
    }

    companion object {
        const val FOREGROUND_NOTIFICATION_ID = 1
        const val JOB_ID = 1
    }
}
