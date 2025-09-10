package video.best.ultravideodownloader.downloader.universal

import video.best.ultravideodownloader.downloader.model.MediaCandidate
import video.best.ultravideodownloader.downloader.model.MediaType
import java.util.UUID
import java.util.regex.Pattern

class HtmlMediaScanner {
    
    fun scanForMedia(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Scan for video tags
        candidates.addAll(scanForVideoTags(html, baseUrl))
        
        // Scan for audio tags
        candidates.addAll(scanForAudioTags(html, baseUrl))
        
        // Scan for source tags
        candidates.addAll(scanForSourceTags(html, baseUrl))
        
        // Scan for embedded media
        candidates.addAll(scanForEmbeddedMedia(html, baseUrl))
        
        // Scan for background videos
        candidates.addAll(scanForBackgroundVideos(html, baseUrl))
        
        // Scan for data attributes
        candidates.addAll(scanForDataAttributes(html, baseUrl))
        
        return candidates.distinctBy { it.url }
    }
    
    private fun scanForVideoTags(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for <video> tags with src attribute
        val videoPattern = Pattern.compile(
            "<video[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = videoPattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(1)
            if (src != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val title = extractTitleFromVideoTag(html, matcher.start())
                val thumbnail = extractThumbnailFromVideoTag(html, matcher.start())
                
                candidates.add(createMediaCandidate(fullUrl, title, thumbnail, MediaType.VIDEO_MP4))
            }
        }
        
        return candidates
    }
    
    private fun scanForAudioTags(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for <audio> tags with src attribute
        val audioPattern = Pattern.compile(
            "<audio[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = audioPattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(1)
            if (src != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val title = extractTitleFromAudioTag(html, matcher.start())
                
                candidates.add(createMediaCandidate(fullUrl, title, "", MediaType.AUDIO_MP3))
            }
        }
        
        return candidates
    }
    
    private fun scanForSourceTags(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for <source> tags
        val sourcePattern = Pattern.compile(
            "<source[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*type\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = sourcePattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(1)
            val type = matcher.group(2)
            
            if (src != null && type != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val mediaType = determineMediaTypeFromMimeType(type)
                val title = extractTitleFromSourceTag(html, matcher.start())
                
                candidates.add(createMediaCandidate(fullUrl, title, "", mediaType))
            }
        }
        
        return candidates
    }
    
    private fun scanForEmbeddedMedia(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for embedded videos (iframe, embed, object)
        val embedPattern = Pattern.compile(
            "<(iframe|embed|object)[^>]*src\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = embedPattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(2)
            if (src != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val title = extractTitleFromEmbedTag(html, matcher.start())
                
                // Check if it's a known video platform
                if (isVideoPlatform(fullUrl)) {
                    candidates.add(createMediaCandidate(fullUrl, title, "", MediaType.VIDEO_MP4))
                }
            }
        }
        
        return candidates
    }
    
    private fun scanForBackgroundVideos(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for CSS background videos
        val backgroundPattern = Pattern.compile(
            "background[^:]*:.*url\\([\"']?([^\"')\\)]+\\.(mp4|webm|mov|avi)[\"']?\\)",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = backgroundPattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(1)
            if (src != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val extension = matcher.group(2)?.lowercase()
                val mediaType = when (extension) {
                    "mp4" -> MediaType.VIDEO_MP4
                    "webm" -> MediaType.VIDEO_WEBM
                    "mov" -> MediaType.VIDEO_MOV
                    "avi" -> MediaType.VIDEO_AVI
                    else -> MediaType.VIDEO_MP4
                }
                
                candidates.add(createMediaCandidate(fullUrl, "Background Video", "", mediaType))
            }
        }
        
        return candidates
    }
    
    private fun scanForDataAttributes(html: String, baseUrl: String): List<MediaCandidate> {
        val candidates = mutableListOf<MediaCandidate>()
        
        // Pattern for data attributes containing media URLs
        val dataPattern = Pattern.compile(
            "data-[^=]*=\\s*[\"']([^\"']*\\.(mp4|webm|mov|avi|mp3|aac|ogg|wav|jpg|jpeg|png|gif|webp|m3u8|mpd)[^\"']*)[\"']",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = dataPattern.matcher(html)
        while (matcher.find()) {
            val src = matcher.group(1)
            if (src != null) {
                val fullUrl = resolveUrl(src, baseUrl)
                val extension = matcher.group(2)?.lowercase()
                val mediaType = determineMediaTypeFromExtension(extension ?: "")
                
                if (mediaType != MediaType.UNKNOWN) {
                    candidates.add(createMediaCandidate(fullUrl, "Data Media", "", mediaType))
                }
            }
        }
        
        return candidates
    }
    
    private fun createMediaCandidate(
        url: String,
        title: String,
        thumbnail: String,
        mediaType: MediaType
    ): MediaCandidate {
        return MediaCandidate(
            id = UUID.randomUUID().toString(),
            title = title.ifEmpty { "Media File" },
            url = url,
            thumbnailUrl = thumbnail,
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
    
    private fun resolveUrl(url: String, baseUrl: String): String {
        return when {
            url.startsWith("http://") || url.startsWith("https://") -> url
            url.startsWith("//") -> "https:$url"
            url.startsWith("/") -> {
                val base = baseUrl.substringBefore("://") + "://" + baseUrl.substringAfter("://").substringBefore("/")
                "$base$url"
            }
            else -> {
                val base = baseUrl.substringBeforeLast("/")
                "$base/$url"
            }
        }
    }
    
    private fun extractTitleFromVideoTag(html: String, startIndex: Int): String {
        return extractAttributeFromTag(html, startIndex, "title") ?: "Video"
    }
    
    private fun extractThumbnailFromVideoTag(html: String, startIndex: Int): String {
        return extractAttributeFromTag(html, startIndex, "poster") ?: ""
    }
    
    private fun extractTitleFromAudioTag(html: String, startIndex: Int): String {
        return extractAttributeFromTag(html, startIndex, "title") ?: "Audio"
    }
    
    private fun extractTitleFromSourceTag(html: String, startIndex: Int): String {
        return extractAttributeFromTag(html, startIndex, "title") ?: "Source"
    }
    
    private fun extractTitleFromEmbedTag(html: String, startIndex: Int): String {
        return extractAttributeFromTag(html, startIndex, "title") ?: "Embedded Media"
    }
    
    private fun extractAttributeFromTag(html: String, startIndex: Int, attribute: String): String? {
        val tagEnd = html.indexOf('>', startIndex)
        if (tagEnd == -1) return null
        
        val tagContent = html.substring(startIndex, tagEnd)
        val pattern = Pattern.compile("$attribute\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(tagContent)
        
        return if (matcher.find()) matcher.group(1) else null
    }
    
    private fun determineMediaTypeFromMimeType(mimeType: String): MediaType {
        return when {
            mimeType.contains("video/mp4") -> MediaType.VIDEO_MP4
            mimeType.contains("video/webm") -> MediaType.VIDEO_WEBM
            mimeType.contains("video/quicktime") -> MediaType.VIDEO_MOV
            mimeType.contains("video/x-msvideo") -> MediaType.VIDEO_AVI
            mimeType.contains("video/x-matroska") -> MediaType.VIDEO_MKV
            mimeType.contains("video/x-flv") -> MediaType.VIDEO_FLV
            mimeType.contains("video/x-ms-wmv") -> MediaType.VIDEO_WMV
            
            mimeType.contains("audio/mpeg") -> MediaType.AUDIO_MP3
            mimeType.contains("audio/aac") -> MediaType.AUDIO_AAC
            mimeType.contains("audio/ogg") -> MediaType.AUDIO_OGG
            mimeType.contains("audio/wav") -> MediaType.AUDIO_WAV
            mimeType.contains("audio/mp4") -> MediaType.AUDIO_M4A
            
            mimeType.contains("image/jpeg") -> MediaType.IMAGE_JPG
            mimeType.contains("image/png") -> MediaType.IMAGE_PNG
            mimeType.contains("image/gif") -> MediaType.IMAGE_GIF
            mimeType.contains("image/webp") -> MediaType.IMAGE_WEBP
            
            mimeType.contains("application/vnd.apple.mpegurl") -> MediaType.STREAM_M3U8
            mimeType.contains("application/dash+xml") -> MediaType.STREAM_MPD
            
            else -> MediaType.UNKNOWN
        }
    }
    
    private fun determineMediaTypeFromExtension(extension: String): MediaType {
        return when (extension.lowercase()) {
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
    
    private fun isVideoPlatform(url: String): Boolean {
        val platforms = listOf(
            "youtube.com", "youtu.be", "vimeo.com", "dailymotion.com",
            "facebook.com", "instagram.com", "tiktok.com", "twitter.com"
        )
        return platforms.any { url.contains(it, ignoreCase = true) }
    }
}