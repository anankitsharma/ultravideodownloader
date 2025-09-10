package video.best.ultravideodownloader.downloader.model

data class DownloadResult(
    val success: Boolean,
    val filePath: String?,
    val fileSize: Long = 0L,
    val error: String? = null
)
