package video.best.ultravideodownloader.downloader.manager

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import video.best.ultravideodownloader.downloader.download.HttpDownloadEngine
import video.best.ultravideodownloader.downloader.download.StreamDownloader
import video.best.ultravideodownloader.downloader.model.DownloadJob
import video.best.ultravideodownloader.downloader.model.DownloadResult
import video.best.ultravideodownloader.downloader.model.DownloadType
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import java.io.File

class EnhancedDownloadManager(private val context: Context) {
    
    private val httpDownloadEngine = HttpDownloadEngine(context)
    private val streamDownloader = StreamDownloader(context)
    
    suspend fun downloadJob(
        downloadJob: DownloadJob,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(downloadJob)
            
            when (downloadJob.type) {
                DownloadType.PROGRESSIVE -> {
                    downloadProgressiveFile(downloadJob, fileName, progressCallback)
                }
                DownloadType.HLS -> {
                    downloadHLSStream(downloadJob, fileName, progressCallback)
                }
                DownloadType.DASH -> {
                    downloadDASHStream(downloadJob, fileName, progressCallback)
                }
            }
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    private suspend fun downloadProgressiveFile(
        downloadJob: DownloadJob,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult {
        return httpDownloadEngine.downloadFileWithSession(
            url = downloadJob.downloadUrl,
            fileName = fileName,
            sessionSnapshot = downloadJob.sessionSnapshot,
            progressCallback = progressCallback
        )
    }
    
    private suspend fun downloadHLSStream(
        downloadJob: DownloadJob,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult {
        return streamDownloader.downloadHLSWithSession(
            manifestUrl = downloadJob.downloadUrl,
            fileName = fileName,
            sessionSnapshot = downloadJob.sessionSnapshot,
            parallelism = downloadJob.parallelism,
            progressCallback = progressCallback
        )
    }
    
    private suspend fun downloadDASHStream(
        downloadJob: DownloadJob,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult {
        return streamDownloader.downloadDASHWithSession(
            manifestUrl = downloadJob.downloadUrl,
            fileName = fileName,
            sessionSnapshot = downloadJob.sessionSnapshot,
            parallelism = downloadJob.parallelism,
            progressCallback = progressCallback
        )
    }
    
    private fun generateFileName(downloadJob: DownloadJob): String {
        val extension = when (downloadJob.type) {
            DownloadType.PROGRESSIVE -> {
                when {
                    downloadJob.downloadUrl.contains(".mp4") -> ".mp4"
                    downloadJob.downloadUrl.contains(".webm") -> ".webm"
                    downloadJob.downloadUrl.contains(".mov") -> ".mov"
                    downloadJob.downloadUrl.contains(".avi") -> ".avi"
                    downloadJob.downloadUrl.contains(".mp3") -> ".mp3"
                    downloadJob.downloadUrl.contains(".aac") -> ".aac"
                    else -> ".mp4"
                }
            }
            DownloadType.HLS, DownloadType.DASH -> ".mp4"
        }
        
        val baseName = downloadJob.filenameSuggestion
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(50) // Limit filename length
        
        return "$baseName$extension"
    }
    
    fun getDownloadFolder(): String {
        return File(context.getExternalFilesDir(null), "Downloads").absolutePath
    }
    
    fun createDownloadJobFromEntity(
        downloadEntity: video.best.ultravideodownloader.data.model.DownloadEntity
    ): DownloadJob {
        val downloadType = determineDownloadType(downloadEntity.videoUrl)
        val filenameSuggestion = generateFilenameSuggestion(downloadEntity.title, downloadEntity.resolution)
        
        return DownloadJob(
            id = downloadEntity.id,
            downloadUrl = downloadEntity.videoUrl,
            type = downloadType,
            sessionSnapshot = SessionSnapshot.create(),
            filenameSuggestion = filenameSuggestion,
            targetFolder = getDownloadFolder(),
            retryPolicy = video.best.ultravideodownloader.downloader.model.RetryPolicy(),
            parallelism = 3,
            createdAt = downloadEntity.createdAt,
            status = video.best.ultravideodownloader.downloader.model.DownloadStatus.QUEUED
        )
    }
    
    private fun determineDownloadType(url: String): DownloadType {
        return when {
            url.contains(".m3u8") -> DownloadType.HLS
            url.contains(".mpd") -> DownloadType.DASH
            else -> DownloadType.PROGRESSIVE
        }
    }
    
    private fun generateFilenameSuggestion(title: String, quality: String): String {
        val cleanTitle = title.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(50)
        return "${cleanTitle}_${quality}"
    }
}
