package video.best.ultravideodownloader.ui.gallery.viewmodel

import video.best.ultravideodownloader.data.model.DownloadEntity

sealed class GalleryIntent {
    object LoadCompletedDownloads : GalleryIntent()
    data class OnPlayClicked(val download: DownloadEntity) : GalleryIntent()
    data class OnShareClicked(val download: DownloadEntity) : GalleryIntent()
    data class OnDeleteClicked(val download: DownloadEntity) : GalleryIntent()
}
