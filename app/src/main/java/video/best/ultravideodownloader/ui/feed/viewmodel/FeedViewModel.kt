package video.best.ultravideodownloader.ui.feed.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import video.best.ultravideodownloader.ui.feed.model.VideoInfo

class FeedViewModel : ViewModel() {
    
    private val _state = MutableLiveData<FeedState>()
    val state: LiveData<FeedState> = _state
    
    // Mock data for demonstration
    private val mockVideos = listOf(
        VideoInfo(
            id = "1",
            title = "Sample Video 1",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "5:30",
            views = "1.2M views",
            uploadDate = "2 days ago"
        ),
        VideoInfo(
            id = "2",
            title = "Sample Video 2",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "3:45",
            views = "850K views",
            uploadDate = "1 week ago"
        ),
        VideoInfo(
            id = "3",
            title = "Sample Video 3",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "7:20",
            views = "2.1M views",
            uploadDate = "3 days ago"
        ),
        VideoInfo(
            id = "4",
            title = "Sample Video 4",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "4:15",
            views = "650K views",
            uploadDate = "5 days ago"
        ),
        VideoInfo(
            id = "5",
            title = "Sample Video 5",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "6:10",
            views = "1.8M views",
            uploadDate = "1 day ago"
        ),
        VideoInfo(
            id = "6",
            title = "Sample Video 6",
            thumbnailUrl = "https://via.placeholder.com/300x200",
            duration = "2:55",
            views = "420K views",
            uploadDate = "4 days ago"
        )
    )
    
    fun handleIntent(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.LoadVideos -> {
                loadVideos()
            }
            is FeedIntent.OnVideoSelected -> {
                handleVideoSelected(intent.videoInfo)
            }
            is FeedIntent.RefreshVideos -> {
                loadVideos()
            }
        }
    }
    
    private fun loadVideos() {
        _state.value = FeedState.Loading
        
        // Simulate loading delay
        _state.value = if (mockVideos.isNotEmpty()) {
            FeedState.Loaded(
                videos = mockVideos,
                siteName = "Sample Platform",
                siteDescription = "Browse videos from this platform"
            )
        } else {
            FeedState.Error
        }
    }
    
    private fun handleVideoSelected(videoInfo: VideoInfo) {
        _state.value = FeedState.VideoSelected(videoInfo)
    }
}
