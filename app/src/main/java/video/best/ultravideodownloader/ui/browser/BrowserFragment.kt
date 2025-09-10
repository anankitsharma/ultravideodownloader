package video.best.ultravideodownloader.ui.browser

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import video.best.ultravideodownloader.R
import video.best.ultravideodownloader.databinding.FragmentBrowserBinding
import video.best.ultravideodownloader.ui.ViewModelFactory
import video.best.ultravideodownloader.ui.browser.adapter.BrowserTabAdapter
import video.best.ultravideodownloader.ui.browser.adapter.MediaResolutionAdapter
import video.best.ultravideodownloader.ui.browser.adapter.MediaCandidateAdapter
import video.best.ultravideodownloader.ui.browser.adapter.SiteShortcutAdapter
import video.best.ultravideodownloader.ui.browser.adapter.VideoListAdapter
import video.best.ultravideodownloader.ui.browser.model.BrowserTab
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.SiteShortcut
import video.best.ultravideodownloader.ui.browser.model.VideoResolution
import video.best.ultravideodownloader.ui.browser.model.VideoItem
import video.best.ultravideodownloader.ui.browser.model.VideoQuality
import video.best.ultravideodownloader.ui.browser.utils.MediaDetectionUtils
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import video.best.ultravideodownloader.utils.ErrorHandler
import video.best.ultravideodownloader.ui.browser.viewmodel.BrowserIntent
import video.best.ultravideodownloader.ui.browser.viewmodel.BrowserNavigation
import video.best.ultravideodownloader.ui.browser.viewmodel.BrowserState
import video.best.ultravideodownloader.ui.browser.viewmodel.BrowserViewModel

class BrowserFragment : Fragment() {
    
    private var _binding: FragmentBrowserBinding? = null
    private val binding: FragmentBrowserBinding get() = _binding ?: throw IllegalStateException("Binding is null")
    
    private lateinit var viewModel: BrowserViewModel
    private lateinit var siteShortcutAdapter: SiteShortcutAdapter
    private lateinit var tabAdapter: BrowserTabAdapter
    private lateinit var mediaResolutionAdapter: MediaResolutionAdapter
    private lateinit var videoListAdapter: VideoListAdapter
    private lateinit var mediaCandidateAdapter: MediaCandidateAdapter
    
    private val ctaOverlays = mutableListOf<View>()
    private var currentMediaCandidates: List<MediaCandidate> = emptyList()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBrowserBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupViewModel()
        setupUI()
        setupWebView()
        observeViewModel()
    }
    
    private fun setupViewModel() {
        val factory = ViewModelFactory.create(requireContext())
        viewModel = ViewModelProvider(this, factory)[BrowserViewModel::class.java]
    }
    
    private fun setupUI() {
        setupSiteShortcuts()
        setupTabs()
        setupMediaResolutionAdapter()
        setupVideoListAdapter()
        setupMediaCandidateAdapter()
        setupClickListeners()
    }
    
    private fun setupSiteShortcuts() {
        siteShortcutAdapter = SiteShortcutAdapter { siteShortcut ->
            viewModel.handleIntent(BrowserIntent.OnSiteShortcutClicked(siteShortcut))
        }
        
        binding.siteShortcutsRecycler.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = siteShortcutAdapter
        }
    }
    
    private fun setupTabs() {
        tabAdapter = BrowserTabAdapter(
            onTabClick = { tab ->
                viewModel.handleIntent(BrowserIntent.SwitchTab(tab.id))
            },
            onTabClose = { tab ->
                viewModel.handleIntent(BrowserIntent.CloseTab(tab.id))
            }
        )
        
        binding.tabsRecycler.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = tabAdapter
        }
    }
    
    private fun setupMediaResolutionAdapter() {
        mediaResolutionAdapter = MediaResolutionAdapter { resolution ->
            // Handle resolution selection
            selectedResolution = resolution
            showToast("Selected: ${resolution.label}")
        }
    }

    private fun setupVideoListAdapter() {
        videoListAdapter = VideoListAdapter(
            onVideoClick = { videoItem ->
                showVideoDetails(videoItem)
            },
            onDownloadClick = { videoItem ->
                downloadVideo(videoItem)
            }
        )
    }

    private fun setupMediaCandidateAdapter() {
        mediaCandidateAdapter = MediaCandidateAdapter { candidate, quality ->
            viewModel.handleIntent(BrowserIntent.StartDownload(candidate.id, quality.label))
        }
    }

    private var selectedResolution: video.best.ultravideodownloader.ui.browser.model.VideoResolution? = null
    
    private fun setupClickListeners() {
        // Address bar container click - make it expandable/editable
        binding.addressBarContainer.setOnClickListener {
            showAddressBarInput()
        }
        
        // Clear address button
        binding.clearAddressButton.setOnClickListener {
            binding.addressText.text = ""
            binding.clearAddressButton.visibility = View.GONE
        }
        
        // Navigation controls
        binding.backButton.setOnClickListener {
            viewModel.handleIntent(BrowserIntent.GoBack)
        }
        
        binding.forwardButton.setOnClickListener {
            viewModel.handleIntent(BrowserIntent.GoForward)
        }
        
        binding.refreshButton.setOnClickListener {
            viewModel.handleIntent(BrowserIntent.Refresh)
        }
        
        binding.stopButton.setOnClickListener {
            viewModel.handleIntent(BrowserIntent.Stop)
        }
        
        // Tab controls
        binding.newTabButton.setOnClickListener {
            viewModel.handleIntent(BrowserIntent.OpenNewTab)
        }
        
                // Download Button
                binding.downloadButton.setOnClickListener {
                    if (currentMediaCandidates.isNotEmpty()) {
                        showMediaPickerDialog(currentMediaCandidates)
                    } else {
                        triggerManualMediaDetection()
                    }
                }
    }
    
    private fun setupWebView() {
        binding.webview.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.allowFileAccessFromFileURLs = true
            settings.allowUniversalAccessFromFileURLs = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.120 Mobile Safari/537.36"
            
            // Add WebChromeClient for console logging
            webChromeClient = object : android.webkit.WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                    android.util.Log.d("WebViewConsole", "${consoleMessage?.message()} -- From line ${consoleMessage?.lineNumber()} of ${consoleMessage?.sourceId()}")
                    return true
                }
            }
            
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    viewModel.handleIntent(BrowserIntent.OnUrlLoading(url ?: ""))
                }
                
                       override fun onPageFinished(view: WebView?, url: String?) {
                           super.onPageFinished(view, url)
                           viewModel.handleIntent(BrowserIntent.OnPageFinished(url ?: ""))

                           // Inject media detection script with error handling
                           try {
                               android.util.Log.d("BrowserFragment", "Injecting media detection script")
                               val sessionSnapshot = captureSessionSnapshot()
                               MediaDetectionUtils.injectMediaDetectionScript(view!!, { mediaCandidates ->
                                   android.util.Log.d("BrowserFragment", "Auto detection found ${mediaCandidates.size} candidates")
                                   currentMediaCandidates = mediaCandidates
                                   viewModel.handleIntent(BrowserIntent.OnMediaDetected(mediaCandidates))
                                   
                                   // Show popup if media is found
                                   if (mediaCandidates.isNotEmpty()) {
                                       requireActivity().runOnUiThread {
                                           showVideoListPopup(mediaCandidates)
                                       }
                                   }
                               }, sessionSnapshot)
                           } catch (e: Exception) {
                               android.util.Log.e("BrowserFragment", "Error in media detection", e)
                               e.printStackTrace()
                               // Continue without media detection if it fails
                           }
                       }
                
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    viewModel.handleIntent(BrowserIntent.OnUrlLoading(url ?: ""))
                    return false
                }
            }
            
            // Enable long-press context menu
            setOnLongClickListener { view ->
                val result = this.hitTestResult
                when (result.type) {
                    WebView.HitTestResult.IMAGE_TYPE,
                    WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                        showContextMenu(result.extra, true)
                        true
                    }
                    WebView.HitTestResult.ANCHOR_TYPE,
                    WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                        showContextMenu(result.extra, false)
                        true
                    }
                    else -> false
                }
            }
        }
    }
    
    private fun showContextMenu(url: String?, isMedia: Boolean) {
        val popup = android.widget.PopupMenu(requireContext(), binding.webview)
        popup.menuInflater.inflate(R.menu.browser_context_menu, popup.menu)
        
        // Show download option only for media
        popup.menu.findItem(R.id.download_media).isVisible = isMedia
        
        popup.setOnMenuItemClickListener { item: MenuItem ->
            when (item.itemId) {
                R.id.open_link -> {
                    url?.let { viewModel.handleIntent(BrowserIntent.OnGoButtonClicked(it)) }
                    true
                }
                R.id.open_in_new_tab -> {
                    url?.let { viewModel.handleIntent(BrowserIntent.OpenNewTab) }
                    true
                }
                R.id.copy_link -> {
                    url?.let { copyToClipboard(it) }
                    true
                }
                R.id.share_link -> {
                    url?.let { shareUrl(it) }
                    true
                }
                R.id.download_media -> {
                    url?.let { handleMediaDownload(it) }
                    true
                }
                else -> false
            }
        }
        
        popup.show()
    }
    
    private fun copyToClipboard(text: String) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("URL", text)
        clipboard.setPrimaryClip(clip)
        showToast("Link copied to clipboard")
    }
    
    private fun shareUrl(url: String) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, url)
        startActivity(Intent.createChooser(intent, "Share URL"))
    }
    
    private fun handleMediaDownload(url: String) {
        // This will be implemented when we add media detection
        showToast("Media download coming soon!")
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    handleState(state)
                }
            }
        }
        
        viewModel.navigation.observe(viewLifecycleOwner) { navigation ->
            handleNavigation(navigation)
        }
    }
    
    private fun handleState(state: BrowserState) {
        // Update UI based on state
        updateNavigationControls(state)
        updatePageProgress(state)
        updateTabs(state)
        updateSiteShortcuts(state)
        updateDownloadCTA(state)
        updateWebView(state)
    }
    
    private fun updateNavigationControls(state: BrowserState) {
        binding.backButton.isEnabled = state.canGoBack
        binding.forwardButton.isEnabled = state.canGoForward
        binding.refreshButton.visibility = if (state.isLoading) View.GONE else View.VISIBLE
        binding.stopButton.visibility = if (state.isLoading) View.VISIBLE else View.GONE
    }
    
    private fun updatePageProgress(state: BrowserState) {
        if (state.pageProgress > 0 && state.pageProgress < 100) {
            binding.pageProgressBar.visibility = View.VISIBLE
            binding.pageProgressBar.progress = state.pageProgress
        } else {
            binding.pageProgressBar.visibility = View.GONE
        }
    }
    
    private fun updateTabs(state: BrowserState) {
        tabAdapter.submitList(state.tabs)
        
        // Show/hide tab bar based on number of tabs
        binding.tabBarCard.visibility = if (state.tabs.size > 1) View.VISIBLE else View.GONE
        
        // Update address bar with current page URL
        updateAddressBar(state.pageUrl)
    }
    
    private fun updateAddressBar(url: String) {
        if (url.isNotEmpty()) {
            binding.addressText.text = url
            binding.clearAddressButton.visibility = View.VISIBLE
            
            // Show security icon for HTTPS
            binding.securityIcon.visibility = if (url.startsWith("https://")) View.VISIBLE else View.GONE
        } else {
            binding.addressText.text = ""
            binding.clearAddressButton.visibility = View.GONE
            binding.securityIcon.visibility = View.GONE
        }
    }
    
    private fun showAddressBarInput() {
        val currentUrl = binding.addressText.text.toString()
        
        // Create a simple input dialog
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Enter URL")
        
        val input = android.widget.EditText(requireContext())
        input.setText(currentUrl)
        input.selectAll()
        input.hint = "Enter URL or search"
        builder.setView(input)
        
        builder.setPositiveButton("Go") { _, _ ->
            val url = input.text.toString().trim()
            if (url.isNotEmpty()) {
                viewModel.handleIntent(BrowserIntent.OnGoButtonClicked(url))
            }
        }
        
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }
    
    private fun updateSiteShortcuts(state: BrowserState) {
        binding.siteShortcutsCard.visibility = if (state.showSiteShortcuts) View.VISIBLE else View.GONE
        
        if (state.showSiteShortcuts) {
            // Load site shortcuts
            val siteShortcuts = listOf(
                SiteShortcut("facebook", "Facebook", R.drawable.ic_facebook, "https://facebook.com"),
                SiteShortcut("instagram", "Instagram", R.drawable.ic_instagram, "https://instagram.com"),
                SiteShortcut("youtube", "YouTube", R.drawable.ic_youtube, "https://youtube.com"),
                SiteShortcut("dailymotion", "Dailymotion", R.drawable.ic_dailymotion, "https://dailymotion.com"),
                SiteShortcut("tiktok", "TikTok", R.drawable.ic_tiktok, "https://tiktok.com"),
                SiteShortcut("twitter", "Twitter", R.drawable.ic_twitter, "https://twitter.com")
            )
            siteShortcutAdapter.submitList(siteShortcuts)
        }
    }
    
    private fun updateDownloadCTA(state: BrowserState) {
        val mediaCount = state.mediaCandidates.size
        
        if (mediaCount > 0) {
            // Show download button with badge
            binding.downloadButton.visibility = View.VISIBLE
            updateDownloadBadge(mediaCount)
            showDownloadCTAs(state.mediaCandidates)
        } else {
            // Hide download button when no media detected
            binding.downloadButton.visibility = View.GONE
            hideDownloadCTAs()
        }
    }

    private fun updateDownloadBadge(count: Int) {
        // For now, we'll use a simple approach - in a real implementation,
        // you'd use Material Design's BadgeDrawable properly
        if (count > 0) {
            binding.downloadButton.contentDescription = "Download ($count items detected)"
        } else {
            binding.downloadButton.contentDescription = "Download"
        }
    }
    
    private fun showDownloadCTAs(mediaCandidates: List<MediaCandidate>) {
        hideDownloadCTAs() // Clear existing CTAs

        // Always show the prominent download button when media is detected
        binding.downloadButton.visibility = View.VISIBLE

        mediaCandidates.forEach { candidate ->
            if (candidate.boundingRect != null) {
                // Show overlay CTA for positioned media
                val ctaView = createCTAOverlay(candidate)
                binding.downloadCtaContainer.addView(ctaView)
                ctaOverlays.add(ctaView)
            }
        }
    }
    
    private fun createCTAOverlay(candidate: MediaCandidate): View {
        val inflater = LayoutInflater.from(requireContext())
        val ctaView = inflater.inflate(R.layout.overlay_download_cta, binding.downloadCtaContainer, false)
        
        // Position the CTA overlay
        val layoutParams = ctaView.layoutParams as android.widget.FrameLayout.LayoutParams
        candidate.boundingRect?.let { rect ->
            layoutParams.leftMargin = rect.left
            layoutParams.topMargin = rect.top
            layoutParams.width = rect.right - rect.left
            layoutParams.height = rect.bottom - rect.top
        }
        ctaView.layoutParams = layoutParams
        
        // Set up click listeners
        ctaView.setOnClickListener {
            showMediaPicker(listOf(candidate))
        }
        
        ctaView.findViewById<com.google.android.material.button.MaterialButton>(R.id.close_cta_button).setOnClickListener {
            ctaView.visibility = View.GONE
            ctaOverlays.remove(ctaView)
        }
        
        return ctaView
    }
    
    private fun hideDownloadCTAs() {
        // Don't hide the main download button - it should always be visible
        ctaOverlays.forEach { it.visibility = View.GONE }
        ctaOverlays.clear()
        binding.downloadCtaContainer.removeAllViews()
    }
    
    private fun showMediaPicker(mediaCandidates: List<MediaCandidate>) {
        if (mediaCandidates.isEmpty()) return
        
        val candidate = mediaCandidates.first()
        
        // Create bottom sheet dialog like in the 4th image
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_media_picker, null)
        bottomSheetDialog.setContentView(view)
        
        // Set up the dialog content
        val mediaTitle = view.findViewById<android.widget.TextView>(R.id.media_title)
        val mediaThumbnail = view.findViewById<android.widget.ImageView>(R.id.media_thumbnail)
        val resolutionList = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.resolution_list)
        val closeButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.close_picker_button)
        val downloadButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.download_button)
        
        mediaTitle?.text = candidate.title
        // Load thumbnail if available
        if (candidate.thumbnailUrl.isNotEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(candidate.thumbnailUrl)
                .placeholder(R.drawable.ic_video_placeholder)
                .into(mediaThumbnail!!)
        }
        
        resolutionList?.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = mediaResolutionAdapter
        }
        
        mediaResolutionAdapter.submitList(candidate.resolutions)
        
        closeButton?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
        
        downloadButton?.setOnClickListener {
            // Start download with selected resolution
            val selectedResolution = candidate.resolutions.firstOrNull()
            if (selectedResolution != null) {
                bottomSheetDialog.dismiss()
                viewModel.handleIntent(BrowserIntent.StartDownload(candidate.id, selectedResolution.label))
            }
        }
        
        // Update the adapter to handle resolution selection
        mediaResolutionAdapter = MediaResolutionAdapter { resolution ->
            // Resolution selected, update UI if needed
        }
        resolutionList?.adapter = mediaResolutionAdapter
        
        bottomSheetDialog.show()
    }

    private fun showMediaPickerDialog(mediaCandidates: List<MediaCandidate>) {
        if (mediaCandidates.isEmpty()) return
        
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_media_picker, null)
        bottomSheetDialog.setContentView(view)
        
        val mediaList = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.media_list)
        val emptyState = view.findViewById<LinearLayout>(R.id.empty_state)
        val closeButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.close_picker_button)
        
        if (mediaCandidates.isNotEmpty()) {
            mediaList.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
            
            mediaList.apply {
                layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
                adapter = mediaCandidateAdapter
            }
            
            mediaCandidateAdapter.submitList(mediaCandidates)
        } else {
            mediaList.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
        }
        
        closeButton.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
        
        bottomSheetDialog.show()
    }
    
    private fun updateWebView(state: BrowserState) {
        if (state.pageUrl.isNotEmpty() && binding.webview.url != state.pageUrl) {
            binding.webview.loadUrl(state.pageUrl)
        }
    }
    
    private fun handleNavigation(navigation: BrowserNavigation) {
        when (navigation) {
            is BrowserNavigation.ShowMediaPicker -> {
                showMediaPicker(navigation.mediaCandidates)
            }
            is BrowserNavigation.GoToProgress -> {
                // Navigate to Progress tab
                val navController = findNavController()
                if (navController.currentDestination?.id != R.id.progressFragment) {
                    navController.navigate(R.id.progressFragment)
                }
                showToast("Download started - check Progress tab")
            }
            is BrowserNavigation.StartDownloadService -> {
                startDownloadService(navigation.downloadId, navigation.title)
            }
            is BrowserNavigation.ShowError -> {
                ErrorHandler.handleDownloadError(requireContext(), navigation.message)
            }
        }
    }
    
    private fun startDownloadService(downloadId: String, title: String) {
        val intent = android.content.Intent(requireContext(), video.best.ultravideodownloader.service.DownloadService::class.java).apply {
            putExtra(video.best.ultravideodownloader.service.DownloadService.EXTRA_DOWNLOAD_ID, downloadId)
            putExtra(video.best.ultravideodownloader.service.DownloadService.EXTRA_TITLE, title)
        }
        
        requireContext().startService(intent)
        showToast("Download started: $title")
    }
    
    private fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    private fun triggerManualMediaDetection() {
        android.util.Log.d("BrowserFragment", "Triggering manual media detection")
        
        // Show loading state but keep button enabled
        binding.downloadButton.setImageResource(android.R.drawable.ic_popup_sync)
        showToast("Scanning for media...")
        
        try {
            // Capture session information
            val sessionSnapshot = captureSessionSnapshot()
            
            // Use the existing media detection script
            MediaDetectionUtils.injectMediaDetectionScript(binding.webview, { mediaCandidates ->
                android.util.Log.d("BrowserFragment", "Manual detection callback received with ${mediaCandidates.size} candidates")
                currentMediaCandidates = mediaCandidates
                
                // Update UI on main thread
                requireActivity().runOnUiThread {
                    android.util.Log.d("BrowserFragment", "Updating UI on main thread")
                    binding.downloadButton.setImageResource(R.drawable.ic_download)
                    
                    if (mediaCandidates.isNotEmpty()) {
                        android.util.Log.d("BrowserFragment", "Showing media list with ${mediaCandidates.size} items")
                        showVideoListPopup(mediaCandidates)
                    } else {
                        android.util.Log.d("BrowserFragment", "No media found, showing toast")
                        showToast("No media found on this page")
                    }
                }
            }, sessionSnapshot)
        } catch (e: Exception) {
            android.util.Log.e("BrowserFragment", "Error in manual media detection", e)
            binding.downloadButton.setImageResource(R.drawable.ic_download)
            showToast("Error detecting media: ${e.message}")
        }
    }

    private fun captureSessionSnapshot(): SessionSnapshot {
        val webView = binding.webview
        val cookies = mutableMapOf<String, String>()
        
        // Get cookies from WebView
        val cookieManager = android.webkit.CookieManager.getInstance()
        val cookieString = cookieManager.getCookie(webView.url)
        if (cookieString != null) {
            cookieString.split(";").forEach { cookie ->
                val parts = cookie.trim().split("=", limit = 2)
                if (parts.size == 2) {
                    cookies[parts[0]] = parts[1]
                }
            }
        }
        
        return SessionSnapshot.create(
            cookies = cookies,
            referer = webView.url ?: "",
            userAgent = webView.settings.userAgentString ?: ""
        )
    }

    private fun isValidVideoUrl(url: String): Boolean {
        return try {
            // Check if URL is valid and points to a downloadable media file
            val validExtensions = listOf(
                ".mp4", ".webm", ".mov", ".avi", ".mkv", ".flv", ".wmv",
                ".mp3", ".aac", ".ogg", ".wav", ".m4a",
                ".m3u8", ".mpd"
            )
            
            val hasValidExtension = validExtensions.any { ext ->
                url.lowercase().contains(ext)
            }
            
            val isHttpUrl = url.startsWith("http://") || url.startsWith("https://")
            val isNotDataUrl = !url.startsWith("data:")
            val isNotBlobUrl = !url.startsWith("blob:")
            
            hasValidExtension && isHttpUrl && isNotDataUrl && isNotBlobUrl
        } catch (e: Exception) {
            false
        }
    }


    private fun showSimpleMediaList(mediaCandidates: List<MediaCandidate>) {
        android.util.Log.d("BrowserFragment", "showSimpleMediaList called with ${mediaCandidates.size} candidates")
        
        // Convert MediaCandidates to VideoItems
        val videoItems = mediaCandidates.map { candidate ->
            android.util.Log.d("BrowserFragment", "Converting candidate: ${candidate.title} with ${candidate.resolutions.size} resolutions")
            VideoItem(
                id = candidate.id,
                title = candidate.title,
                thumbnailUrl = candidate.thumbnailUrl,
                sourceUrl = candidate.sourceUrl,
                qualities = candidate.resolutions.map { resolution ->
                    VideoQuality(
                        label = resolution.label,
                        url = resolution.url,
                        mimeType = resolution.mimeType,
                        fileSize = resolution.sizeBytes
                    )
                }
            )
        }
        
        android.util.Log.d("BrowserFragment", "Created ${videoItems.size} video items")
        
        // Create FastVideoDownloader-style dialog with RecyclerView
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Detected Videos (${videoItems.size} items)")
        
        // Create a RecyclerView for the video list
        val recyclerView = androidx.recyclerview.widget.RecyclerView(requireContext())
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = videoListAdapter
        
        videoListAdapter.submitList(videoItems)
        
        // Set the RecyclerView as the dialog content
        builder.setView(recyclerView)
        
        builder.setPositiveButton("Close") { dialog, _ ->
            dialog.dismiss()
        }
        
        builder.setNegativeButton("Download All") { dialog, _ ->
            dialog.dismiss()
            downloadAllVideos(videoItems)
        }
        
        android.util.Log.d("BrowserFragment", "Showing dialog...")
        builder.show()
        android.util.Log.d("BrowserFragment", "Dialog shown")
    }
    
    private fun showVideoListPopup(mediaCandidates: List<MediaCandidate>) {
        android.util.Log.d("BrowserFragment", "showVideoListPopup called with ${mediaCandidates.size} candidates")
        
        // Convert MediaCandidates to VideoItems
        val videoItems = mediaCandidates.map { candidate ->
            VideoItem(
                id = candidate.id,
                title = candidate.title,
                thumbnailUrl = candidate.thumbnailUrl,
                sourceUrl = candidate.sourceUrl,
                qualities = candidate.resolutions.map { resolution ->
                    VideoQuality(
                        label = resolution.label,
                        url = resolution.url,
                        mimeType = resolution.mimeType,
                        fileSize = resolution.sizeBytes
                    )
                }
            )
        }
        
        // Create bottom sheet dialog like the quality selection
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_media_picker, null)
        bottomSheetDialog.setContentView(view)
        
        // Set up the dialog content
        val mediaTitle = view.findViewById<android.widget.TextView>(R.id.media_title)
        val mediaThumbnail = view.findViewById<android.widget.ImageView>(R.id.media_thumbnail)
        val resolutionList = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.resolution_list)
        val closeButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.close_picker_button)
        val downloadButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.download_button)
        
        // Update title and content for video list
        mediaTitle?.text = "Detected Videos (${videoItems.size} items)"
        
        // Hide thumbnail for list view
        mediaThumbnail?.visibility = android.view.View.GONE
        
        // Set up video list instead of resolution list
        resolutionList?.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = videoListAdapter
        }
        
        videoListAdapter.submitList(videoItems)
        
        closeButton?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }
        
        downloadButton?.text = "Download All"
        downloadButton?.setOnClickListener {
            bottomSheetDialog.dismiss()
            downloadAllVideos(videoItems)
        }
        
        bottomSheetDialog.show()
    }
    
    private fun downloadAllVideos(videoItems: List<VideoItem>) {
        var downloadCount = 0
        videoItems.forEach { videoItem ->
            if (videoItem.qualities.isNotEmpty()) {
                downloadVideo(videoItem)
                downloadCount++
            }
        }
        showToast("Started downloading $downloadCount videos")
    }
    
    private fun showVideoDetails(videoItem: VideoItem) {
        val builder = android.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Video Details")
        
        val details = StringBuilder()
        details.append("Title: ${videoItem.title}\n\n")
        details.append("Source URL: ${videoItem.sourceUrl}\n\n")
        details.append("Thumbnail: ${videoItem.thumbnailUrl}\n\n")
        details.append("Available Qualities:\n")
        videoItem.qualities.forEachIndexed { index, quality ->
            details.append("${index + 1}. ${quality.label}\n")
            details.append("   URL: ${quality.url}\n")
            details.append("   Type: ${quality.mimeType}\n")
            if (quality.fileSize != null) {
                details.append("   Size: ${formatFileSize(quality.fileSize)}\n")
            }
            details.append("\n")
        }
        
        val scrollView = android.widget.ScrollView(requireContext())
        val textView = android.widget.TextView(requireContext())
        textView.text = details.toString()
        textView.textSize = 12f
        textView.setPadding(50, 20, 50, 20)
        textView.typeface = android.graphics.Typeface.MONOSPACE
        scrollView.addView(textView)
        
        builder.setView(scrollView)
        builder.setPositiveButton("Download") { dialog, _ ->
            dialog.dismiss()
            downloadVideo(videoItem)
        }
        builder.setNegativeButton("Close") { dialog, _ ->
            dialog.dismiss()
        }
        
        builder.show()
    }
    
    private fun downloadVideo(videoItem: VideoItem) {
        if (videoItem.qualities.isNotEmpty()) {
            val quality = videoItem.qualities.first()
            showToast("Starting download: ${videoItem.title}")
            
            // Convert to MediaCandidate and start download
            val mediaCandidate = MediaCandidate(
                id = videoItem.id,
                title = videoItem.title,
                sourceUrl = videoItem.sourceUrl,
                thumbnailUrl = videoItem.thumbnailUrl,
                resolutions = listOf(
                    VideoResolution(
                        label = quality.label,
                        url = quality.url,
                        mimeType = quality.mimeType,
                        sizeBytes = quality.fileSize
                    )
                )
            )
            
            startDownloadForResolution(mediaCandidate.resolutions.first())
        } else {
            showToast("No valid quality found for download")
        }
    }
    
    private fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        
        return when {
            gb >= 1 -> "%.2f GB".format(gb)
            mb >= 1 -> "%.2f MB".format(mb)
            kb >= 1 -> "%.2f kB".format(kb)
            else -> "$bytes B"
        }
    }

    private fun showVideoPickerDialog() {
        // Debug logging
        android.util.Log.d("BrowserFragment", "showVideoPickerDialog called. Media candidates: ${currentMediaCandidates.size}")
        
        // Filter out invalid media candidates
        val validCandidates = currentMediaCandidates.filter { candidate ->
            candidate.resolutions.isNotEmpty() && 
            candidate.resolutions.any { resolution ->
                isValidVideoUrl(resolution.url)
            }
        }
        
        if (validCandidates.isEmpty()) {
            showToast("No downloadable videos found on this page. Try refreshing or navigating to a page with videos.")
            android.util.Log.d("BrowserFragment", "No valid media candidates found")
            return
        }

        android.util.Log.d("BrowserFragment", "Creating video picker dialog with ${validCandidates.size} valid candidates")

        // Create bottom sheet dialog
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_media_picker, null)
        bottomSheetDialog.setContentView(view)

        // Set up the dialog content
        val mediaTitle = view.findViewById<android.widget.TextView>(R.id.media_title)
        val mediaThumbnail = view.findViewById<android.widget.ImageView>(R.id.media_thumbnail)
        val resolutionList = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.resolution_list)
        val closeButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.close_picker_button)
        val downloadButton = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.download_button)

        // Show first valid media candidate
        val firstCandidate = validCandidates.first()
        mediaTitle?.text = firstCandidate.title
        mediaTitle?.text = "Found ${validCandidates.size} downloadable media item(s)"

        // Load thumbnail if available
        if (firstCandidate.thumbnailUrl.isNotEmpty()) {
            com.bumptech.glide.Glide.with(this)
                .load(firstCandidate.thumbnailUrl)
                .placeholder(R.drawable.ic_video_placeholder)
                .into(mediaThumbnail!!)
        }

        // Set up resolution list with only valid resolutions
        val allResolutions = validCandidates.flatMap { candidate ->
            candidate.resolutions.filter { resolution ->
                isValidVideoUrl(resolution.url)
            }
        }
        resolutionList?.apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = mediaResolutionAdapter
        }

        mediaResolutionAdapter.submitList(allResolutions)

        closeButton?.setOnClickListener {
            bottomSheetDialog.dismiss()
        }

        downloadButton?.setOnClickListener {
            // Start download with selected resolution
            val resolutionToDownload = selectedResolution ?: allResolutions.firstOrNull()
            if (resolutionToDownload != null) {
                bottomSheetDialog.dismiss()
                startDownloadForResolution(resolutionToDownload)
            } else {
                showToast("Please select a resolution first")
            }
        }

        bottomSheetDialog.show()
    }

    private fun startDownloadForResolution(resolution: video.best.ultravideodownloader.ui.browser.model.VideoResolution) {
        // Find the media candidate that contains this resolution
        val mediaCandidate = currentMediaCandidates.find { candidate ->
            candidate.resolutions.contains(resolution)
        }

        if (mediaCandidate != null) {
            android.util.Log.d("BrowserFragment", "Starting download for resolution: ${resolution.label} from URL: ${resolution.url}")
            
            // Convert browser MediaCandidate to downloader MediaCandidate
            val downloaderCandidate = video.best.ultravideodownloader.downloader.model.MediaCandidate(
                id = mediaCandidate.id,
                title = mediaCandidate.title,
                url = resolution.url,
                thumbnailUrl = mediaCandidate.thumbnailUrl,
                mediaType = determineMediaTypeFromUrl(resolution.url),
                fileSize = resolution.sizeBytes,
                duration = null,
                quality = resolution.label,
                isStream = resolution.url.contains(".m3u8") || resolution.url.contains(".mpd"),
                isDirectDownload = !resolution.url.contains(".m3u8") && !resolution.url.contains(".mpd")
            )
            
            // Start download using the existing download infrastructure
            startDownloadWithCandidate(downloaderCandidate)
        } else {
            showToast("Error: Could not find media for selected resolution")
        }
    }
    
    private fun determineMediaTypeFromUrl(url: String): video.best.ultravideodownloader.downloader.model.MediaType {
        return when {
            url.contains(".mp4") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MP4
            url.contains(".webm") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_WEBM
            url.contains(".mov") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MOV
            url.contains(".avi") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_AVI
            url.contains(".mkv") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_MKV
            url.contains(".flv") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_FLV
            url.contains(".wmv") -> video.best.ultravideodownloader.downloader.model.MediaType.VIDEO_WMV
            url.contains(".mp3") -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_MP3
            url.contains(".aac") -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_AAC
            url.contains(".ogg") -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_OGG
            url.contains(".wav") -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_WAV
            url.contains(".m4a") -> video.best.ultravideodownloader.downloader.model.MediaType.AUDIO_M4A
            url.contains(".m3u8") -> video.best.ultravideodownloader.downloader.model.MediaType.STREAM_M3U8
            url.contains(".mpd") -> video.best.ultravideodownloader.downloader.model.MediaType.STREAM_MPD
            else -> video.best.ultravideodownloader.downloader.model.MediaType.UNKNOWN
        }
    }
    
    private fun startDownloadWithCandidate(candidate: video.best.ultravideodownloader.downloader.model.MediaCandidate) {
        // Run in coroutine scope
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Create download repository
                val downloadRepository = video.best.ultravideodownloader.data.repository.DownloadRepository(
                    video.best.ultravideodownloader.data.database.AppDatabase.getDatabase(requireContext()).downloadDao()
                )
                
                // Enqueue download
                val downloadId = downloadRepository.enqueueDownload(
                    title = candidate.title,
                    thumbnailUrl = candidate.thumbnailUrl,
                    videoUrl = candidate.url,
                    resolution = candidate.quality ?: "Unknown",
                    fileSize = candidate.fileSize ?: 0L,
                    source = "Browser"
                )
                
                // Start download service
                startDownloadService(downloadId, candidate.title)
                
                showToast("Download started: ${candidate.title}")
                
            } catch (e: Exception) {
                android.util.Log.e("BrowserFragment", "Error starting download", e)
                showToast("Error starting download: ${e.message}")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}