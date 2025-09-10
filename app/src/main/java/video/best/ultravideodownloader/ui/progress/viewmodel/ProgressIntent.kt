package video.best.ultravideodownloader.ui.progress.viewmodel

sealed class ProgressIntent {
    object LoadActiveDownloads : ProgressIntent()
    data class PauseDownload(val downloadId: String) : ProgressIntent()
    data class ResumeDownload(val downloadId: String) : ProgressIntent()
    data class CancelDownload(val downloadId: String) : ProgressIntent()
    data class OpenFile(val downloadId: String) : ProgressIntent()
    data class ShowInFolder(val downloadId: String) : ProgressIntent()
}
