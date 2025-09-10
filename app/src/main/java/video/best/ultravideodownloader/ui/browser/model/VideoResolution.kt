package video.best.ultravideodownloader.ui.browser.model

data class VideoResolution(
    val label: String,
    val url: String,
    val mimeType: String,
    val sizeBytes: Long? = null
)

data class VideoItem(
    val id: String,
    val title: String,
    val thumbnailUrl: String,
    val sourceUrl: String,
    val duration: String? = null,
    val fileSize: String? = null,
    val qualities: List<VideoQuality> = emptyList(),
    val platform: String? = null,
    val isDownloaded: Boolean = false
)

data class VideoQuality(
    val label: String,
    val url: String,
    val mimeType: String,
    val fileSize: Long? = null,
    val resolution: String? = null
)
