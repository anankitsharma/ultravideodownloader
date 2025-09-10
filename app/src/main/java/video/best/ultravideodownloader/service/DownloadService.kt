package video.best.ultravideodownloader.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.ui.downloads.DownloadsFragment
import video.best.ultravideodownloader.downloader.model.DownloadJob
import video.best.ultravideodownloader.downloader.model.DownloadType
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import video.best.ultravideodownloader.utils.ErrorHandler
import java.util.Date

class DownloadService : Service() {
    
    companion object {
        const val CHANNEL_ID = "download_channel"
        const val NOTIFICATION_ID = 1
        
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_RESUME = "action_resume"
        const val ACTION_CANCEL = "action_cancel"
        
        const val EXTRA_DOWNLOAD_ID = "download_id"
        const val EXTRA_TITLE = "title"
    }
    
    private lateinit var notificationManager: NotificationManager
    
    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> pauseDownload(intent)
            ACTION_RESUME -> resumeDownload(intent)
            ACTION_CANCEL -> cancelDownload(intent)
            else -> startForegroundDownload(intent)
        }
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Download Notifications",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for video downloads"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun startForegroundDownload(intent: Intent?) {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Downloading video"
        val downloadId = intent?.getStringExtra(EXTRA_DOWNLOAD_ID) ?: ""
        
        val notification = createNotification(
            title = title,
            content = "Download in progress...",
            progress = 0,
            isIndeterminate = true
        )
        
        startForeground(NOTIFICATION_ID, notification)
        
        // Start actual download in background
        kotlinx.coroutines.GlobalScope.launch {
            performDownload(downloadId, title)
        }
    }
    
    private suspend fun performDownload(downloadId: String, title: String) {
        try {
            // Get download info from database
            val downloadRepository = createDownloadRepository()
            val downloadEntity = downloadRepository.getDownloadById(downloadId)

            if (downloadEntity == null) {
                updateNotification("Download failed - not found", 0, false)
                return
            }

            // Update status to downloading
            downloadRepository.updateDownloadStatus(downloadId, video.best.ultravideodownloader.data.model.DownloadStatus.DOWNLOADING)

            // Create enhanced download manager
            val downloadManager = video.best.ultravideodownloader.downloader.manager.EnhancedDownloadManager(this)

            // Create download job from download entity
            val downloadJob = downloadManager.createDownloadJobFromEntity(downloadEntity)

            // Start download
            val result = downloadManager.downloadJob(downloadJob) { progress ->
                // Update progress
                GlobalScope.launch {
                    try {
                        downloadRepository.updateDownloadProgress(downloadId, video.best.ultravideodownloader.data.model.DownloadStatus.DOWNLOADING, progress)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                updateNotification("Downloading... $progress%", progress, false)
            }

            if (result.success) {
                // Download completed successfully
                downloadRepository.completeDownload(downloadId, result.filePath ?: "")
                updateNotification("Download completed", 100, false)
            } else {
                // Download failed - handle error appropriately
                val errorType = ErrorHandler.getErrorType(result.error ?: "")
                downloadRepository.updateDownloadStatus(downloadId, video.best.ultravideodownloader.data.model.DownloadStatus.FAILED)
                
                val errorMessage = when (errorType) {
                    video.best.ultravideodownloader.utils.ErrorType.AUTHENTICATION -> "Token expired — open page and tap the video again"
                    video.best.ultravideodownloader.utils.ErrorType.DRM_PROTECTED -> "This stream is DRM-protected and cannot be downloaded"
                    video.best.ultravideodownloader.utils.ErrorType.STORAGE -> "Unable to save file — storage unavailable"
                    else -> "Download failed: ${result.error}"
                }
                
                updateNotification(errorMessage, 0, false)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            // Handle error
            updateNotification("Download failed: ${e.message}", 0, false)
        }
    }
    
    private fun determineMediaType(url: String): video.best.ultravideodownloader.downloader.model.MediaType {
        return when {
            url.contains(".mp4", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MP4
            url.contains(".webm", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_WEBM
            url.contains(".mov", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MOV
            url.contains(".avi", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_AVI
            url.contains(".mp3", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_MP3
            url.contains(".aac", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_AAC
            url.contains(".m3u8", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.STREAM_M3U8
            url.contains(".mpd", ignoreCase = true) -> video.best.ultravideodownloader.downloader.model.MediaType.STREAM_MPD
            else -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MP4
        }
    }
    
    private fun createDownloadRepository(): video.best.ultravideodownloader.data.repository.DownloadRepository {
        val database = video.best.ultravideodownloader.data.database.AppDatabase.getDatabase(this)
        return video.best.ultravideodownloader.data.repository.DownloadRepository(database.downloadDao())
    }

    
    private fun pauseDownload(intent: Intent) {
        val downloadId = intent.getStringExtra(EXTRA_DOWNLOAD_ID) ?: return
        // TODO: Implement pause logic
        updateNotification("Download paused", 0, false)
    }
    
    private fun resumeDownload(intent: Intent) {
        val downloadId = intent.getStringExtra(EXTRA_DOWNLOAD_ID) ?: return
        // TODO: Implement resume logic
        updateNotification("Download resumed", 0, true)
    }
    
    private fun cancelDownload(intent: Intent) {
        val downloadId = intent.getStringExtra(EXTRA_DOWNLOAD_ID) ?: return
        // TODO: Implement cancel logic
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }
    
    private fun createNotification(
        title: String,
        content: String,
        progress: Int,
        isIndeterminate: Boolean
    ): Notification {
        val pauseIntent = Intent(this, DownloadService::class.java).apply {
            action = ACTION_PAUSE
        }
        val pausePendingIntent = PendingIntent.getService(
            this, 0, pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val cancelIntent = Intent(this, DownloadService::class.java).apply {
            action = ACTION_CANCEL
        }
        val cancelPendingIntent = PendingIntent.getService(
            this, 1, cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_downloads)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setProgress(100, progress, isIndeterminate)
            .addAction(R.drawable.ic_pause, "Pause", pausePendingIntent)
            .addAction(R.drawable.ic_cancel, "Cancel", cancelPendingIntent)
            .build()
    }
    
    private fun updateNotification(title: String, progress: Int, isIndeterminate: Boolean) {
        val notification = createNotification(title, "Download in progress...", progress, isIndeterminate)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
