package video.best.ultravideodownloader.ui.browser.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.data.repository.DownloadRepository
import video.best.ultravideodownloader.ui.browser.model.BrowserTab
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.SiteShortcut
import video.best.ultravideodownloader.ui.browser.model.SupportedSite
import video.best.ultravideodownloader.ui.browser.model.VideoResolution
import video.best.ultravideodownloader.downloader.model.DownloadJob
import video.best.ultravideodownloader.downloader.model.DownloadType
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import java.util.UUID
import java.util.Date

class BrowserViewModel(
    private val downloadRepository: DownloadRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BrowserState())
    val state: StateFlow<BrowserState> = _state.asStateFlow()

    private val _navigation = MutableLiveData<BrowserNavigation>()
    val navigation: LiveData<BrowserNavigation> = _navigation

    private val supportedSites = listOf(
        SupportedSite.FACEBOOK,
        SupportedSite.INSTAGRAM,
        SupportedSite.YOUTUBE,
        SupportedSite.DAILYMOTION,
        SupportedSite.TIKTOK,
        SupportedSite.TWITTER
    )

    init {
        loadSiteShortcuts()
        createInitialTab()
    }

    fun handleIntent(intent: BrowserIntent) {
        when (intent) {
            is BrowserIntent.LoadSiteShortcuts -> loadSiteShortcuts()
            is BrowserIntent.OnSiteShortcutClicked -> handleSiteShortcutClick(intent.siteShortcut)
            is BrowserIntent.OnGoButtonClicked -> handleGoButtonClick(intent.url)
            is BrowserIntent.OnUrlLoading -> handleUrlLoading(intent.url)
            is BrowserIntent.OnPageFinished -> handlePageFinished(intent.url)
            
            // Navigation controls
            is BrowserIntent.GoBack -> goBack()
            is BrowserIntent.GoForward -> goForward()
            is BrowserIntent.Refresh -> refresh()
            is BrowserIntent.Stop -> stop()
            
            // Tab management
            is BrowserIntent.OpenNewTab -> openNewTab()
            is BrowserIntent.CloseTab -> closeTab(intent.tabId)
            is BrowserIntent.SwitchTab -> switchTab(intent.tabId)
            
            // Media detection
            is BrowserIntent.OnMediaDetected -> handleMediaDetected(intent.mediaCandidates)
            is BrowserIntent.ShowMediaPicker -> showMediaPicker(intent.mediaCandidates)
            is BrowserIntent.StartDownload -> startDownload(intent.mediaCandidateId, intent.resolutionLabel)
            
            // Page state updates
            is BrowserIntent.UpdatePageProgress -> updatePageProgress(intent.progress)
            is BrowserIntent.UpdatePageTitle -> updatePageTitle(intent.title)
            is BrowserIntent.UpdatePageUrl -> updatePageUrl(intent.url)
            is BrowserIntent.UpdateNavigationState -> updateNavigationState(intent.canGoBack, intent.canGoForward)
        }
    }

    private fun loadSiteShortcuts() {
        val siteShortcuts = supportedSites.map { site ->
            SiteShortcut(
                id = site.name,
                name = site.displayName,
                iconRes = site.iconRes,
                baseUrl = site.baseUrl
            )
        }
        
        _state.value = _state.value.copy(
            showSiteShortcuts = true
        )
    }

    private fun createInitialTab() {
        val initialTab = BrowserTab(
            id = UUID.randomUUID().toString(),
            title = "New Tab",
            url = "",
            iconRes = R.drawable.ic_site_icon,
            isActive = true
        )
        
        _state.value = _state.value.copy(
            tabs = listOf(initialTab),
            currentTab = initialTab
        )
    }

    private fun handleSiteShortcutClick(siteShortcut: SiteShortcut) {
        navigateToUrl(siteShortcut.baseUrl)
    }

    private fun handleGoButtonClick(url: String) {
        val processedUrl = processUrl(url)
        navigateToUrl(processedUrl)
    }

    private fun navigateToUrl(url: String) {
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(
                url = url,
                title = "Loading...",
                isLoading = true,
                progress = 0
            )
            
            updateCurrentTab(updatedTab)
            _state.value = _state.value.copy(
                showSiteShortcuts = false,
                pageUrl = url,
                pageTitle = "Loading...",
                isLoading = true,
                pageProgress = 0
            )
        }
    }

    private fun handleUrlLoading(url: String) {
        updatePageUrl(url)
        detectMedia(url)
    }

    private fun handlePageFinished(url: String) {
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(
                isLoading = false,
                progress = 100,
                title = extractTitleFromUrl(url)
            )
            updateCurrentTab(updatedTab)
        }
        
        _state.value = _state.value.copy(
            isLoading = false,
            pageProgress = 100,
            pageTitle = extractTitleFromUrl(url)
        )
        
        detectMedia(url)
    }

    private fun goBack() {
        // This would be implemented with WebView history
        _state.value = _state.value.copy(canGoBack = false)
    }

    private fun goForward() {
        // This would be implemented with WebView history
        _state.value = _state.value.copy(canGoForward = false)
    }

    private fun refresh() {
        val currentTab = _state.value.currentTab
        if (currentTab != null && currentTab.url.isNotEmpty()) {
            navigateToUrl(currentTab.url)
        }
    }

    private fun stop() {
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(isLoading = false)
            updateCurrentTab(updatedTab)
        }
        
        _state.value = _state.value.copy(
            isLoading = false,
            pageProgress = 0
        )
    }

    private fun openNewTab() {
        val newTab = BrowserTab(
            id = UUID.randomUUID().toString(),
            title = "New Tab",
            url = "",
            iconRes = R.drawable.ic_site_icon,
            isActive = true
        )
        
        val updatedTabs = _state.value.tabs.map { it.copy(isActive = false) } + newTab
        
        _state.value = _state.value.copy(
            tabs = updatedTabs,
            currentTab = newTab,
            showSiteShortcuts = true,
            pageUrl = "",
            pageTitle = "",
            mediaCandidates = emptyList(),
            showDownloadCTA = false
        )
    }

    private fun closeTab(tabId: String) {
        val currentTabs = _state.value.tabs
        if (currentTabs.size <= 1) return // Don't close the last tab
        
        val updatedTabs = currentTabs.filter { it.id != tabId }
        val newCurrentTab = if (_state.value.currentTab?.id == tabId) {
            updatedTabs.firstOrNull()?.copy(isActive = true)
        } else {
            _state.value.currentTab
        }
        
        _state.value = _state.value.copy(
            tabs = updatedTabs,
            currentTab = newCurrentTab
        )
    }

    private fun switchTab(tabId: String) {
        val updatedTabs = _state.value.tabs.map { tab ->
            tab.copy(isActive = tab.id == tabId)
        }
        val selectedTab = updatedTabs.find { it.id == tabId }
        
        _state.value = _state.value.copy(
            tabs = updatedTabs,
            currentTab = selectedTab,
            showSiteShortcuts = selectedTab?.url?.isEmpty() == true,
            pageUrl = selectedTab?.url ?: "",
            pageTitle = selectedTab?.title ?: ""
        )
    }

    private fun handleMediaDetected(mediaCandidates: List<MediaCandidate>) {
        _state.value = _state.value.copy(
            mediaCandidates = mediaCandidates,
            showDownloadCTA = mediaCandidates.isNotEmpty()
        )
    }

    private fun showMediaPicker(mediaCandidates: List<MediaCandidate>) {
        // This would trigger the media picker dialog
        _navigation.value = BrowserNavigation.ShowMediaPicker(mediaCandidates)
    }

    private fun startDownload(mediaCandidateId: String, resolutionLabel: String) {
        viewModelScope.launch {
            try {
                val mediaCandidate = _state.value.mediaCandidates.find { it.id == mediaCandidateId }
                if (mediaCandidate != null) {
                    val resolution = mediaCandidate.resolutions.find { it.label == resolutionLabel }
                    if (resolution != null) {
                        // Create download job with session snapshot
                        val downloadJob = createDownloadJob(mediaCandidate, resolution)
                        
                        val downloadId = downloadRepository.enqueueDownload(
                            title = mediaCandidate.title,
                            thumbnailUrl = mediaCandidate.thumbnailUrl,
                            videoUrl = resolution.url,
                            resolution = resolution.label,
                            fileSize = resolution.sizeBytes ?: 0L,
                            source = "Browser"
                        )

                        // Start download service
                        startDownloadService(downloadId, mediaCandidate.title)

                        _navigation.value = BrowserNavigation.GoToProgress(downloadId)
                    } else {
                        // Resolution not found
                        _navigation.value = BrowserNavigation.ShowError("Resolution not found: $resolutionLabel")
                    }
                } else {
                    // Media candidate not found
                    _navigation.value = BrowserNavigation.ShowError("Media not found")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _navigation.value = BrowserNavigation.ShowError("Download failed: ${e.message}")
            }
        }
    }

    private fun createDownloadJob(mediaCandidate: MediaCandidate, resolution: VideoResolution): DownloadJob {
        val downloadType = determineDownloadType(resolution.url)
        val filenameSuggestion = generateFilenameSuggestion(mediaCandidate.title, resolution.label)
        
        return DownloadJob(
            id = UUID.randomUUID().toString(),
            downloadUrl = resolution.url,
            type = downloadType,
            sessionSnapshot = mediaCandidate.sessionSnapshot ?: SessionSnapshot.create(),
            filenameSuggestion = filenameSuggestion,
            targetFolder = "Downloads/UltraVideoDownloader",
            retryPolicy = video.best.ultravideodownloader.downloader.model.RetryPolicy(),
            parallelism = 3,
            createdAt = Date(),
            status = video.best.ultravideodownloader.downloader.model.DownloadStatus.QUEUED
        )
    }

    private fun determineDownloadType(url: String): DownloadType {
        return when {
            url.contains(".m3u8") -> DownloadType.HLS
            url.contains(".mpd") -> DownloadType.DASH
            else -> DownloadType.PROGRESSIVE
        }
    }

    private fun generateFilenameSuggestion(title: String, quality: String): String {
        val cleanTitle = title.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(50)
        return "${cleanTitle}_${quality}"
    }
    
    private fun startDownloadService(downloadId: String, title: String) {
        // This would be implemented in the Fragment or Activity
        // For now, we'll just update the navigation
        _navigation.value = BrowserNavigation.StartDownloadService(downloadId, title)
    }

    private fun updatePageProgress(progress: Int) {
        _state.value = _state.value.copy(pageProgress = progress)
        
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(progress = progress)
            updateCurrentTab(updatedTab)
        }
    }

    private fun updatePageTitle(title: String) {
        _state.value = _state.value.copy(pageTitle = title)
        
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(title = title)
            updateCurrentTab(updatedTab)
        }
    }

    private fun updatePageUrl(url: String) {
        _state.value = _state.value.copy(pageUrl = url)
        
        val currentTab = _state.value.currentTab
        if (currentTab != null) {
            val updatedTab = currentTab.copy(url = url)
            updateCurrentTab(updatedTab)
        }
    }

    private fun updateNavigationState(canGoBack: Boolean, canGoForward: Boolean) {
        _state.value = _state.value.copy(
            canGoBack = canGoBack,
            canGoForward = canGoForward
        )
    }

    private fun updateCurrentTab(updatedTab: BrowserTab) {
        val updatedTabs = _state.value.tabs.map { tab ->
            if (tab.id == updatedTab.id) updatedTab else tab
        }
        
        _state.value = _state.value.copy(
            tabs = updatedTabs,
            currentTab = updatedTab
        )
    }

    private fun processUrl(url: String): String {
        return when {
            url.startsWith("http://") || url.startsWith("https://") -> url
            url.contains(".") -> "https://$url"
            else -> "https://www.google.com/search?q=$url"
        }
    }

    private fun extractTitleFromUrl(url: String): String {
        return try {
            val domain = url.substringAfter("://").substringBefore("/")
            domain.substringBefore(".")
        } catch (e: Exception) {
            "Unknown"
        }
    }

    private fun detectMedia(url: String) {
        // This would implement sophisticated media detection
        // For now, we'll do basic detection
        if (isDownloadableMediaUrl(url)) {
            val mediaCandidate = MediaCandidate(
                id = UUID.randomUUID().toString(),
                title = extractTitleFromUrl(url),
                thumbnailUrl = "",
                sourceUrl = url,
                resolutions = listOf(
                    VideoResolution(
                        label = "720p",
                        url = url,
                        mimeType = "video/mp4",
                        sizeBytes = null
                    )
                )
            )
            
            handleMediaDetected(listOf(mediaCandidate))
        }
    }

    private fun isDownloadableMediaUrl(url: String): Boolean {
        val videoExtensions = listOf(".mp4", ".avi", ".mov", ".wmv", ".flv", ".webm", ".mkv")
        val videoKeywords = listOf("youtube", "vimeo", "dailymotion", "instagram", "tiktok", "facebook")
        
        return videoExtensions.any { url.contains(it, ignoreCase = true) } ||
                videoKeywords.any { url.contains(it, ignoreCase = true) }
    }
}

    sealed class BrowserNavigation {
        data class ShowMediaPicker(val mediaCandidates: List<MediaCandidate>) : BrowserNavigation()
        data class GoToProgress(val downloadId: String) : BrowserNavigation()
        data class StartDownloadService(val downloadId: String, val title: String) : BrowserNavigation()
        data class ShowError(val message: String) : BrowserNavigation()
    }