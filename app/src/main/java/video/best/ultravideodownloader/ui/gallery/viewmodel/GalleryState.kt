package video.best.ultravideodownloader.ui.gallery.viewmodel

import video.best.ultravideodownloader.data.model.DownloadEntity

sealed class GalleryState {
    object Loading : GalleryState()
    data class Loaded(val downloads: List<DownloadEntity>) : GalleryState()
    object Empty : GalleryState()
    object Error : GalleryState()
    data class DownloadDeleted(val download: DownloadEntity) : GalleryState()
}
