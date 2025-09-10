# Video Downloader — Further Instructions (detailed)

> Purpose: refine BrowserFragment, download CTA UX, and navigation flow for downloads/progress as requested.

---

## Summary of requested changes
1. BrowserFragment → behave like a real mobile browser (Chrome-like mobile UX).
2. Show a Download CTA whenever a downloadable media is detected on the currently loaded page. CTA appears on the media (overlay) or as a floating button if media occupies large area.
3. Download selection → navigate to **Progress** (active downloads) tab immediately and show the new download in active list. After completion, the item is added to Downloads history and Gallery.
4. the sites on page should show like in chrome shows the sites which are often visited but here we mostly fix them

---

## New / updated feature IDs

- **F-001 (updated)**: BrowserFragment — full browser behavior  
  - What: BrowserFragment must act like a real mobile browser (address bar, navigation controls, progress bar, tab support, long-press link/options, open-in-new-tab, mobile user-agent, history).  
  - When: Always the primary screen for browsing.  
  - What if wrong: If WebView crashes or blocks content, show an in-app fallback with “Open externally” and a toast "Page failed to load — try external browser".

- **F-002 (new)**: Download CTA overlay on detected media  
  - What: When the page contains downloadable media (video/audio), show a Download CTA overlay anchored to each media element. If a single fullscreen media is present, show a floating download button (FAB) at bottom-right. The CTA must be visible and unobtrusive.  
  - When: Immediately after the WebView finishes loading and media resources are detected (see detection rules).  
  - What if wrong: If CTA triggers but direct URL cannot be resolved, show a small dialog "Unable to detect download URL" with a Retry and Open Externally option.

- **F-003 (new)**: Media picker dialog (from CTA)  
  - What: Upon CTA tap, show a modal sheet/dialog listing available media files/resolutions/formats with metadata (label, size if available, mime type). Each row has a Download button.  
  - When: After tapping the CTA overlay.  
  - What if wrong: If no resolvable media found, show message "No downloadable streams detected for this media."

- **F-004 (updated)**: Downloads / Progress tab behavior  
  - What: Add a dedicated "Progress" tab/view (active downloads) separate from History/Gallery. When the user starts a download, app must navigate to Progress (active downloads) showing active progress and controls (pause/resume/cancel).  
  - When: Immediately when user taps Download in the media picker.  
  - What if wrong: If Progress view is unavailable, show inline toast and present a small progress card at the bottom of BrowserFragment.

- **F-005 (unchanged)**: Post-download flow  
  - What: When a download completes, its status moves from Progress → History/Downloads list and the Gallery is updated. A completion notification is posted with "Open" and "Show in folder" actions.  
  - When: When the download file write operation finishes and file is persisted.  
  - What if wrong: If finalizing file fails, mark download FAILED and show retry options in Progress and History.

---

## Detection rules (how CTA appears)
- Use a combination of:
  - WebView `shouldInterceptRequest` and check response header `Content-Type` for `video/*`, `audio/*`, or `application/octet-stream`, and `Content-Disposition` with `attachment`.
  - Scan page HTML after load for `<video>` and `<audio>` tags and their `src`/`source` children.
  - For known sites, use SiteAdapter parsing to extract direct stream URLs.
  - If multiple streams/resolutions exist, build a resolved list of `VideoResolution` items with `label`, `mimeType`, and optional `sizeBytes`.
- When any candidate stream is detected:
  - Determine bounding rectangle of the mediaplayer via JS injection to compute where to anchor overlay (if possible).
  - Send detection event to `BrowserViewModel` as `MediaDetected(pageUrl, listOf(MediaCandidate))`.

---

## BrowserFragment behavior (details)
- Must include:
  - Address bar with typed URL and "Go" button.
  - Back, Forward, Refresh, Stop icons.
  - Page-level progress bar at the top (thin) showing load progress (0–100%).
  - Mobile user-agent string (set WebSettings.userAgentString to Android mobile UA).
  - Tab support: open new tab (adds WebView instance in a TabManager), close tab, switch tab. Tabs are persisted in-memory for the session.
  - Long-press link support: open in new tab, copy link, share, download link.
  - Context menu for media right-click (long-press) should show "Download" if resource is downloadable.
  - JS bridge to inject small script that finds `<video>` elements and posts back their bounding rect and src list via `window.AndroidMediaBridge.postMessage(...)` for better overlay placement.
- BrowserViewModel:
  - Expose `StateFlow<BrowserState>` which contains `tabs`, `currentTab`, `pageProgress`, `pageTitle`, `mediaCandidates` (list).
  - Expose intents: `navigateTo(url: String)`, `goBack()`, `goForward()`, `openNewTab(url: String?)`, `closeTab(tabId: String)`, `onMediaDetected(mediaCandidates: List<MediaCandidate>)`, `showMediaPicker(mediaCandidates)`.

---

## Media overlay / CTA UX details
- CTA styles:
  - Use a semi-transparent rounded rectangular button with icon `ic_download` and label "Download".
  - If overlay anchor is on top of media, position at bottom-right of the media bounding box with 8dp margin.
  - If multiple media elements on page, show a small badge on each with icon only; clicking it expands the modal picker for that media.
  - If detected media is fullscreen (bounding box > 65% of viewport area) show a floating action button (FAB) at bottom-right with elevation and accessible content description "Download media".
- Accessibility:
  - Add content description and support TalkBack focus to CTA.
  - CTA must be dismissible (small `x` in corner) and auto-hide if user interacts with page (scrolls) for more than 5 seconds; re-appear if media is still present and user taps page.

---

## Media picker dialog (exact fields)
- Presentation: bottom-sheet modal (`ModalBottomSheet`) with list of `MediaItemRow`.
- Each row:
  - `label`: resolution string (e.g., "720p - MP4")
  - `size`: human-readable size if known (e.g., "45 MB") or "Unknown size"
  - `format`: mimeType (e.g., `video/mp4`)
  - `action`: `Download` button (primary)
- When `Download` tapped:
  - Call `BrowserViewModel.startDownload(mediaCandidateId, resolutionLabel)`.
  - Dismiss the bottom sheet.
  - Navigate the app to **Progress** tab (see navigation rules below).

---

## Navigation & Progress tab rules
- **Tabs** in bottom navigation: `Browser | Progress | History | Gallery | Settings` (order optional; must include Progress and History/Gallery)
- When `startDownload(...)` is invoked:
  - Create a `DownloadItem` record with `status = QUEUED` and insert into Room or local repository immediately (so Progress view can show it).
  - Enqueue to `DownloadService` via `DownloadRepository.enqueueDownload(...)`. `enqueueDownload` returns `downloadId`.
  - Immediately navigate to **Progress** tab and scroll to the new download row (focus/highlight it).
- Progress view responsibilities:
  - Show live progress of RUNNING/QUEUED downloads via `observeActiveDownloads()` Flow.
  - For each item show: title, resolution, file size (if available), progress bar, percent text, elapsed time, ETA (optional), and action buttons (Pause/Resume/Cancel).
  - On tap of completed item in Progress (if auto-move to history hasn't happened yet), show "Open" and "Show in folder".
- Post-download:
  - When DownloadService reports COMPLETED event:
    - Update DownloadItem status to COMPLETED and save final `filePath`.
    - Emit event to UI to show Snackbar "Download complete — Open / Show in folder".
    - Ensure History (Downloads list) and Gallery are updated.
    - Ensure Progress list no longer shows item as active (only RUNNING/PAUSED/QUEUED appear there).

---

## DownloadRepository & DownloadService contract updates
- `enqueueDownload(video: Video, resolution: VideoResolution): String` must:
  - Insert initial `DownloadItem` into persistence with `status = QUEUED`.
  - Return the downloadId (DB id or UUID).
  - Start background enqueue into DownloadService queue.
- DownloadService must:
  - Accept enqueue request with `downloadId` and direct download URL.
  - Stream-write via SAF (if selected folder) or app storage fallback.
  - Emit `DownloadProgressEvent(downloadId, percent, bytesWritten, status)` frequently (~every 0.5–1s or every 1% delta).
  - Retry transient network errors up to `N_RETRIES` (configurable), then mark FAILED.
  - Persist final filePath into DB on success.
  - Ensure foreground notification remains while RUNNING downloads exist.
- Repository must expose:
  - `fun observeActiveDownloads(): Flow<List<DownloadItem>>` // only QUEUED/RUNNING/PAUSED
  - `fun observeHistory(): Flow<List<DownloadItem>>` // COMPLETED/FAILED/CANCELED
  - `suspend fun getDownloadById(id: String): DownloadItem?`

---

## Error handling / edge cases
- If web page protects media behind CSP/headers that prevent detection:
  - Use SiteAdapter specialized parsing. If not possible, show "Open in external browser" suggestion.
- If direct stream URL requires cookies/headers, pass required cookies from WebView to DownloadService (persist and attach headers to request).
- If progress view is not reachable (e.g., user uses external activity), still persist `DownloadItem` so service and eventual History update works.
- If file write fails (disk full or SAF permission revoked), mark FAILED and show retry options and a retry action that re-requests SAF permission.

---

## Acceptance criteria (concrete checks)
- BrowserFragment matches Chrome-like basic behaviors: address bar, progress bar, back/forward, open in new tab, long-press menu.
- Download CTA appears when media candidates are detected and disappears after 5s of user scroll (reappears on interaction).
- Media picker lists available resolutions and mime types with known sizes when resolved.
- Starting a download navigates to **Progress** tab immediately and the new item appears with QUEUED status.
- Download progress updates appear live in Progress tab (percent changes and progress bar).
- Completed downloads move to History and Gallery and a completion notification is posted with Open/Show actions.
- If detection fails, the CTA gracefully reports “Unable to detect download URL” with Retry/Open externally options.
- Tests:
  - Unit tests: BrowserViewModel media detection handling, startDownload flow (mock DownloadRepository), Progress list population.
  - Integration tests: DownloadService end-to-end with a mock server streaming test file; ensure Flow events are emitted and DB updated.
  - UI tests: BrowserFragment shows CTA on dummy page containing `<video>` tags injected in test page; Progress view shows active item when download started.

---

## Tasks to add to Cursor (suggested task files)
- `task/100_browser_improvements.md` — implement Chrome-like behavior and media JS bridge.
- `task/101_media_detection_and_cta.md` — detection logic, JS injection, CTA overlay logic.
- `task/102_media_picker_ui.md` — bottom-sheet media picker (list + download actions).
- `task/103_progress_tab_and_navigation.md` — add Progress tab, navigation behavior when download starts.
- `task/104_repository_download_contract.md` — update enqueueDownload contract and DB schema to support immediate insert of QUEUED items.
- `task/105_downloadservice_headers_and_cookies.md` — propagate WebView cookies/headers to DownloadService and support retries.
- `task/106_tests_for_media_detection_and_progress.md` — unit/integration/UI tests.

Each task must follow the Cursor task format:
- Purpose, Acceptance Criteria, Files to add/update, Code snippets, Tests required, QA checklist.

---

## Small API / code hints (snippets)

### BrowserViewModel - intent to start download
```kotlin
fun startDownload(mediaCandidateId: String, resolutionLabel: String) {
    viewModelScope.launch {
        val mediaCandidate: MediaCandidate = state.value.mediaCandidates.firstOrNull { it.id == mediaCandidateId } ?: return@launch
        val resolution: VideoResolution = mediaCandidate.resolutions.first { it.label == resolutionLabel }
        val downloadId: String = downloadRepository.enqueueDownload(
            Video(...), // minimal video metadata
            resolution
        )
        _navigation.emit(BrowserNavigation.GoToProgress(downloadId))
    }
}
