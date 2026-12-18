package com.ai.omnibrowser.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ai.omnibrowser.R
import com.ai.omnibrowser.data.repository.BrowserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class DownloadService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var repository: BrowserRepository

    override fun onCreate() {
        super.onCreate()
        repository = BrowserRepository(applicationContext)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val urlString = intent?.getStringExtra("URL") ?: return START_NOT_STICKY
        val fileName = intent.getStringExtra("FILE_NAME") ?: "downloaded_file"
        val downloadId = intent.getLongExtra("DOWNLOAD_ID", -1L)

        val notification = NotificationCompat.Builder(this, "DOWNLOAD_CHANNEL")
            .setContentTitle("Downloading $fileName")
            .setContentText("In progress...")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setProgress(100, 0, false)
            .build()

        startForeground(1001, notification)

        serviceScope.launch {
            try {
                val url = URL(urlString)
                val connection = url.openConnection()
                val fileLen = connection.contentLength
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)

                val input = connection.getInputStream()
                val output = FileOutputStream(file)
                val data = ByteArray(4096)
                var total: Long = 0
                var count: Int

                while (input.read(data).also { count = it } != -1) {
                    total += count.toLong()
                    output.write(data, 0, count)
                    if (fileLen > 0 && downloadId != -1L) {
                        val progress = ((total * 100) / fileLen).toInt()
                        repository.updateDownloadStatus(downloadId, "DOWNLOADING", progress)
                    }
                }
                output.flush()
                output.close()
                input.close()

                if (downloadId != -1L) {
                    repository.updateDownloadStatus(downloadId, "COMPLETED", 100)
                }
            } catch (e: Exception) {
                if (downloadId != -1L) {
                    repository.updateDownloadStatus(downloadId, "FAILED", 0)
                }
            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "DOWNLOAD_CHANNEL",
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
