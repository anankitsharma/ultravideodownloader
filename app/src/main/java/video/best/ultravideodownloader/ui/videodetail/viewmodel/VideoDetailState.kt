package video.best.ultravideodownloader.ui.videodetail.viewmodel

import video.best.ultravideodownloader.ui.videodetail.model.ResolutionOption

sealed class VideoDetailState {
    object Loading : VideoDetailState()
    data class Loaded(
        val title: String,
        val thumbnailUrl: String,
        val duration: String,
        val views: String,
        val resolutionOptions: List<ResolutionOption>,
        val selectedResolution: ResolutionOption?
    ) : VideoDetailState()
    object Error : VideoDetailState()
    object DownloadStarted : VideoDetailState()
}
