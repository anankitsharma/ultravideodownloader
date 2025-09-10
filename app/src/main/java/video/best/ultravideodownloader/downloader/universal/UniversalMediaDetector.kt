package video.best.ultravideodownloader.downloader.universal

import android.webkit.WebView
import video.best.ultravideodownloader.downloader.model.MediaCandidate
import video.best.ultravideodownloader.downloader.model.MediaType
import video.best.ultravideodownloader.downloader.universal.HtmlMediaScanner
import video.best.ultravideodownloader.downloader.universal.JavaScriptMediaDetector
import video.best.ultravideodownloader.downloader.universal.NetworkMediaInterceptor
import java.util.UUID

class UniversalMediaDetector {
    
    private val htmlScanner = HtmlMediaScanner()
    private val jsDetector = JavaScriptMediaDetector()
    private val networkInterceptor = NetworkMediaInterceptor()
    
    /**
     * Detect all possible media from a web page using multiple methods
     */
    fun detectMediaFromWebPage(webView: WebView, callback: (List<MediaCandidate>) -> Unit) {
        // Method 1: HTML parsing
        webView.evaluateJavascript("document.documentElement.outerHTML") { html ->
            val htmlCandidates = htmlScanner.scanForMedia(html, webView.url ?: "")
            
            // Method 2: JavaScript injection for dynamic content
            jsDetector.injectDetectionScript(webView) { jsCandidates ->
                // Method 3: Network request interception
                val networkCandidates = networkInterceptor.getInterceptedMedia()
                
                // Combine and deduplicate results
                val allCandidates = combineAndDeduplicateCandidates(
                    htmlCandidates, jsCandidates, networkCandidates
                )
                
                callback(allCandidates)
            }
        }
    }
    
    /**
     * Detect media from a specific URL
     */
    fun detectMediaFromUrl(url: String): List<MediaCandidate> {
        return when {
            isDirectMediaUrl(url) -> listOf(createDirectMediaCandidate(url))
            else -> emptyList()
        }
    }
    
    /**
     * Detect media from HTML content
     */
    fun detectMediaFromHtml(html: String, baseUrl: String): List<MediaCandidate> {
        return htmlScanner.scanForMedia(html, baseUrl)
    }
    
    private fun combineAndDeduplicateCandidates(
        htmlCandidates: List<MediaCandidate>,
        jsCandidates: List<MediaCandidate>,
        networkCandidates: List<MediaCandidate>
    ): List<MediaCandidate> {
        val allCandidates = mutableListOf<MediaCandidate>()
        val seenUrls = mutableSetOf<String>()
        
        // Add candidates from all sources, avoiding duplicates
        (htmlCandidates + jsCandidates + networkCandidates).forEach { candidate ->
            if (!seenUrls.contains(candidate.url)) {
                seenUrls.add(candidate.url)
                allCandidates.add(candidate)
            }
        }
        
        return allCandidates
    }
    
    private fun isDirectMediaUrl(url: String): Boolean {
        val mediaExtensions = listOf(
            ".mp4", ".webm", ".mov", ".avi", ".mkv", ".flv", ".wmv",
            ".mp3", ".aac", ".ogg", ".wav", ".m4a",
            ".jpg", ".jpeg", ".png", ".gif", ".webp",
            ".m3u8", ".mpd"
        )
        
        return mediaExtensions.any { url.contains(it, ignoreCase = true) }
    }
    
    private fun createDirectMediaCandidate(url: String): MediaCandidate {
        val mediaType = determineMediaType(url)
        val title = extractTitleFromUrl(url)
        
        return MediaCandidate(
            id = UUID.randomUUID().toString(),
            title = title,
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
    }
    
    private fun determineMediaType(url: String): MediaType {
        return when {
            url.contains(".mp4", ignoreCase = true) -> MediaType.VIDEO_MP4
            url.contains(".webm", ignoreCase = true) -> MediaType.VIDEO_WEBM
            url.contains(".mov", ignoreCase = true) -> MediaType.VIDEO_MOV
            url.contains(".avi", ignoreCase = true) -> MediaType.VIDEO_AVI
            url.contains(".mkv", ignoreCase = true) -> MediaType.VIDEO_MKV
            url.contains(".flv", ignoreCase = true) -> MediaType.VIDEO_FLV
            url.contains(".wmv", ignoreCase = true) -> MediaType.VIDEO_WMV
            
            url.contains(".mp3", ignoreCase = true) -> MediaType.AUDIO_MP3
            url.contains(".aac", ignoreCase = true) -> MediaType.AUDIO_AAC
            url.contains(".ogg", ignoreCase = true) -> MediaType.AUDIO_OGG
            url.contains(".wav", ignoreCase = true) -> MediaType.AUDIO_WAV
            url.contains(".m4a", ignoreCase = true) -> MediaType.AUDIO_M4A
            
            url.contains(".jpg", ignoreCase = true) || url.contains(".jpeg", ignoreCase = true) -> MediaType.IMAGE_JPG
            url.contains(".png", ignoreCase = true) -> MediaType.IMAGE_PNG
            url.contains(".gif", ignoreCase = true) -> MediaType.IMAGE_GIF
            url.contains(".webp", ignoreCase = true) -> MediaType.IMAGE_WEBP
            
            url.contains(".m3u8", ignoreCase = true) -> MediaType.STREAM_M3U8
            url.contains(".mpd", ignoreCase = true) -> MediaType.STREAM_MPD
            url.contains("rtmp://", ignoreCase = true) -> MediaType.STREAM_RTMP
            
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