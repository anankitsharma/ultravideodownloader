package video.best.ultravideodownloader.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import video.best.ultravideodownloader.data.database.AppDatabase
import video.best.ultravideodownloader.data.repository.DownloadRepository
import video.best.ultravideodownloader.ui.browser.viewmodel.BrowserViewModel
import video.best.ultravideodownloader.ui.downloads.viewmodel.DownloadsViewModel
import video.best.ultravideodownloader.ui.gallery.viewmodel.GalleryViewModel
import video.best.ultravideodownloader.ui.progress.viewmodel.ProgressViewModel

class ViewModelFactory(private val downloadRepository: DownloadRepository) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BrowserViewModel::class.java) -> {
                BrowserViewModel(downloadRepository) as T
            }
            modelClass.isAssignableFrom(DownloadsViewModel::class.java) -> {
                DownloadsViewModel(downloadRepository) as T
            }
            modelClass.isAssignableFrom(GalleryViewModel::class.java) -> {
                GalleryViewModel(downloadRepository) as T
            }
            modelClass.isAssignableFrom(ProgressViewModel::class.java) -> {
                ProgressViewModel(downloadRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
    
    companion object {
        fun create(context: android.content.Context): ViewModelFactory {
            val database = AppDatabase.getDatabase(context)
            val downloadRepository = DownloadRepository(database.downloadDao())
            return ViewModelFactory(downloadRepository)
        }
    }
}
