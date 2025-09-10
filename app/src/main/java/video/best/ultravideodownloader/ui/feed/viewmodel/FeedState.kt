package video.best.ultravideodownloader.ui.feed.viewmodel

import video.best.ultravideodownloader.ui.feed.model.VideoInfo

sealed class FeedState {
    object Loading : FeedState()
    data class Loaded(
        val videos: List<VideoInfo>,
        val siteName: String,
        val siteDescription: String
    ) : FeedState()
    object Error : FeedState()
    data class VideoSelected(val videoInfo: VideoInfo) : FeedState()
}
