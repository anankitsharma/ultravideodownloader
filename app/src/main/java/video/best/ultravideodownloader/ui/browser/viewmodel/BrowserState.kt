package video.best.ultravideodownloader.ui.browser.viewmodel

import video.best.ultravideodownloader.ui.browser.model.BrowserTab
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.SiteShortcut

data class BrowserState(
    val tabs: List<BrowserTab> = emptyList(),
    val currentTab: BrowserTab? = null,
    val pageProgress: Int = 0,
    val pageTitle: String = "",
    val pageUrl: String = "",
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val mediaCandidates: List<MediaCandidate> = emptyList(),
    val showSiteShortcuts: Boolean = true,
    val showDownloadCTA: Boolean = false
)
