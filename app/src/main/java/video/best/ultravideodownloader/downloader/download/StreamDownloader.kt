package video.best.ultravideodownloader.downloader.download

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import video.best.ultravideodownloader.downloader.model.DownloadResult
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class StreamDownloader(private val context: Context) {
    
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
    
    suspend fun downloadHLSWithSession(
        manifestUrl: String,
        fileName: String,
        sessionSnapshot: SessionSnapshot,
        parallelism: Int = 3,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        downloadM3U8StreamWithSession(manifestUrl, fileName, sessionSnapshot, parallelism, progressCallback)
    }

    suspend fun downloadDASHWithSession(
        manifestUrl: String,
        fileName: String,
        sessionSnapshot: SessionSnapshot,
        parallelism: Int = 3,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        downloadMPDStreamWithSession(manifestUrl, fileName, sessionSnapshot, parallelism, progressCallback)
    }

    suspend fun downloadM3U8Stream(
        playlistUrl: String,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            // Download the playlist
            val playlistContent = downloadPlaylist(playlistUrl)
            if (playlistContent.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "Failed to download playlist"
                )
            }
            
            // Parse playlist to get segment URLs
            val segmentUrls = parseM3U8Playlist(playlistContent, playlistUrl)
            if (segmentUrls.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "No segments found in playlist"
                )
            }
            
            // Download all segments
            val segmentFiles = mutableListOf<File>()
            val totalSegments = segmentUrls.size
            
            segmentUrls.forEachIndexed { index, segmentUrl ->
                val segmentFile = downloadSegment(segmentUrl, index)
                if (segmentFile != null) {
                    segmentFiles.add(segmentFile)
                }
                
                val progress = ((index + 1) * 100) / totalSegments
                progressCallback(progress)
            }
            
            // Merge segments into final file
            val outputFile = createOutputFile(fileName)
            mergeSegments(segmentFiles, outputFile)
            
            // Clean up segment files
            segmentFiles.forEach { it.delete() }
            
            DownloadResult(
                success = true,
                filePath = outputFile.absolutePath,
                fileSize = outputFile.length(),
                error = null
            )
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    suspend fun downloadMPDStream(
        manifestUrl: String,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            // Download the manifest
            val manifestContent = downloadPlaylist(manifestUrl)
            if (manifestContent.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "Failed to download manifest"
                )
            }
            
            // Parse manifest to get segment URLs
            val segmentUrls = parseMPDManifest(manifestContent, manifestUrl)
            if (segmentUrls.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "No segments found in manifest"
                )
            }
            
            // Download all segments
            val segmentFiles = mutableListOf<File>()
            val totalSegments = segmentUrls.size
            
            segmentUrls.forEachIndexed { index, segmentUrl ->
                val segmentFile = downloadSegment(segmentUrl, index)
                if (segmentFile != null) {
                    segmentFiles.add(segmentFile)
                }
                
                val progress = ((index + 1) * 100) / totalSegments
                progressCallback(progress)
            }
            
            // Merge segments into final file
            val outputFile = createOutputFile(fileName)
            mergeSegments(segmentFiles, outputFile)
            
            // Clean up segment files
            segmentFiles.forEach { it.delete() }
            
            DownloadResult(
                success = true,
                filePath = outputFile.absolutePath,
                fileSize = outputFile.length(),
                error = null
            )
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    private suspend fun downloadM3U8StreamWithSession(
        playlistUrl: String,
        fileName: String,
        sessionSnapshot: SessionSnapshot,
        parallelism: Int,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            // Download the playlist with session headers
            val playlistContent = downloadPlaylistWithSession(playlistUrl, sessionSnapshot)
            if (playlistContent.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "Failed to download playlist"
                )
            }
            
            // Parse playlist to get segment URLs
            val segmentUrls = parseM3U8Playlist(playlistContent, playlistUrl)
            if (segmentUrls.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "No segments found in playlist"
                )
            }
            
            // Download all segments with session headers
            val segmentFiles = mutableListOf<File>()
            val totalSegments = segmentUrls.size
            
            segmentUrls.forEachIndexed { index, segmentUrl ->
                val segmentFile = downloadSegmentWithSession(segmentUrl, index, sessionSnapshot)
                if (segmentFile != null) {
                    segmentFiles.add(segmentFile)
                }
                
                val progress = ((index + 1) * 100) / totalSegments
                progressCallback(progress)
            }
            
            // Merge segments into final file
            val outputFile = createOutputFile(fileName)
            mergeSegments(segmentFiles, outputFile)
            
            // Clean up segment files
            segmentFiles.forEach { it.delete() }
            
            DownloadResult(
                success = true,
                filePath = outputFile.absolutePath,
                fileSize = outputFile.length(),
                error = null
            )
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    private suspend fun downloadMPDStreamWithSession(
        manifestUrl: String,
        fileName: String,
        sessionSnapshot: SessionSnapshot,
        parallelism: Int,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            // Download the manifest with session headers
            val manifestContent = downloadPlaylistWithSession(manifestUrl, sessionSnapshot)
            if (manifestContent.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "Failed to download manifest"
                )
            }
            
            // Parse manifest to get segment URLs
            val segmentUrls = parseMPDManifest(manifestContent, manifestUrl)
            if (segmentUrls.isEmpty()) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "No segments found in manifest"
                )
            }
            
            // Download all segments with session headers
            val segmentFiles = mutableListOf<File>()
            val totalSegments = segmentUrls.size
            
            segmentUrls.forEachIndexed { index, segmentUrl ->
                val segmentFile = downloadSegmentWithSession(segmentUrl, index, sessionSnapshot)
                if (segmentFile != null) {
                    segmentFiles.add(segmentFile)
                }
                
                val progress = ((index + 1) * 100) / totalSegments
                progressCallback(progress)
            }
            
            // Merge segments into final file
            val outputFile = createOutputFile(fileName)
            mergeSegments(segmentFiles, outputFile)
            
            // Clean up segment files
            segmentFiles.forEach { it.delete() }
            
            DownloadResult(
                success = true,
                filePath = outputFile.absolutePath,
                fileSize = outputFile.length(),
                error = null
            )
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    private suspend fun downloadPlaylist(url: String): String = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36")
                .build()
            
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                response.body?.string() ?: ""
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    private suspend fun downloadPlaylistWithSession(url: String, sessionSnapshot: SessionSnapshot): String = withContext(Dispatchers.IO) {
        try {
            val requestBuilder = Request.Builder()
                .url(url)
                .addHeader("User-Agent", sessionSnapshot.userAgent)
                .addHeader("Referer", sessionSnapshot.referer)
            
            // Add cookies
            if (sessionSnapshot.cookies.isNotEmpty()) {
                val cookieHeader = sessionSnapshot.cookies.entries.joinToString("; ") { "${it.key}=${it.value}" }
                requestBuilder.addHeader("Cookie", cookieHeader)
            }
            
            val request = requestBuilder.build()
            
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                response.body?.string() ?: ""
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }
    
    private fun parseM3U8Playlist(content: String, baseUrl: String): List<String> {
        val lines = content.lines()
        val segmentUrls = mutableListOf<String>()
        
        for (line in lines) {
            val trimmedLine = line.trim()
            if (trimmedLine.isNotEmpty() && !trimmedLine.startsWith("#")) {
                val segmentUrl = resolveUrl(trimmedLine, baseUrl)
                segmentUrls.add(segmentUrl)
            }
        }
        
        return segmentUrls
    }
    
    private fun parseMPDManifest(content: String, baseUrl: String): List<String> {
        // This is a simplified MPD parser
        // In a real implementation, you'd use a proper XML parser
        val segmentUrls = mutableListOf<String>()
        
        // Look for segment URLs in the manifest
        val urlPattern = Regex("""<BaseURL>([^<]+)</BaseURL>""")
        val matches = urlPattern.findAll(content)
        
        for (match in matches) {
            val segmentUrl = resolveUrl(match.groupValues[1], baseUrl)
            segmentUrls.add(segmentUrl)
        }
        
        return segmentUrls
    }
    
    private suspend fun downloadSegment(segmentUrl: String, index: Int): File? = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(segmentUrl)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36")
                .build()
            
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val segmentFile = File(context.cacheDir, "segment_$index.tmp")
                val inputStream = response.body?.byteStream()
                val outputStream = FileOutputStream(segmentFile)
                
                inputStream?.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                
                segmentFile
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun downloadSegmentWithSession(segmentUrl: String, index: Int, sessionSnapshot: SessionSnapshot): File? = withContext(Dispatchers.IO) {
        try {
            val requestBuilder = Request.Builder()
                .url(segmentUrl)
                .addHeader("User-Agent", sessionSnapshot.userAgent)
                .addHeader("Referer", sessionSnapshot.referer)
            
            // Add cookies
            if (sessionSnapshot.cookies.isNotEmpty()) {
                val cookieHeader = sessionSnapshot.cookies.entries.joinToString("; ") { "${it.key}=${it.value}" }
                requestBuilder.addHeader("Cookie", cookieHeader)
            }
            
            val request = requestBuilder.build()
            
            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val segmentFile = File(context.cacheDir, "segment_$index.tmp")
                val inputStream = response.body?.byteStream()
                val outputStream = FileOutputStream(segmentFile)
                
                inputStream?.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                
                segmentFile
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun mergeSegments(segmentFiles: List<File>, outputFile: File) {
        FileOutputStream(outputFile).use { output ->
            segmentFiles.forEach { segmentFile ->
                if (segmentFile.exists()) {
                    segmentFile.inputStream().use { input ->
                        input.copyTo(output)
                    }
                }
            }
        }
    }
    
    private fun resolveUrl(url: String, baseUrl: String): String {
        return when {
            url.startsWith("http://") || url.startsWith("https://") -> url
            url.startsWith("//") -> "https:$url"
            url.startsWith("/") -> {
                val base = baseUrl.substringBefore("://") + "://" + baseUrl.substringAfter("://").substringBefore("/")
                "$base$url"
            }
            else -> {
                val base = baseUrl.substringBeforeLast("/")
                "$base/$url"
            }
        }
    }
    
    private fun createOutputFile(fileName: String): File {
        val downloadsDir = File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), "UltraVideoDownloader")
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }
        
        return File(downloadsDir, sanitizeFileName(fileName))
    }
    
    private fun sanitizeFileName(fileName: String): String {
        return fileName.replace(Regex("[<>:\"/\\\\|?*]"), "_")
            .replace(Regex("\\s+"), "_")
            .take(100)
    }
}