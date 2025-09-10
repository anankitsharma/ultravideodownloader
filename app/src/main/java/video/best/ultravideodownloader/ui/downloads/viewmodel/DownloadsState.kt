package video.best.ultravideodownloader.ui.downloads.viewmodel

import video.best.ultravideodownloader.data.model.DownloadEntity

sealed class DownloadsState {
    object Loading : DownloadsState()
    data class Loaded(val downloads: List<DownloadEntity>) : DownloadsState()
    data class Empty(val message: String) : DownloadsState()
    object Error : DownloadsState()
    data class DownloadUpdated(val download: DownloadEntity) : DownloadsState()
}
