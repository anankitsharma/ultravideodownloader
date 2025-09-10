# Download-Only Instructions (Auto-detect + Download)  

**Goal:** Implement the download feature only. While the user browses, the app auto-detects playable media, lists detected items behind an always-visible floating downloads button, and starts downloads (progressive / HLS / DASH) when the user taps a quality and confirms. Keep it minimal and robust — additional complications come later.

---

## 1 — Short UX Flow (minimal)
1. Floating downloads button is **always visible** on the browser screen (badge = count of detected, downloadable items).  
2. As the page loads and while browsing, the app **auto-detects** playable media in the background. Detected items are added to an in-memory detected list.  
3. User taps the floating button → a modal shows the detected items and their available qualities (or a single quality for progressive files).  
4. User taps **Download** for a chosen item/quality → download starts immediately.  
5. Show a foreground notification and a Downloads screen entry for progress and completion.

---

## 2 — What to detect (minimal targets)
- HTML5 `<video>` `src` or `<source>` URLs that end with common media extensions (e.g., `.mp4`, `.webm`).  
- HLS master or variant playlists (`.m3u8`).  
- DASH manifests (`.mpd`).  
- Any network requests observed from the page that clearly reference `.mp4`, `.m3u8`, `.mpd`, or `.ts`.  
(If a candidate does not clearly match one of these patterns, ignore it for now.)

---

## 3 — Auto-detect behavior (lightweight)
- Run a **lightweight DOM scan** on page load and on visible DOM mutations for:
  - `<video>` tags and `<source>` children (collect `src` and `type`).  
  - Inline script text regex for `http(s)://...(.mp4|.m3u8|.mpd)` (conservative matching only).  
- Concurrently monitor outgoing page requests (non-blocking) and capture any URLs matching media patterns.  
- For each candidate, capture a transient `sessionSnapshot` containing cookies for that host, the current page URL as referer, and current WebView user-agent. Do **not** persist these beyond the download job.

---

## 4 — Publish to UI (very simple rules)
- When a candidate is discovered that looks like progressive/HLS/DASH, add it to the detected list immediately.  
- Do not require additional HEAD/manifest parsing before showing in the list — show a minimal entry immediately (label: "video - detecting qualities...").  
- While the modal is open or after initial show, perform quick enrichment (HEAD / manifest fetch) to populate qualities and estimated size; update UI as results arrive.

---

## 5 — Modal minimal fields shown
For each detected item show:
- Title (use page title or filename fallback).  
- Type: `MP4` / `HLS` / `DASH` / `Unknown`.  
- If manifest discovered: list qualities (resolution/bandwidth) and estimated size (if known).  
- Download button per quality (or single Download for progressive).

---

## 6 — Download request contract (what the download job must receive)
When user selects Download, create a download job containing:
- `downloadUrl` (direct file or chosen variant/manifest URL).  
- `type` (`progressive`, `hls`, `dash`).  
- `sessionSnapshot` (cookies, referer, UA captured at detection time).  
- `filenameSuggestion`.  
- `targetFolder` = fixed app-managed downloads folder.  
- `retryPolicy` (simple defaults OK: e.g., 3 retries with backoff) and `parallelism` (for HLS segments).

Only keep `sessionSnapshot` for the lifetime of the job; clear it after job completes/fails.

---

## 7 — Download handling (minimal logic per type)

### Progressive (.mp4, .webm)
- Use HTTP GET with support for `Range` header (resume).  
- Attach sessionSnapshot headers (Cookie, Referer, User-Agent).  
- Stream-to-disk incrementally to the app-managed downloads folder.  
- Persist bytes-downloaded for resume.  
- On success, mark completed and show "Saved to Downloads".

### HLS (.m3u8)
- Fetch the variant playlist for the chosen quality (use sessionSnapshot headers).  
- Build the ordered list of segment URLs.  
- Download segments (parallel per configured worker count).  
- Keep a local segment manifest to enable resume.  
- After all segments downloaded, remux segments into a single MP4 (remux, not re-encode). Clean temp segments.  
- On success, mark completed.

### DASH (.mpd)
- Same flow as HLS but using DASH manifest interpretation: download init + media segments and remux into MP4.

---

## 8 — Headers / Cookies (must)
- All enrichment and download requests must use the **same cookie, referer, and user-agent** that the WebView used at detection time. This maximizes success for authenticated content.  
- Do not log or send cookies externally. Use them only for HEAD/manifest/segment/file requests.

---

## 9 — Background & notifications (minimal)
- Run each download as a background job with a foreground notification (progress bar, cancel action).  
- Show a simple Downloads entry in-app with progress and final file link.

---

## 10 — Resume & retry (simple policy)
- Support resume for progressive downloads via Range header using persisted bytes.  
- For HLS/DASH, track completed segments and resume from next segment.  
- Retry transient HTTP errors (timeouts, 5xx) up to a few times with exponential backoff.  
- If auth/token error (401/403) occurs mid-download, fail the job and surface: **"Token expired — open page and tap the video again."**

---

## 11 — Storage location (fixed)
- Save final files to the app-managed downloads folder on device (e.g., device Download/OurAppName or app internal downloads area depending on Android version). No SAF picker for now.  
- If folder not writable, fallback to internal app storage and show a short error/toast that file is saved internally.

---

## 12 — Minimal error messages to show
- No media found: `No downloadable media detected.`  
- DRM detected (if discovered during enrichment): `This stream is DRM-protected and cannot be downloaded.`  
- Token/auth failure: `Download failed: session expired — reload page and retry.`  
- Storage failure: `Unable to save file — storage unavailable.`

---

## 13 — Acceptance criteria (must work before expanding)
1. Auto-detection: normal pages with `<video src="...mp4">` or `.m3u8` cause items to appear in the detected list within a few seconds.  
2. Download start: tapping a quality immediately starts a background download job.  
3. Progressive resume: partial progressive downloads can resume.  
4. HLS basic: chosen HLS variant downloads and remuxes into one playable file.  
5. Cookies/headers: authenticated content that works in the WebView downloads successfully when detected.  
6. Notifications: foreground notification shows progress and allows cancel.

---

## 14 — Minimal test cases
- Simple MP4 page: detect → show → download → play.  
- HLS master with 2 qualities: detect → list qualities → download chosen quality → play.  
- Auth-required file: page logged-in in WebView → detection includes cookies → download works.  
- Token expiry mid-HLS: simulate 403 mid-segment → job fails with token error message.  
- Storage unavailable: simulate write failure → job falls back or reports error.

---

## 15 — Keep it tiny / iterate
- Do not implement DRM bypass, user folder picker, complex duplicate scoring, or auto-retry token refresh now. Keep the first deliverable minimal: auto-detect, show list, start downloads (progressive & HLS basic), use session headers, and save to the fixed folder. Add extras later.
