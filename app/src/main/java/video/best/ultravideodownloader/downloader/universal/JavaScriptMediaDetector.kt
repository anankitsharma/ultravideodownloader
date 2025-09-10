package video.best.ultravideodownloader.downloader.universal

import android.webkit.WebView
import video.best.ultravideodownloader.downloader.model.MediaCandidate
import video.best.ultravideodownloader.downloader.model.MediaType
import java.util.UUID

class JavaScriptMediaDetector {
    
    fun injectDetectionScript(webView: WebView, callback: (List<MediaCandidate>) -> Unit) {
        val detectionScript = """
            (function() {
                var mediaCandidates = [];
                
                // Function to create media candidate
                function createMediaCandidate(url, title, type, isStream) {
                    return {
                        id: Math.random().toString(36).substr(2, 9),
                        title: title || 'Media File',
                        url: url,
                        thumbnailUrl: '',
                        mediaType: type,
                        fileSize: null,
                        duration: null,
                        quality: null,
                        isStream: isStream || false,
                        isDirectDownload: !isStream
                    };
                }
                
                // Function to determine media type from URL
                function getMediaType(url) {
                    var ext = url.split('.').pop().toLowerCase();
                    switch(ext) {
                        case 'mp4': return 'VIDEO_MP4';
                        case 'webm': return 'VIDEO_WEBM';
                        case 'mov': return 'VIDEO_MOV';
                        case 'avi': return 'VIDEO_AVI';
                        case 'mkv': return 'VIDEO_MKV';
                        case 'flv': return 'VIDEO_FLV';
                        case 'wmv': return 'VIDEO_WMV';
                        case 'mp3': return 'AUDIO_MP3';
                        case 'aac': return 'AUDIO_AAC';
                        case 'ogg': return 'AUDIO_OGG';
                        case 'wav': return 'AUDIO_WAV';
                        case 'm4a': return 'AUDIO_M4A';
                        case 'jpg':
                        case 'jpeg': return 'IMAGE_JPG';
                        case 'png': return 'IMAGE_PNG';
                        case 'gif': return 'IMAGE_GIF';
                        case 'webp': return 'IMAGE_WEBP';
                        case 'm3u8': return 'STREAM_M3U8';
                        case 'mpd': return 'STREAM_MPD';
                        default: return 'UNKNOWN';
                    }
                }
                
                // Scan for video elements
                function scanVideoElements() {
                    var videos = document.querySelectorAll('video');
                    videos.forEach(function(video) {
                        if (video.src) {
                            var title = video.title || video.getAttribute('data-title') || 'Video';
                            var type = getMediaType(video.src);
                            mediaCandidates.push(createMediaCandidate(video.src, title, type, false));
                        }
                        
                        // Check for source elements
                        var sources = video.querySelectorAll('source');
                        sources.forEach(function(source) {
                            if (source.src) {
                                var title = source.title || video.title || 'Video Source';
                                var type = getMediaType(source.src);
                                mediaCandidates.push(createMediaCandidate(source.src, title, type, false));
                            }
                        });
                    });
                }
                
                // Scan for audio elements
                function scanAudioElements() {
                    var audios = document.querySelectorAll('audio');
                    audios.forEach(function(audio) {
                        if (audio.src) {
                            var title = audio.title || audio.getAttribute('data-title') || 'Audio';
                            var type = getMediaType(audio.src);
                            mediaCandidates.push(createMediaCandidate(audio.src, title, type, false));
                        }
                        
                        // Check for source elements
                        var sources = audio.querySelectorAll('source');
                        sources.forEach(function(source) {
                            if (source.src) {
                                var title = source.title || audio.title || 'Audio Source';
                                var type = getMediaType(source.src);
                                mediaCandidates.push(createMediaCandidate(source.src, title, type, false));
                            }
                        });
                    });
                }
                
                // Scan for embedded media
                function scanEmbeddedMedia() {
                    var embeds = document.querySelectorAll('iframe, embed, object');
                    embeds.forEach(function(embed) {
                        if (embed.src) {
                            var title = embed.title || embed.getAttribute('data-title') || 'Embedded Media';
                            // Check if it's a known video platform
                            if (embed.src.includes('youtube.com') || embed.src.includes('youtu.be') ||
                                embed.src.includes('vimeo.com') || embed.src.includes('dailymotion.com') ||
                                embed.src.includes('facebook.com') || embed.src.includes('instagram.com') ||
                                embed.src.includes('tiktok.com') || embed.src.includes('twitter.com')) {
                                mediaCandidates.push(createMediaCandidate(embed.src, title, 'VIDEO_MP4', false));
                            }
                        }
                    });
                }
                
                // Scan for JavaScript variables containing media URLs
                function scanJSVariables() {
                    // Common variable names that might contain media URLs
                    var variableNames = [
                        'videoUrl', 'video_url', 'videoSrc', 'video_src',
                        'mediaUrl', 'media_url', 'mediaSrc', 'media_src',
                        'streamUrl', 'stream_url', 'streamSrc', 'stream_src',
                        'playlistUrl', 'playlist_url', 'm3u8Url', 'm3u8_url',
                        'mpdUrl', 'mpd_url', 'dashUrl', 'dash_url',
                        'player', 'videoPlayer', 'audioPlayer', 'mediaPlayer'
                    ];
                    
                    variableNames.forEach(function(varName) {
                        try {
                            var value = eval(varName);
                            if (typeof value === 'string' && (value.includes('.mp4') || value.includes('.webm') || 
                                value.includes('.mov') || value.includes('.avi') || value.includes('.mp3') ||
                                value.includes('.aac') || value.includes('.m3u8') || value.includes('.mpd'))) {
                                var type = getMediaType(value);
                                var isStream = value.includes('.m3u8') || value.includes('.mpd');
                                mediaCandidates.push(createMediaCandidate(value, 'JS Variable: ' + varName, type, isStream));
                            }
                        } catch (e) {
                            // Variable doesn't exist or can't be accessed
                        }
                    });
                }
                
                // Scan for data attributes
                function scanDataAttributes() {
                    var elements = document.querySelectorAll('[data-video], [data-audio], [data-media], [data-src], [data-url]');
                    elements.forEach(function(element) {
                        var attrs = ['data-video', 'data-audio', 'data-media', 'data-src', 'data-url'];
                        attrs.forEach(function(attr) {
                            var value = element.getAttribute(attr);
                            if (value && (value.includes('.mp4') || value.includes('.webm') || 
                                value.includes('.mov') || value.includes('.avi') || value.includes('.mp3') ||
                                value.includes('.aac') || value.includes('.m3u8') || value.includes('.mpd'))) {
                                var type = getMediaType(value);
                                var isStream = value.includes('.m3u8') || value.includes('.mpd');
                                var title = element.title || element.getAttribute('data-title') || 'Data Attribute: ' + attr;
                                mediaCandidates.push(createMediaCandidate(value, title, type, isStream));
                            }
                        });
                    });
                }
                
                // Scan for CSS background videos
                function scanBackgroundVideos() {
                    var elements = document.querySelectorAll('*');
                    elements.forEach(function(element) {
                        var style = window.getComputedStyle(element);
                        var background = style.background || style.backgroundImage;
                        if (background && background.includes('url(')) {
                            var match = background.match(/url\(['"]?([^'")]+\.(mp4|webm|mov|avi)['"]?\)/i);
                            if (match) {
                                var url = match[1];
                                var ext = match[2].toLowerCase();
                                var type = getMediaType(url);
                                var title = element.title || element.getAttribute('data-title') || 'Background Video';
                                mediaCandidates.push(createMediaCandidate(url, title, type, false));
                            }
                        }
                    });
                }
                
                // Scan for common video player instances
                function scanVideoPlayers() {
                    // Check for common video player libraries
                    var players = [
                        'videojs', 'jwplayer', 'flowplayer', 'mediaelement',
                        'plyr', 'clappr', 'hlsjs', 'dashjs'
                    ];
                    
                    players.forEach(function(playerName) {
                        try {
                            if (window[playerName]) {
                                // Try to get video sources from player instances
                                var player = window[playerName];
                                if (player.src || player.currentSrc) {
                                    var src = player.src || player.currentSrc;
                                    var title = player.title || player.getAttribute('data-title') || 'Player: ' + playerName;
                                    var type = getMediaType(src);
                                    mediaCandidates.push(createMediaCandidate(src, title, type, false));
                                }
                            }
                        } catch (e) {
                            // Player not available or error accessing
                        }
                    });
                }
                
                // Run all detection methods
                scanVideoElements();
                scanAudioElements();
                scanEmbeddedMedia();
                scanJSVariables();
                scanDataAttributes();
                scanBackgroundVideos();
                scanVideoPlayers();
                
                // Remove duplicates based on URL
                var uniqueCandidates = [];
                var seenUrls = new Set();
                mediaCandidates.forEach(function(candidate) {
                    if (!seenUrls.has(candidate.url)) {
                        seenUrls.add(candidate.url);
                        uniqueCandidates.push(candidate);
                    }
                });
                
                return uniqueCandidates;
            })();
        """
        
        webView.evaluateJavascript(detectionScript) { result ->
            try {
                val candidates = parseJavaScriptResult(result)
                callback(candidates)
            } catch (e: Exception) {
                callback(emptyList())
            }
        }
    }
    
    private fun parseJavaScriptResult(result: String): List<MediaCandidate> {
        // Remove the quotes and parse the JSON-like result
        val cleanResult = result.removeSurrounding("\"").replace("\\\"", "\"")
        
        return try {
            // This is a simplified parser - in a real implementation, you'd use a proper JSON parser
            val candidates = mutableListOf<MediaCandidate>()
            
            // Split by candidate objects (this is a simplified approach)
            val candidateStrings = cleanResult.split("},{")
            
            candidateStrings.forEach { candidateStr ->
                val cleanStr = candidateStr.removeSurrounding("{", "}")
                val candidate = parseCandidateString(cleanStr)
                if (candidate != null) {
                    candidates.add(candidate)
                }
            }
            
            candidates
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    private fun parseCandidateString(candidateStr: String): MediaCandidate? {
        return try {
            val url = extractValue(candidateStr, "url") ?: return null
            val title = extractValue(candidateStr, "title") ?: "Media File"
            val mediaTypeStr = extractValue(candidateStr, "mediaType") ?: "UNKNOWN"
            val isStream = extractValue(candidateStr, "isStream")?.toBoolean() ?: false
            
            val mediaType = when (mediaTypeStr) {
                "VIDEO_MP4" -> MediaType.VIDEO_MP4
                "VIDEO_WEBM" -> MediaType.VIDEO_WEBM
                "VIDEO_MOV" -> MediaType.VIDEO_MOV
                "VIDEO_AVI" -> MediaType.VIDEO_AVI
                "VIDEO_MKV" -> MediaType.VIDEO_MKV
                "VIDEO_FLV" -> MediaType.VIDEO_FLV
                "VIDEO_WMV" -> MediaType.VIDEO_WMV
                "AUDIO_MP3" -> MediaType.AUDIO_MP3
                "AUDIO_AAC" -> MediaType.AUDIO_AAC
                "AUDIO_OGG" -> MediaType.AUDIO_OGG
                "AUDIO_WAV" -> MediaType.AUDIO_WAV
                "AUDIO_M4A" -> MediaType.AUDIO_M4A
                "IMAGE_JPG" -> MediaType.IMAGE_JPG
                "IMAGE_PNG" -> MediaType.IMAGE_PNG
                "IMAGE_GIF" -> MediaType.IMAGE_GIF
                "IMAGE_WEBP" -> MediaType.IMAGE_WEBP
                "STREAM_M3U8" -> MediaType.STREAM_M3U8
                "STREAM_MPD" -> MediaType.STREAM_MPD
                else -> MediaType.UNKNOWN
            }
            
            MediaCandidate(
                id = UUID.randomUUID().toString(),
                title = title,
                url = url,
                thumbnailUrl = "",
                mediaType = mediaType,
                fileSize = null,
                duration = null,
                quality = null,
                isStream = isStream,
                isDirectDownload = !isStream
            )
        } catch (e: Exception) {
            null
        }
    }
    
    private fun extractValue(str: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"([^\"]+)\""
        val regex = pattern.toRegex()
        val match = regex.find(str)
        return match?.groupValues?.get(1)
    }
}