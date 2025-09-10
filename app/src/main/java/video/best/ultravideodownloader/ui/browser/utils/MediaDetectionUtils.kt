package video.best.ultravideodownloader.ui.browser.utils

import android.webkit.JavascriptInterface
import android.webkit.WebView
import video.best.ultravideodownloader.ui.browser.model.BoundingRect
import video.best.ultravideodownloader.ui.browser.model.MediaCandidate
import video.best.ultravideodownloader.ui.browser.model.VideoResolution
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import org.json.JSONArray
import org.json.JSONObject

class MediaDetectionUtils(
    private val onMediaDetected: (List<MediaCandidate>) -> Unit,
    private val sessionSnapshot: SessionSnapshot? = null
) {

    @JavascriptInterface
    fun postMessage(jsonData: String) {
        try {
            android.util.Log.d("MediaDetectionUtils", "Received JSON data: $jsonData")
            val jsonArray = JSONArray(jsonData)
            val mediaCandidates = mutableListOf<MediaCandidate>()
            
            android.util.Log.d("MediaDetectionUtils", "Found ${jsonArray.length()} media items")
            
            for (i in 0 until jsonArray.length()) {
                val mediaJson = jsonArray.getJSONObject(i)
                val candidate = parseMediaCandidate(mediaJson)
                if (candidate != null) {
                    mediaCandidates.add(candidate)
                    android.util.Log.d("MediaDetectionUtils", "Added candidate: ${candidate.title} - ${candidate.resolutions.size} resolutions")
                    android.util.Log.d("MediaDetectionUtils", "Candidate URL: ${candidate.sourceUrl}")
                } else {
                    android.util.Log.w("MediaDetectionUtils", "Failed to parse candidate at index $i")
                }
            }
            
            android.util.Log.d("MediaDetectionUtils", "Total candidates: ${mediaCandidates.size}")
            onMediaDetected(mediaCandidates)
        } catch (e: Exception) {
            android.util.Log.e("MediaDetectionUtils", "Error parsing media data", e)
            e.printStackTrace()
            // Still call the callback with empty list to prevent hanging
            onMediaDetected(emptyList())
        }
    }

    private fun parseMediaCandidate(json: JSONObject): MediaCandidate? {
        return try {
            val id = json.optString("id", "")
            val title = json.optString("title", "Unknown Media")
            val thumbnailUrl = json.optString("thumbnail", "")
            val sourceUrl = json.optString("src", "")
            
            val resolutions = mutableListOf<VideoResolution>()
            val resolutionsArray = json.optJSONArray("resolutions")
            if (resolutionsArray != null) {
                for (j in 0 until resolutionsArray.length()) {
                    val resJson = resolutionsArray.getJSONObject(j)
                    val resolution = VideoResolution(
                        label = resJson.optString("label", "Unknown"),
                        url = resJson.optString("url", sourceUrl),
                        mimeType = resJson.optString("mimeType", "video/mp4"),
                        sizeBytes = if (resJson.has("size")) resJson.getLong("size") else null
                    )
                    resolutions.add(resolution)
                }
            } else {
                // Default resolution if none specified
                resolutions.add(VideoResolution(
                    label = "Default",
                    url = sourceUrl,
                    mimeType = "video/mp4"
                ))
            }
            
            val boundingRect = if (json.has("boundingRect")) {
                val rectJson = json.getJSONObject("boundingRect")
                BoundingRect(
                    left = rectJson.getInt("left"),
                    top = rectJson.getInt("top"),
                    right = rectJson.getInt("right"),
                    bottom = rectJson.getInt("bottom")
                )
            } else null
            
            val isFullscreen = json.optBoolean("isFullscreen", false)
            
            MediaCandidate(
                id = id,
                title = title,
                thumbnailUrl = thumbnailUrl,
                sourceUrl = sourceUrl,
                resolutions = resolutions,
                boundingRect = boundingRect,
                isFullscreen = isFullscreen,
                sessionSnapshot = sessionSnapshot
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    companion object {
        fun injectMediaDetectionScript(
            webView: WebView, 
            onMediaDetected: (List<MediaCandidate>) -> Unit,
            sessionSnapshot: SessionSnapshot? = null
        ) {
            val utils = MediaDetectionUtils(onMediaDetected, sessionSnapshot)
            webView.addJavascriptInterface(utils, "AndroidMediaBridge")
            
            val script = """
                (function() {
                    console.log('Enhanced media detection script loaded');
                    
                    function detectMedia() {
                        console.log('Starting comprehensive media detection...');
                        const mediaElements = [];
                        
                        // Enhanced video detection
                        const videos = document.querySelectorAll('video');
                        console.log('Found ' + videos.length + ' video elements');
                        
                        videos.forEach((video, i) => {
                            console.log('Processing video ' + i + ':', video.src, video.currentSrc);
                            
                            // Get video source with fallbacks
                            let videoSrc = video.src || video.currentSrc;
                            if (!videoSrc) {
                                const sources = video.querySelectorAll('source');
                                if (sources.length > 0) {
                                    videoSrc = sources[0].src;
                                    console.log('Video ' + i + ' source from <source> tag:', videoSrc);
                                }
                            }
                            
                            // Try to get video from data attributes
                            if (!videoSrc) {
                                videoSrc = video.getAttribute('data-src') || 
                                          video.getAttribute('data-video-src') ||
                                          video.getAttribute('data-video-url');
                            }
                            
                            if (videoSrc && videoSrc !== '' && !videoSrc.startsWith('blob:')) {
                                const rect = video.getBoundingClientRect();
                                const mediaData = {
                                    id: 'video_' + i + '_' + Date.now(),
                                    title: video.title || video.alt || video.getAttribute('data-title') || 'Video ' + (i + 1),
                                    thumbnail: video.poster || video.getAttribute('data-poster') || '',
                                    src: videoSrc,
                                    boundingRect: {
                                        left: Math.round(rect.left),
                                        top: Math.round(rect.top),
                                        right: Math.round(rect.right),
                                        bottom: Math.round(rect.bottom)
                                    },
                                    isFullscreen: video.hasAttribute('webkit-playsinline') || video.hasAttribute('playsinline'),
                                    resolutions: []
                                };
                                
                                // Add all sources as resolutions
                                const sources = video.querySelectorAll('source');
                                if (sources.length > 0) {
                                    sources.forEach((source, j) => {
                                        if (source.src && !source.src.startsWith('blob:')) {
                                            mediaData.resolutions.push({
                                                label: source.getAttribute('label') || 
                                                       source.getAttribute('data-quality') || 
                                                       source.getAttribute('data-resolution') ||
                                                       'Quality ' + (j + 1),
                                                url: source.src,
                                                mimeType: source.type || 'video/mp4',
                                                size: null
                                            });
                                        }
                                    });
                                } else {
                                    mediaData.resolutions.push({
                                        label: 'Default',
                                        url: videoSrc,
                                        mimeType: video.type || 'video/mp4',
                                        size: null
                                    });
                                }
                                
                                mediaElements.push(mediaData);
                                console.log('Added video:', mediaData.title, mediaData.src);
                            }
                        });
                        
                        // Enhanced audio detection
                        const audios = document.querySelectorAll('audio');
                        console.log('Found ' + audios.length + ' audio elements');
                        
                        audios.forEach((audio, i) => {
                            let audioSrc = audio.src || audio.currentSrc;
                            if (!audioSrc) {
                                const sources = audio.querySelectorAll('source');
                                if (sources.length > 0) {
                                    audioSrc = sources[0].src;
                                }
                            }
                            
                            // Try data attributes
                            if (!audioSrc) {
                                audioSrc = audio.getAttribute('data-src') || 
                                          audio.getAttribute('data-audio-src') ||
                                          audio.getAttribute('data-audio-url');
                            }
                            
                            if (audioSrc && audioSrc !== '' && !audioSrc.startsWith('blob:')) {
                                const rect = audio.getBoundingClientRect();
                                const mediaData = {
                                    id: 'audio_' + i + '_' + Date.now(),
                                    title: audio.title || audio.alt || audio.getAttribute('data-title') || 'Audio ' + (i + 1),
                                    thumbnail: '',
                                    src: audioSrc,
                                    boundingRect: {
                                        left: Math.round(rect.left),
                                        top: Math.round(rect.top),
                                        right: Math.round(rect.right),
                                        bottom: Math.round(rect.bottom)
                                    },
                                    isFullscreen: false,
                                    resolutions: []
                                };
                                
                                const sources = audio.querySelectorAll('source');
                                if (sources.length > 0) {
                                    sources.forEach((source, j) => {
                                        if (source.src && !source.src.startsWith('blob:')) {
                                            mediaData.resolutions.push({
                                                label: source.getAttribute('label') || 'Quality ' + (j + 1),
                                                url: source.src,
                                                mimeType: source.type || 'audio/mpeg',
                                                size: null
                                            });
                                        }
                                    });
                                } else {
                                    mediaData.resolutions.push({
                                        label: 'Default',
                                        url: audioSrc,
                                        mimeType: audio.type || 'audio/mpeg',
                                        size: null
                                    });
                                }
                                
                                mediaElements.push(mediaData);
                                console.log('Added audio:', mediaData.title, mediaData.src);
                            }
                        });
                        
                        // Enhanced embedded media detection
                        const embeds = document.querySelectorAll('iframe, embed, object');
                        console.log('Found ' + embeds.length + ' embedded elements');
                        
                        embeds.forEach((embed, i) => {
                            const src = embed.src;
                            if (src && (src.includes('youtube.com') || src.includes('youtu.be') || 
                                       src.includes('vimeo.com') || src.includes('dailymotion.com') ||
                                       src.includes('facebook.com') || src.includes('instagram.com') ||
                                       src.includes('tiktok.com') || src.includes('twitter.com') ||
                                       src.includes('twitch.tv') || src.includes('soundcloud.com'))) {
                                
                                const rect = embed.getBoundingClientRect();
                                const mediaData = {
                                    id: 'embed_' + i + '_' + Date.now(),
                                    title: embed.title || embed.getAttribute('data-title') || 'Embedded Media ' + (i + 1),
                                    thumbnail: '',
                                    src: src,
                                    boundingRect: {
                                        left: Math.round(rect.left),
                                        top: Math.round(rect.top),
                                        right: Math.round(rect.right),
                                        bottom: Math.round(rect.bottom)
                                    },
                                    isFullscreen: false,
                                    resolutions: [{
                                        label: 'Download',
                                        url: src,
                                        mimeType: 'video/mp4',
                                        size: null
                                    }]
                                };
                                
                                mediaElements.push(mediaData);
                                console.log('Added embedded media:', mediaData.title, mediaData.src);
                            }
                        });
                        
                        // Scan for JavaScript variables containing media URLs
                        const jsVariables = ['videoUrl', 'video_url', 'videoSrc', 'video_src', 
                                           'mediaUrl', 'media_url', 'mediaSrc', 'media_src',
                                           'streamUrl', 'stream_url', 'streamSrc', 'stream_src',
                                           'playlistUrl', 'playlist_url', 'm3u8Url', 'm3u8_url',
                                           'mpdUrl', 'mpd_url', 'dashUrl', 'dash_url'];
                        
                        jsVariables.forEach(varName => {
                            try {
                                const value = eval(varName);
                                if (typeof value === 'string' && 
                                    (value.includes('.mp4') || value.includes('.webm') || 
                                     value.includes('.mov') || value.includes('.avi') || 
                                     value.includes('.mp3') || value.includes('.aac') ||
                                     value.includes('.m3u8') || value.includes('.mpd')) &&
                                    !value.startsWith('blob:')) {
                                    
                                    const mediaData = {
                                        id: 'jsvar_' + varName + '_' + Date.now(),
                                        title: 'JS Variable: ' + varName,
                                        thumbnail: '',
                                        src: value,
                                        boundingRect: null,
                                        isFullscreen: false,
                                        resolutions: [{
                                            label: 'Download',
                                            url: value,
                                            mimeType: 'video/mp4',
                                            size: null
                                        }]
                                    };
                                    
                                    mediaElements.push(mediaData);
                                    console.log('Added JS variable media:', mediaData.title, mediaData.src);
                                }
                            } catch (e) {
                                // Variable doesn't exist
                            }
                        });
                        
                        // Scan for data attributes
                        const dataElements = document.querySelectorAll('[data-video], [data-audio], [data-media], [data-src], [data-url]');
                        dataElements.forEach((element, i) => {
                            const attrs = ['data-video', 'data-audio', 'data-media', 'data-src', 'data-url'];
                            attrs.forEach(attr => {
                                const value = element.getAttribute(attr);
                                if (value && (value.includes('.mp4') || value.includes('.webm') || 
                                             value.includes('.mov') || value.includes('.avi') || 
                                             value.includes('.mp3') || value.includes('.aac') ||
                                             value.includes('.m3u8') || value.includes('.mpd')) &&
                                    !value.startsWith('blob:')) {
                                    
                                    const rect = element.getBoundingClientRect();
                                    const mediaData = {
                                        id: 'data_' + i + '_' + Date.now(),
                                        title: element.title || element.getAttribute('data-title') || 'Data: ' + attr,
                                        thumbnail: '',
                                        src: value,
                                        boundingRect: {
                                            left: Math.round(rect.left),
                                            top: Math.round(rect.top),
                                            right: Math.round(rect.right),
                                            bottom: Math.round(rect.bottom)
                                        },
                                        isFullscreen: false,
                                        resolutions: [{
                                            label: 'Download',
                                            url: value,
                                            mimeType: 'video/mp4',
                                            size: null
                                        }]
                                    };
                                    
                                    mediaElements.push(mediaData);
                                    console.log('Added data attribute media:', mediaData.title, mediaData.src);
                                }
                            });
                        });
                        
                        // Enhanced direct media links detection
                        const links = document.querySelectorAll('a[href]');
                        console.log('Checking ' + links.length + ' links for media files');
                        
                        links.forEach((link, i) => {
                            const href = link.href;
                            if (href && /\.(mp4|webm|mov|avi|mkv|flv|mp3|aac|ogg|wav|m4a|m3u8|mpd)$/i.test(href) && 
                                !href.startsWith('blob:')) {
                                
                                const rect = link.getBoundingClientRect();
                                const mediaData = {
                                    id: 'link_' + i + '_' + Date.now(),
                                    title: link.textContent.trim() || link.title || 'Media File ' + (i + 1),
                                    thumbnail: '',
                                    src: href,
                                    boundingRect: {
                                        left: Math.round(rect.left),
                                        top: Math.round(rect.top),
                                        right: Math.round(rect.right),
                                        bottom: Math.round(rect.bottom)
                                    },
                                    isFullscreen: false,
                                    resolutions: [{
                                        label: 'Download',
                                        url: href,
                                        mimeType: 'video/mp4',
                                        size: null
                                    }]
                                };
                                
                                mediaElements.push(mediaData);
                                console.log('Added link:', mediaData.title, mediaData.src);
                            }
                        });
                        
                        // Scan for CSS background videos
                        const allElements = document.querySelectorAll('*');
                        allElements.forEach((element, i) => {
                            const style = window.getComputedStyle(element);
                            const background = style.background || style.backgroundImage;
                            if (background && background.includes('url(')) {
                                const match = background.match(/url\(['"]?([^'")]+\.(mp4|webm|mov|avi)['"]?\)/i);
                                if (match) {
                                    const url = match[1];
                                    const rect = element.getBoundingClientRect();
                                    const mediaData = {
                                        id: 'bg_' + i + '_' + Date.now(),
                                        title: element.title || element.getAttribute('data-title') || 'Background Video',
                                        thumbnail: '',
                                        src: url,
                                        boundingRect: {
                                            left: Math.round(rect.left),
                                            top: Math.round(rect.top),
                                            right: Math.round(rect.right),
                                            bottom: Math.round(rect.bottom)
                                        },
                                        isFullscreen: false,
                                        resolutions: [{
                                            label: 'Download',
                                            url: url,
                                            mimeType: 'video/mp4',
                                            size: null
                                        }]
                                    };
                                    
                                    mediaElements.push(mediaData);
                                    console.log('Added background video:', mediaData.title, mediaData.src);
                                }
                            }
                        });
                        
                        console.log('Total media elements found:', mediaElements.length);
                        
                        // Remove duplicates based on URL
                        const uniqueMedia = [];
                        const seenUrls = new Set();
                        mediaElements.forEach(media => {
                            if (!seenUrls.has(media.src)) {
                                seenUrls.add(media.src);
                                uniqueMedia.push(media);
                            }
                        });
                        
                        console.log('Unique media elements after deduplication:', uniqueMedia.length);
                        
                        // Send results to Android
                        if (window.AndroidMediaBridge) {
                            console.log('Sending results to Android...');
                            window.AndroidMediaBridge.postMessage(JSON.stringify(uniqueMedia));
                        } else {
                            console.log('AndroidMediaBridge not found!');
                        }
                    }
                    
                    // Run detection immediately
                    console.log('Running immediate detection...');
                    detectMedia();
                    
                    // Also run on scroll and resize
                    let scrollTimeout;
                    window.addEventListener('scroll', function() {
                        clearTimeout(scrollTimeout);
                        scrollTimeout = setTimeout(detectMedia, 500);
                    });
                    
                    let resizeTimeout;
                    window.addEventListener('resize', function() {
                        clearTimeout(resizeTimeout);
                        resizeTimeout = setTimeout(detectMedia, 300);
                    });
                    
                    // Run detection when new content is added
                    const observer = new MutationObserver(function(mutations) {
                        let shouldDetect = false;
                        mutations.forEach(function(mutation) {
                            if (mutation.type === 'childList' && mutation.addedNodes.length > 0) {
                                shouldDetect = true;
                            }
                        });
                        if (shouldDetect) {
                            setTimeout(detectMedia, 1000);
                        }
                    });
                    
                    observer.observe(document.body, {
                        childList: true,
                        subtree: true
                    });
                })();
            """.trimIndent()
            
            webView.evaluateJavascript(script, null)
        }
    }
}
