package video.best.ultravideodownloader.ui.browser.model

data class BrowserTab(
    val id: String,
    val title: String,
    val url: String,
    val iconRes: Int,
    val isActive: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0
)