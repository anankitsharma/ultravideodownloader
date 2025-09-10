package video.best.ultravideodownloader.ui.progress.viewmodel

import video.best.ultravideodownloader.data.model.DownloadEntity

sealed class ProgressState {
    object Loading : ProgressState()
    data class Loaded(val downloads: List<DownloadEntity>) : ProgressState()
    data class Error(val message: String) : ProgressState()
    object DownloadUpdated : ProgressState()
}
