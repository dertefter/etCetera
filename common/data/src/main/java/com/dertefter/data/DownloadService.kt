package com.dertefter.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.dertefter.common.data.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody
import java.io.File
import java.io.IOException
import java.io.OutputStream

class DownloadService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val url = intent.getStringExtra(EXTRA_URL)
        val filename = intent.getStringExtra(EXTRA_FILENAME)
        val mimeType = intent.getStringExtra(EXTRA_MIME_TYPE)
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1000)

        if (url.isNullOrBlank()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        createNotificationChannel()

        val initialNotification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(filename ?: "Download")
            .setContentText(getString(R.string.download_preparing))
            .setProgress(0, 0, true)
            .setOngoing(true)
            .build()

        startForeground(notificationId, initialNotification)

        serviceScope.launch {
            try {
                withContext(Dispatchers.Main) {
                    Toast.makeText(applicationContext, getString(R.string.download_started), Toast.LENGTH_SHORT).show()
                }

                val okHttpClient = getOkHttpClient(applicationContext)

                val request = Request.Builder()
                    .url(url)
                    .build()

                val response = okHttpClient.newCall(request).execute()
                if (!response.isSuccessful) {
                    val errorMsg = getString(R.string.download_error_server, response.code)
                    detachForegroundAndStop()
                    showErrorNotification(notificationId, filename ?: "File", errorMsg)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(applicationContext, getString(R.string.download_error_toast), Toast.LENGTH_SHORT).show()
                    }
                    stopSelf(startId)
                    return@launch
                }

                val body = response.body
                val rawFileName = filename?.takeIf { it.isNotBlank() } ?: parseFileNameFromUrl(url)
                val resolvedFileName = getUniqueFileName(rawFileName)
                val resolvedMimeType = mimeType ?: "application/octet-stream"

                val savedUri = saveFileAndNotifyProgress(
                    notificationId = notificationId,
                    fileName = resolvedFileName,
                    mimeType = resolvedMimeType,
                    body = body
                )

                detachForegroundAndStop()

                showSuccessNotification(
                    notificationId = notificationId,
                    fileName = resolvedFileName,
                    fileUri = savedUri,
                    mimeType = resolvedMimeType
                )

                withContext(Dispatchers.Main) {
                    Toast.makeText(applicationContext, getString(R.string.download_success_toast), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    ensureActive()
                }
                e.printStackTrace()
                val fallbackError = getString(R.string.download_error_generic)
                detachForegroundAndStop()
                showErrorNotification(
                    notificationId = notificationId,
                    fileName = filename ?: "File",
                    errorText = e.localizedMessage ?: fallbackError
                )
                withContext(Dispatchers.Main) {
                    Toast.makeText(applicationContext, getString(R.string.download_error_toast), Toast.LENGTH_SHORT).show()
                }
            } finally {
                stopSelf(startId)
            }
        }

        return START_NOT_STICKY
    }

    private fun getUniqueFileName(originalFileName: String): String {
        val lastDotIndex = originalFileName.lastIndexOf('.')
        val nameWithoutExt = if (lastDotIndex > 0) {
            originalFileName.substring(0, lastDotIndex)
        } else {
            originalFileName
        }
        val ext = if (lastDotIndex > 0) {
            originalFileName.substring(lastDotIndex)
        } else {
            ""
        }

        var candidateName = originalFileName
        var counter = 1

        while (fileExistsInDownloads(candidateName)) {
            candidateName = "$nameWithoutExt ($counter)$ext"
            counter++
        }

        return candidateName
    }

    private fun fileExistsInDownloads(fileName: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.MediaColumns.DISPLAY_NAME)
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf(fileName)
            try {
                contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    return cursor.count > 0
                }
            } catch (_: Exception) {}
            return false
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)
            return file.exists()
        }
    }

    private fun parseFileNameFromUrl(url: String): String {
        return try {
            val path = url.toUri().lastPathSegment
            if (!path.isNullOrBlank() && path.contains('.')) {
                path
            } else {
                "file_${System.currentTimeMillis()}"
            }
        } catch (_: Exception) {
            "file_${System.currentTimeMillis()}"
        }
    }

    private fun detachForegroundAndStop() {
        stopForeground(STOP_FOREGROUND_DETACH)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private data class DownloadOutput(
        val outputStream: OutputStream,
        val uri: Uri
    )

    private fun saveFileAndNotifyProgress(
        notificationId: Int,
        fileName: String,
        mimeType: String,
        body: ResponseBody
    ): Uri {
        val totalBytes = body.contentLength()
        val inputStream = body.byteStream()
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        fun updateProgress(downloadedBytes: Long) {
            val builder = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(fileName)
                .setOngoing(true)

            if (totalBytes > 0) {
                val progress = ((downloadedBytes * 100) / totalBytes).toInt()
                builder.setContentText(getString(R.string.download_progress_format, progress))
                    .setProgress(100, progress, false)
            } else {
                builder.setContentText(getString(R.string.download_progress_indeterminate))
                    .setProgress(0, 0, true)
            }
            notificationManager.notify(notificationId, builder.build())
        }

        (val outputStream, val uri) = createDownloadOutputStream(fileName, mimeType)
            ?: throw IOException(getString(R.string.download_error_create_file))

        outputStream.use { output ->
            inputStream.use { input ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                var downloadedBytes = 0L
                var lastNotifyTime = 0L

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead

                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastNotifyTime > 300) {
                        lastNotifyTime = currentTime
                        updateProgress(downloadedBytes)
                    }
                }
                output.flush()
            }
        }

        return uri
    }

    private fun createDownloadOutputStream(
        fileName: String,
        mimeType: String
    ): DownloadOutput? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                val outputStream = resolver.openOutputStream(uri)
                if (outputStream != null) {
                    DownloadOutput(outputStream, uri)
                } else null
            } else null
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            val file = File(downloadsDir, fileName)
            val outputStream = file.outputStream()
            val uri = try {
                FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            } catch (_: Exception) {
                Uri.fromFile(file)
            }
            DownloadOutput(outputStream, uri)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.download_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.download_channel_desc)
            enableVibration(true)
        }
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun showSuccessNotification(
        notificationId: Int,
        fileName: String,
        fileUri: Uri,
        mimeType: String
    ) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(fileUri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(fileName)
            .setContentText(getString(R.string.download_completed))
            .setProgress(0, 0, false)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    private fun showErrorNotification(notificationId: Int, fileName: String, errorText: String) {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(fileName)
            .setContentText(errorText)
            .setProgress(0, 0, false)
            .setOngoing(false)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(notificationId, notification)
    }

    private fun getOkHttpClient(context: Context): OkHttpClient {
        return try {
            val app = context.applicationContext
            val method = app.javaClass.getMethod("getOkHttpClient")
            (method.invoke(app) as? OkHttpClient) ?: OkHttpClient()
        } catch (_: Exception) {
            OkHttpClient()
        }
    }

    companion object {
        private const val CHANNEL_ID = "file_downloads_channel"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_FILENAME = "extra_filename"
        const val EXTRA_MIME_TYPE = "extra_mime_type"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
