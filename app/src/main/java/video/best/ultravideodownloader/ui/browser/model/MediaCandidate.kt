package video.best.ultravideodownloader.ui.browser.model

import video.best.ultravideodownloader.downloader.model.SessionSnapshot

data class MediaCandidate(
    val id: String,
    val title: String,
    val thumbnailUrl: String,
    val sourceUrl: String,
    val resolutions: List<VideoResolution>,
    val boundingRect: BoundingRect? = null,
    val isFullscreen: Boolean = false,
    val sessionSnapshot: SessionSnapshot? = null
)