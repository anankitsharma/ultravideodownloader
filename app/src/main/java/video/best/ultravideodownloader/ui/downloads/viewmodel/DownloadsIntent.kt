package video.best.ultravideodownloader.ui.downloads.viewmodel

import video.best.ultravideodownloader.data.model.DownloadEntity
import video.best.ultravideodownloader.data.model.DownloadStatus

sealed class DownloadsIntent {
    object LoadDownloads : DownloadsIntent()
    data class FilterByStatus(val status: DownloadStatus?) : DownloadsIntent()
    data class OnPlayClicked(val download: DownloadEntity) : DownloadsIntent()
    data class OnPauseClicked(val download: DownloadEntity) : DownloadsIntent()
    data class OnResumeClicked(val download: DownloadEntity) : DownloadsIntent()
    data class OnCancelClicked(val download: DownloadEntity) : DownloadsIntent()
    data class OnDeleteClicked(val download: DownloadEntity) : DownloadsIntent()
    object OnHelpClicked : DownloadsIntent()
}
