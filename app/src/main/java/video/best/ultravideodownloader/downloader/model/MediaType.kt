package video.best.ultravideodownloader.downloader.model

enum class MediaType {
    // Video formats
    VIDEO_MP4,
    VIDEO_WEBM,
    VIDEO_MOV,
    VIDEO_AVI,
    VIDEO_MKV,
    VIDEO_FLV,
    VIDEO_WMV,
    
    // Audio formats
    AUDIO_MP3,
    AUDIO_AAC,
    AUDIO_OGG,
    AUDIO_WAV,
    AUDIO_M4A,
    
    // Image formats
    IMAGE_JPG,
    IMAGE_PNG,
    IMAGE_GIF,
    IMAGE_WEBP,
    
    // Streaming formats
    STREAM_M3U8,
    STREAM_MPD,
    STREAM_RTMP,
    
    UNKNOWN
}

fun MediaType.isVideo(): Boolean {
    return this.name.startsWith("VIDEO_")
}

fun MediaType.isAudio(): Boolean {
    return this.name.startsWith("AUDIO_")
}

fun MediaType.isImage(): Boolean {
    return this.name.startsWith("IMAGE_")
}

fun MediaType.isStream(): Boolean {
    return this.name.startsWith("STREAM_")
}

fun MediaType.getMimeType(): String {
    return when (this) {
        MediaType.VIDEO_MP4 -> "video/mp4"
        MediaType.VIDEO_WEBM -> "video/webm"
        MediaType.VIDEO_MOV -> "video/quicktime"
        MediaType.VIDEO_AVI -> "video/x-msvideo"
        MediaType.VIDEO_MKV -> "video/x-matroska"
        MediaType.VIDEO_FLV -> "video/x-flv"
        MediaType.VIDEO_WMV -> "video/x-ms-wmv"
        
        MediaType.AUDIO_MP3 -> "audio/mpeg"
        MediaType.AUDIO_AAC -> "audio/aac"
        MediaType.AUDIO_OGG -> "audio/ogg"
        MediaType.AUDIO_WAV -> "audio/wav"
        MediaType.AUDIO_M4A -> "audio/mp4"
        
        MediaType.IMAGE_JPG -> "image/jpeg"
        MediaType.IMAGE_PNG -> "image/png"
        MediaType.IMAGE_GIF -> "image/gif"
        MediaType.IMAGE_WEBP -> "image/webp"
        
        MediaType.STREAM_M3U8 -> "application/vnd.apple.mpegurl"
        MediaType.STREAM_MPD -> "application/dash+xml"
        MediaType.STREAM_RTMP -> "application/x-rtmp"
        
        MediaType.UNKNOWN -> "application/octet-stream"
    }
}

fun MediaType.getFileExtension(): String {
    return when (this) {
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
}
