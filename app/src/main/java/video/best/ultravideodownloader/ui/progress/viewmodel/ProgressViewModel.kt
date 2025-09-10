package video.best.ultravideodownloader.ui.progress.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import video.best.ultravideodownloader.data.model.DownloadStatus
import video.best.ultravideodownloader.data.repository.DownloadRepository
import video.best.ultravideodownloader.service.DownloadService
import java.io.File

class ProgressViewModel(
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _state = MutableLiveData<ProgressState>()
    val state: LiveData<ProgressState> = _state

    init {
        observeActiveDownloads()
    }

    fun handleIntent(intent: ProgressIntent) {
        when (intent) {
            is ProgressIntent.LoadActiveDownloads -> {
                loadActiveDownloads()
            }
            is ProgressIntent.PauseDownload -> {
                pauseDownload(intent.downloadId)
            }
            is ProgressIntent.ResumeDownload -> {
                resumeDownload(intent.downloadId)
            }
            is ProgressIntent.CancelDownload -> {
                cancelDownload(intent.downloadId)
            }
            is ProgressIntent.OpenFile -> {
                openFile(intent.downloadId)
            }
            is ProgressIntent.ShowInFolder -> {
                showInFolder(intent.downloadId)
            }
        }
    }

    private fun loadActiveDownloads() {
        viewModelScope.launch {
            _state.value = ProgressState.Loading
            
            try {
                val activeDownloads = downloadRepository.getActiveDownloads()
                _state.value = ProgressState.Loaded(activeDownloads)
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to load downloads: ${e.message}")
            }
        }
    }

    private fun observeActiveDownloads() {
        viewModelScope.launch {
            downloadRepository.observeActiveDownloads().collect { downloads ->
                _state.value = ProgressState.Loaded(downloads)
            }
        }
    }

    private fun pauseDownload(downloadId: String) {
        viewModelScope.launch {
            try {
                downloadRepository.updateDownloadStatus(downloadId, DownloadStatus.PAUSED)
                _state.value = ProgressState.DownloadUpdated
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to pause download: ${e.message}")
            }
        }
    }

    private fun resumeDownload(downloadId: String) {
        viewModelScope.launch {
            try {
                downloadRepository.updateDownloadStatus(downloadId, DownloadStatus.DOWNLOADING)
                // Resume the download service
                // This would typically involve starting the DownloadService
                _state.value = ProgressState.DownloadUpdated
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to resume download: ${e.message}")
            }
        }
    }

    private fun cancelDownload(downloadId: String) {
        viewModelScope.launch {
            try {
                downloadRepository.updateDownloadStatus(downloadId, DownloadStatus.CANCELLED)
                _state.value = ProgressState.DownloadUpdated
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to cancel download: ${e.message}")
            }
        }
    }

    private fun openFile(downloadId: String) {
        viewModelScope.launch {
            try {
                val download = downloadRepository.getDownloadById(downloadId)
                download?.let { downloadEntity ->
                    if (downloadEntity.status == DownloadStatus.COMPLETED && downloadEntity.filePath != null) {
                        val file = File(downloadEntity.filePath)
                        if (file.exists()) {
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.setDataAndType(Uri.fromFile(file), getMimeType(downloadEntity.filePath))
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            // Note: This would need to be called from the Fragment with proper context
                            // For now, we'll just emit a state change
                            _state.value = ProgressState.DownloadUpdated
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to open file: ${e.message}")
            }
        }
    }

    private fun showInFolder(downloadId: String) {
        viewModelScope.launch {
            try {
                val download = downloadRepository.getDownloadById(downloadId)
                download?.let { downloadEntity ->
                    if (downloadEntity.status == DownloadStatus.COMPLETED && downloadEntity.filePath != null) {
                        val file = File(downloadEntity.filePath)
                        if (file.exists()) {
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.setDataAndType(Uri.fromFile(file.parentFile), "resource/folder")
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            // Note: This would need to be called from the Fragment with proper context
                            // For now, we'll just emit a state change
                            _state.value = ProgressState.DownloadUpdated
                        }
                    }
                }
            } catch (e: Exception) {
                _state.value = ProgressState.Error("Failed to show in folder: ${e.message}")
            }
        }
    }

    private fun getMimeType(filePath: String): String {
        return when (filePath.substringAfterLast('.').lowercase()) {
            "mp4" -> "video/mp4"
            "avi" -> "video/x-msvideo"
            "mov" -> "video/quicktime"
            "wmv" -> "video/x-ms-wmv"
            "flv" -> "video/x-flv"
            "webm" -> "video/webm"
            "mkv" -> "video/x-matroska"
            "mp3" -> "audio/mpeg"
            "wav" -> "audio/wav"
            "aac" -> "audio/aac"
            "ogg" -> "audio/ogg"
            else -> "video/*"
        }
    }
}
