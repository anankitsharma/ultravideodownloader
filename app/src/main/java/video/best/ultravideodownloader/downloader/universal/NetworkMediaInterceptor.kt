package video.best.ultravideodownloader.downloader.universal

import android.webkit.WebView
import video.best.ultravideodownloader.downloader.model.MediaCandidate
import video.best.ultravideodownloader.downloader.model.MediaType
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class NetworkMediaInterceptor {
    
    private val interceptedMedia = ConcurrentHashMap<String, MediaCandidate>()
    
    fun interceptMediaRequests(webView: WebView): List<MediaCandidate> {
        // This would be implemented with a custom WebViewClient that intercepts network requests
        // For now, we'll return the already intercepted media
        return interceptedMedia.values.toList()
    }
    
    fun getInterceptedMedia(): List<MediaCandidate> {
        return interceptedMedia.values.toList()
    }
    
    fun addInterceptedMedia(url: String, mimeType: String? = null, title: String? = null) {
        if (isMediaUrl(url)) {
            val mediaType = determineMediaTypeFromUrl(url, mimeType)
            val candidate = MediaCandidate(
                id = UUID.randomUUID().toString(),
                title = title ?: extractTitleFromUrl(url),
                url = url,
                thumbnailUrl = "",
                mediaType = mediaType,
                fileSize = null,
                duration = null,
                quality = null,
                isStream = when (mediaType) {
                    MediaType.STREAM_M3U8, MediaType.STREAM_MPD, MediaType.STREAM_RTMP -> true
                    else -> false
                },
                isDirectDownload = when (mediaType) {
                    MediaType.STREAM_M3U8, MediaType.STREAM_MPD, MediaType.STREAM_RTMP -> false
                    else -> true
                }
            )
            
            interceptedMedia[url] = candidate
        }
    }
    
    fun clearInterceptedMedia() {
        interceptedMedia.clear()
    }
    
    private fun isMediaUrl(url: String): Boolean {
        val mediaExtensions = listOf(
            ".mp4", ".webm", ".mov", ".avi", ".mkv", ".flv", ".wmv",
            ".mp3", ".aac", ".ogg", ".wav", ".m4a",
            ".jpg", ".jpeg", ".png", ".gif", ".webp",
            ".m3u8", ".mpd"
        )
        
        val mediaKeywords = listOf(
            "video", "audio", "media", "stream", "playlist",
            "hls", "dash", "m3u8", "mpd", "segment"
        )
        
        val urlLower = url.lowercase()
        
        return mediaExtensions.any { urlLower.contains(it) } ||
                mediaKeywords.any { urlLower.contains(it) } ||
                isMediaMimeType(url)
    }
    
    private fun isMediaMimeType(url: String): Boolean {
        // Check for common media MIME types in URLs
        val mediaMimeTypes = listOf(
            "video/", "audio/", "image/",
            "application/vnd.apple.mpegurl", // HLS
            "application/dash+xml" // DASH
        )
        
        return mediaMimeTypes.any { url.contains(it, ignoreCase = true) }
    }
    
    private fun determineMediaTypeFromUrl(url: String, mimeType: String?): MediaType {
        // First try to determine from MIME type if available
        mimeType?.let { mime ->
            val mediaType = determineMediaTypeFromMimeType(mime)
            if (mediaType != MediaType.UNKNOWN) {
                return mediaType
            }
        }
        
        // Fall back to URL extension
        return determineMediaTypeFromExtension(url)
    }
    
    private fun determineMediaTypeFromMimeType(mimeType: String): MediaType {
        return when {
            mimeType.startsWith("video/mp4") -> MediaType.VIDEO_MP4
            mimeType.startsWith("video/webm") -> MediaType.VIDEO_WEBM
            mimeType.startsWith("video/quicktime") -> MediaType.VIDEO_MOV
            mimeType.startsWith("video/x-msvideo") -> MediaType.VIDEO_AVI
            mimeType.startsWith("video/x-matroska") -> MediaType.VIDEO_MKV
            mimeType.startsWith("video/x-flv") -> MediaType.VIDEO_FLV
            mimeType.startsWith("video/x-ms-wmv") -> MediaType.VIDEO_WMV
            
            mimeType.startsWith("audio/mpeg") -> MediaType.AUDIO_MP3
            mimeType.startsWith("audio/aac") -> MediaType.AUDIO_AAC
            mimeType.startsWith("audio/ogg") -> MediaType.AUDIO_OGG
            mimeType.startsWith("audio/wav") -> MediaType.AUDIO_WAV
            mimeType.startsWith("audio/mp4") -> MediaType.AUDIO_M4A
            
            mimeType.startsWith("image/jpeg") -> MediaType.IMAGE_JPG
            mimeType.startsWith("image/png") -> MediaType.IMAGE_PNG
            mimeType.startsWith("image/gif") -> MediaType.IMAGE_GIF
            mimeType.startsWith("image/webp") -> MediaType.IMAGE_WEBP
            
            mimeType.contains("application/vnd.apple.mpegurl") -> MediaType.STREAM_M3U8
            mimeType.contains("application/dash+xml") -> MediaType.STREAM_MPD
            
            else -> MediaType.UNKNOWN
        }
    }
    
    private fun determineMediaTypeFromExtension(url: String): MediaType {
        val extension = url.substringAfterLast(".", "").lowercase()
        
        return when (extension) {
            "mp4" -> MediaType.VIDEO_MP4
            "webm" -> MediaType.VIDEO_WEBM
            "mov" -> MediaType.VIDEO_MOV
            "avi" -> MediaType.VIDEO_AVI
            "mkv" -> MediaType.VIDEO_MKV
            "flv" -> MediaType.VIDEO_FLV
            "wmv" -> MediaType.VIDEO_WMV
            
            "mp3" -> MediaType.AUDIO_MP3
            "aac" -> MediaType.AUDIO_AAC
            "ogg" -> MediaType.AUDIO_OGG
            "wav" -> MediaType.AUDIO_WAV
            "m4a" -> MediaType.AUDIO_M4A
            
            "jpg", "jpeg" -> MediaType.IMAGE_JPG
            "png" -> MediaType.IMAGE_PNG
            "gif" -> MediaType.IMAGE_GIF
            "webp" -> MediaType.IMAGE_WEBP
            
            "m3u8" -> MediaType.STREAM_M3U8
            "mpd" -> MediaType.STREAM_MPD
            
            else -> MediaType.UNKNOWN
        }
    }
    
    private fun extractTitleFromUrl(url: String): String {
        return try {
            val fileName = url.substringAfterLast("/").substringBefore("?")
            if (fileName.isNotEmpty()) fileName else "Media File"
        } catch (e: Exception) {
            "Media File"
        }
    }
}