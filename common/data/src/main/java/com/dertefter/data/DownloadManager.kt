package com.dertefter.data

import android.content.Context
import android.content.Intent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.concurrent.atomic.AtomicInteger

@SingleIn(AppScope::class)
@Inject
class DownloadManager(
    private val context: Context
) {
    private val notificationIdCounter = AtomicInteger(1000)

    fun requestDownload(
        url: String?,
        filename: String? = null,
        mimeType: String? = null
    ) {
        if (url.isNullOrBlank()) return

        val notificationId = notificationIdCounter.incrementAndGet()
        val intent = Intent(context, DownloadService::class.java).apply {
            putExtra(DownloadService.EXTRA_URL, url)
            putExtra(DownloadService.EXTRA_FILENAME, filename)
            putExtra(DownloadService.EXTRA_MIME_TYPE, mimeType)
            putExtra(DownloadService.EXTRA_NOTIFICATION_ID, notificationId)
        }

        try {
            context.startForegroundService(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
