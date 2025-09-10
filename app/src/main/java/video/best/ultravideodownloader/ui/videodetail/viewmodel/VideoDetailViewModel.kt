package video.best.ultravideodownloader.ui.videodetail.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import video.best.ultravideodownloader.ui.videodetail.model.ResolutionOption

class VideoDetailViewModel : ViewModel() {
    
    private val _state = MutableLiveData<VideoDetailState>()
    val state: LiveData<VideoDetailState> = _state
    
    private var selectedResolution: ResolutionOption? = null
    
    // Mock data for demonstration
    private val mockResolutionOptions = listOf(
        ResolutionOption(
            id = "720p",
            resolution = "720p",
            fileSize = "45.2 MB",
            isAvailable = true
        ),
        ResolutionOption(
            id = "480p",
            resolution = "480p",
            fileSize = "28.7 MB",
            isAvailable = true
        ),
        ResolutionOption(
            id = "360p",
            resolution = "360p",
            fileSize = "18.3 MB",
            isAvailable = true
        )
    )
    
    fun handleIntent(intent: VideoDetailIntent) {
        when (intent) {
            is VideoDetailIntent.LoadVideoDetails -> {
                loadVideoDetails()
            }
            is VideoDetailIntent.OnResolutionSelected -> {
                handleResolutionSelected(intent.resolutionOption)
            }
            is VideoDetailIntent.OnDownloadClicked -> {
                handleDownloadClicked()
            }
        }
    }
    
    private fun loadVideoDetails() {
        _state.value = VideoDetailState.Loaded(
            title = "Sample Video Title",
            thumbnailUrl = "https://via.placeholder.com/400x300",
            duration = "5:30",
            views = "1.2M views",
            resolutionOptions = mockResolutionOptions,
            selectedResolution = selectedResolution
        )
    }
    
    private fun handleResolutionSelected(resolutionOption: ResolutionOption) {
        selectedResolution = resolutionOption
        loadVideoDetails() // Refresh state with new selection
    }
    
    private fun handleDownloadClicked() {
        if (selectedResolution != null) {
            _state.value = VideoDetailState.DownloadStarted
            // TODO: Start actual download process
        }
    }
}
