package video.best.ultravideodownloader.downloader.model

data class MediaCandidate(
    val id: String,
    val title: String,
    val url: String,
    val thumbnailUrl: String,
    val mediaType: MediaType,
    val fileSize: Long?,
    val duration: Long?,
    val quality: String?,
    val isStream: Boolean = false,
    val isDirectDownload: Boolean = true
)
