package video.best.ultravideodownloader.ui.gallery.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.repository.DownloadRepository

class GalleryViewModel(
    private val downloadRepository: DownloadRepository
) : ViewModel() {
    
    private val _state = MutableLiveData<GalleryState>()
    val state: LiveData<GalleryState> = _state
    
    fun handleIntent(intent: GalleryIntent) {
        when (intent) {
            is GalleryIntent.LoadCompletedDownloads -> {
                loadCompletedDownloads()
            }
            is GalleryIntent.OnPlayClicked -> {
                handlePlayClicked(intent.download)
            }
            is GalleryIntent.OnShareClicked -> {
                handleShareClicked(intent.download)
            }
            is GalleryIntent.OnDeleteClicked -> {
                handleDeleteClicked(intent.download)
            }
        }
    }
    
    private fun loadCompletedDownloads() {
        viewModelScope.launch {
            try {
                downloadRepository.getCompletedDownloads().collect { downloads ->
                    if (downloads.isEmpty()) {
                        _state.value = GalleryState.Empty
                    } else {
                        _state.value = GalleryState.Loaded(downloads)
                    }
                }
            } catch (e: Exception) {
                _state.value = GalleryState.Error
            }
        }
    }
    
    private fun handlePlayClicked(download: DownloadEntity) {
        // TODO: Implement play functionality
        // This would typically open the video in a media player
    }
    
    private fun handleShareClicked(download: DownloadEntity) {
        // TODO: Implement share functionality
        // This would typically open the system share dialog
    }
    
    private fun handleDeleteClicked(download: DownloadEntity) {
        viewModelScope.launch {
            downloadRepository.deleteDownload(download)
            _state.value = GalleryState.DownloadDeleted(download)
        }
    }
}
