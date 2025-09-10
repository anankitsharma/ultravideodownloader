package video.best.ultravideodownloader.ui.feed.viewmodel

import video.best.ultravideodownloader.ui.feed.model.VideoInfo

sealed class FeedIntent {
    object LoadVideos : FeedIntent()
    data class OnVideoSelected(val videoInfo: VideoInfo) : FeedIntent()
    object RefreshVideos : FeedIntent()
}
