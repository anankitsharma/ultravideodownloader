package video.best.ultravideodownloader.ui.downloads.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.model.DownloadStatus
import video.best.ultravideodownloader.data.repository.DownloadRepository

class DownloadsViewModel(
    private val downloadRepository: DownloadRepository
) : ViewModel() {
    
    private val _state = MutableLiveData<DownloadsState>()
    val state: LiveData<DownloadsState> = _state
    
    private var currentFilter: DownloadStatus? = null
    
    fun handleIntent(intent: DownloadsIntent) {
        when (intent) {
            is DownloadsIntent.LoadDownloads -> {
                loadDownloads()
            }
            is DownloadsIntent.FilterByStatus -> {
                filterByStatus(intent.status)
            }
            is DownloadsIntent.OnPlayClicked -> {
                handlePlayClicked(intent.download)
            }
            is DownloadsIntent.OnPauseClicked -> {
                handlePauseClicked(intent.download)
            }
            is DownloadsIntent.OnResumeClicked -> {
                handleResumeClicked(intent.download)
            }
            is DownloadsIntent.OnCancelClicked -> {
                handleCancelClicked(intent.download)
            }
            is DownloadsIntent.OnDeleteClicked -> {
                handleDeleteClicked(intent.download)
            }
            is DownloadsIntent.OnHelpClicked -> {
                handleHelpClicked()
            }
        }
    }
    
    private fun loadDownloads() {
        viewModelScope.launch {
            try {
                val flow = if (currentFilter != null) {
                    downloadRepository.getDownloadsByStatus(currentFilter!!)
                } else {
                    downloadRepository.getAllDownloads()
                }
                
                flow.collect { downloads ->
                    if (downloads.isEmpty()) {
                        val message = when (currentFilter) {
                            DownloadStatus.DOWNLOADING -> "No downloads in progress"
                            DownloadStatus.COMPLETED -> "No completed downloads"
                            else -> "No downloads found"
                        }
                        _state.value = DownloadsState.Empty(message)
                    } else {
                        _state.value = DownloadsState.Loaded(downloads)
                    }
                }
            } catch (e: Exception) {
                _state.value = DownloadsState.Error
            }
        }
    }
    
    private fun filterByStatus(status: DownloadStatus?) {
        currentFilter = status
        loadDownloads()
    }
    
    private fun handlePlayClicked(download: DownloadEntity) {
        // TODO: Implement play functionality
        // This would typically open the video in a media player
    }
    
    private fun handlePauseClicked(download: DownloadEntity) {
        viewModelScope.launch {
            val updatedDownload = download.copy(status = DownloadStatus.PAUSED)
            downloadRepository.updateDownload(updatedDownload)
            _state.value = DownloadsState.DownloadUpdated(updatedDownload)
        }
    }
    
    private fun handleResumeClicked(download: DownloadEntity) {
        viewModelScope.launch {
            val updatedDownload = download.copy(status = DownloadStatus.DOWNLOADING)
            downloadRepository.updateDownload(updatedDownload)
            _state.value = DownloadsState.DownloadUpdated(updatedDownload)
        }
    }
    
    private fun handleCancelClicked(download: DownloadEntity) {
        viewModelScope.launch {
            val updatedDownload = download.copy(status = DownloadStatus.CANCELLED)
            downloadRepository.updateDownload(updatedDownload)
            _state.value = DownloadsState.DownloadUpdated(updatedDownload)
        }
    }
    
    private fun handleDeleteClicked(download: DownloadEntity) {
        viewModelScope.launch {
            downloadRepository.deleteDownload(download)
            loadDownloads() // Refresh the list
        }
    }
    
    private fun handleHelpClicked() {
        // TODO: Show help dialog or navigate to help screen
    }
}
