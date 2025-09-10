package video.best.ultravideodownloader.ui.videodetail.viewmodel

import video.best.ultravideodownloader.ui.videodetail.model.ResolutionOption

sealed class VideoDetailIntent {
    object LoadVideoDetails : VideoDetailIntent()
    data class OnResolutionSelected(val resolutionOption: ResolutionOption) : VideoDetailIntent()
    object OnDownloadClicked : VideoDetailIntent()
}
