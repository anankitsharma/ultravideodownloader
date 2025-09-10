package video.best.ultravideodownloader.ui.browser.viewmodel

import video.best.ultravideodownloader.ui.browser.model.BrowserTab
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.SiteShortcut

sealed class BrowserIntent {
    object LoadSiteShortcuts : BrowserIntent()
    data class OnSiteShortcutClicked(val siteShortcut: SiteShortcut) : BrowserIntent()
    data class OnGoButtonClicked(val url: String) : BrowserIntent()
    data class OnUrlLoading(val url: String) : BrowserIntent()
    data class OnPageFinished(val url: String) : BrowserIntent()
    
    // Navigation controls
    object GoBack : BrowserIntent()
    object GoForward : BrowserIntent()
    object Refresh : BrowserIntent()
    object Stop : BrowserIntent()
    
    // Tab management
    object OpenNewTab : BrowserIntent()
    data class CloseTab(val tabId: String) : BrowserIntent()
    data class SwitchTab(val tabId: String) : BrowserIntent()
    
    // Media detection
    data class OnMediaDetected(val mediaCandidates: List<MediaCandidate>) : BrowserIntent()
    data class ShowMediaPicker(val mediaCandidates: List<MediaCandidate>) : BrowserIntent()
    data class StartDownload(val mediaCandidateId: String, val resolutionLabel: String) : BrowserIntent()
    
    // Page state updates
    data class UpdatePageProgress(val progress: Int) : BrowserIntent()
    data class UpdatePageTitle(val title: String) : BrowserIntent()
    data class UpdatePageUrl(val url: String) : BrowserIntent()
    data class UpdateNavigationState(val canGoBack: Boolean, val canGoForward: Boolean) : BrowserIntent()
}
