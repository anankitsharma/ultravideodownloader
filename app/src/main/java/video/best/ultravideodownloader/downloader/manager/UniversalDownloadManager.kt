package video.best.ultravideodownloader.downloader.manager

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import video.best.ultravideodownloader.downloader.download.HttpDownloadEngine
import video.best.ultravideodownloader.downloader.download.StreamDownloader
import video.best.ultravideodownloader.downloader.model.DownloadResult
import video.best.ultravideodownloader.downloader.model.MediaType
import video.best.ultravideodownloader.downloader.model.MediaCandidate
import java.io.File

class UniversalDownloadManager(private val context: Context) {
    
    private val httpDownloadEngine = HttpDownloadEngine(context)
    private val streamDownloader = StreamDownloader(context)
    
    suspend fun downloadMedia(
        mediaCandidate: MediaCandidate,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            val fileName = generateFileName(mediaCandidate)
            
            when {
                mediaCandidate.isStream -> {
                    downloadStream(mediaCandidate, fileName, progressCallback)
                }
                else -> {
                    downloadDirectFile(mediaCandidate, fileName, progressCallback)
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
    
    private suspend fun downloadDirectFile(
        mediaCandidate: MediaCandidate,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult {
        return httpDownloadEngine.downloadFile(
            url = mediaCandidate.url,
            fileName = fileName,
            progressCallback = progressCallback
        )
    }
    
    private suspend fun downloadStream(
        mediaCandidate: MediaCandidate,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult {
        return when (mediaCandidate.mediaType) {
            MediaType.STREAM_M3U8 -> {
                streamDownloader.downloadM3U8Stream(
                    playlistUrl = mediaCandidate.url,
                    fileName = fileName,
                    progressCallback = progressCallback
                )
            }
            MediaType.STREAM_MPD -> {
                streamDownloader.downloadMPDStream(
                    manifestUrl = mediaCandidate.url,
                    fileName = fileName,
                    progressCallback = progressCallback
                )
            }
            else -> {
                // Fall back to direct download for unknown stream types
                downloadDirectFile(mediaCandidate, fileName, progressCallback)
            }
        }
    }
    
    private fun generateFileName(mediaCandidate: MediaCandidate): String {
        val baseName = sanitizeFileName(mediaCandidate.title)
        val extension = when (mediaCandidate.mediaType) {
            MediaType.VIDEO_MP4 -> ".mp4"
            MediaType.VIDEO_WEBM -> ".webm"
            MediaType.VIDEO_MOV -> ".mov"
            MediaType.VIDEO_AVI -> ".avi"
            MediaType.VIDEO_MKV -> ".mkv"
            MediaType.VIDEO_FLV -> ".flv"
            MediaType.VIDEO_WMV -> ".wmv"
            MediaType.AUDIO_MP3 -> ".mp3"
            MediaType.AUDIO_AAC -> ".aac"
            MediaType.AUDIO_OGG -> ".ogg"
            MediaType.AUDIO_WAV -> ".wav"
            MediaType.AUDIO_M4A -> ".m4a"
            MediaType.IMAGE_JPG -> ".jpg"
            MediaType.IMAGE_PNG -> ".png"
            MediaType.IMAGE_GIF -> ".gif"
            MediaType.IMAGE_WEBP -> ".webp"
            MediaType.STREAM_M3U8 -> ".m3u8"
            MediaType.STREAM_MPD -> ".mpd"
            MediaType.STREAM_RTMP -> ".rtmp"
            MediaType.UNKNOWN -> ""
        }
        
        return if (baseName.endsWith(extension, ignoreCase = true)) {
            baseName
        } else {
            "$baseName$extension"
        }
    }
    
    private fun sanitizeFileName(fileName: String): String {
        return fileName.replace(Regex("[<>:\"/\\\\|?*]"), "_")
            .replace(Regex("\\s+"), "_")
            .take(100)
    }
    
    suspend fun getFileSize(url: String): Long {
        return httpDownloadEngine.getFileSize(url)
    }
    
    suspend fun validateUrl(url: String): Boolean {
        return try {
            val fileSize = getFileSize(url)
            fileSize >= 0
        } catch (e: Exception) {
            false
        }
    }
}