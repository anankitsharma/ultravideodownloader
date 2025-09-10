package video.best.ultravideodownloader.data.repository

import kotlinx.coroutines.flow.Flow
import video.best.ultravideodownloader.data.dao.DownloadDao
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.model.DownloadStatus
import java.util.Date
import java.util.UUID

class DownloadRepository(
    private val downloadDao: DownloadDao
) {
    
    fun getAllDownloads(): Flow<List<DownloadEntity>> = downloadDao.getAllDownloads()
    
    fun getDownloadsByStatus(status: DownloadStatus): Flow<List<DownloadEntity>> = 
        downloadDao.getDownloadsByStatus(status)
    
    fun getCompletedDownloads(): Flow<List<DownloadEntity>> = downloadDao.getCompletedDownloads()
    
    fun observeActiveDownloads(): Flow<List<DownloadEntity>> = downloadDao.getActiveDownloads()
    
    fun observeHistory(): Flow<List<DownloadEntity>> = downloadDao.getHistoryDownloads()
    
    suspend fun getActiveDownloads(): List<DownloadEntity> = downloadDao.getActiveDownloadsSync()
    
    suspend fun getDownloadById(id: String): DownloadEntity? = downloadDao.getDownloadById(id)
    
    suspend fun insertDownload(download: DownloadEntity) = downloadDao.insertDownload(download)
    
    suspend fun updateDownload(download: DownloadEntity) = downloadDao.updateDownload(download)
    
    suspend fun deleteDownload(download: DownloadEntity) = downloadDao.deleteDownload(download)
    
    suspend fun deleteDownloadById(id: String) = downloadDao.deleteDownloadById(id)
    
    suspend fun updateDownloadProgress(id: String, status: DownloadStatus, progress: Int) =
        downloadDao.updateDownloadProgress(id, status, progress)
    
    suspend fun updateDownloadStatus(id: String, status: DownloadStatus) =
        downloadDao.updateDownloadStatus(id, status)
    
    suspend fun completeDownload(id: String, filePath: String) {
        val completedAt = System.currentTimeMillis()
        downloadDao.completeDownload(id, DownloadStatus.COMPLETED, filePath, completedAt)
    }
    
    suspend fun enqueueDownload(
        title: String,
        thumbnailUrl: String,
        videoUrl: String,
        resolution: String,
        fileSize: Long,
        source: String
    ): String {
        val id = UUID.randomUUID().toString()
        val download = DownloadEntity(
            id = id,
            title = title,
            thumbnailUrl = thumbnailUrl,
            videoUrl = videoUrl,
            filePath = null,
            fileSize = fileSize,
            resolution = resolution,
            status = DownloadStatus.QUEUED,
            progress = 0,
            createdAt = Date(),
            completedAt = null,
            source = source
        )
        insertDownload(download)
        return id
    }
    
    suspend fun createDownload(
        title: String,
        thumbnailUrl: String,
        videoUrl: String,
        resolution: String,
        fileSize: Long,
        source: String
    ): String {
        val id = UUID.randomUUID().toString()
        val download = DownloadEntity(
            id = id,
            title = title,
            thumbnailUrl = thumbnailUrl,
            videoUrl = videoUrl,
            filePath = null,
            fileSize = fileSize,
            resolution = resolution,
            status = DownloadStatus.QUEUED,
            progress = 0,
            createdAt = Date(),
            completedAt = null,
            source = source
        )
        insertDownload(download)
        return id
    }
}
