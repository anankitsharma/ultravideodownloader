package video.best.ultravideodownloader.downloader.model

import java.util.Date

data class DownloadJob(
    val id: String,
    val downloadUrl: String,
    val type: DownloadType,
    val sessionSnapshot: SessionSnapshot,
    val filenameSuggestion: String,
    val targetFolder: String,
    val retryPolicy: RetryPolicy = RetryPolicy(),
    val parallelism: Int = 3,
    val createdAt: Date = Date(),
    val status: DownloadStatus = DownloadStatus.QUEUED
)

enum class DownloadType {
    PROGRESSIVE,
    HLS,
    DASH
}

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class RetryPolicy(
    val maxRetries: Int = 3,
    val backoffMultiplier: Double = 2.0,
    val initialDelayMs: Long = 1000L
)
