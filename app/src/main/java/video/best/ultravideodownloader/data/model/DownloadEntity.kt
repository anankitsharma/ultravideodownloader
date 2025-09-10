package video.best.ultravideodownloader.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val filePath: String?,
    val fileSize: Long,
    val resolution: String,
    val status: DownloadStatus,
    val progress: Int,
    val createdAt: Date,
    val completedAt: Date?,
    val source: String
)

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}
