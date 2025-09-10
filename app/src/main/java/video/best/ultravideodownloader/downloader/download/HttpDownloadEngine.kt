package video.best.ultravideodownloader.downloader.download

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import video.best.ultravideodownloader.downloader.model.DownloadResult
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class HttpDownloadEngine(private val context: Context) {
    
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()
    
    suspend fun downloadFile(
        url: String,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36")
                .build()
            
            val response = httpClient.newCall(request).execute()
            
            if (!response.isSuccessful) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "HTTP ${response.code}: ${response.message}"
                )
            }
            
            val contentLength = response.body?.contentLength() ?: -1
            val inputStream = response.body?.byteStream() ?: throw IOException("No response body")
            
            val outputFile = createOutputFile(fileName)
            val outputStream = FileOutputStream(outputFile)
            
            val buffer = ByteArray(8192)
            var totalBytesRead = 0L
            var bytesRead: Int
            
            try {
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    
                    if (contentLength > 0) {
                        val progress = ((totalBytesRead * 100) / contentLength).toInt()
                        progressCallback(progress)
                    }
                }
                
                outputStream.flush()
                
                DownloadResult(
                    success = true,
                    filePath = outputFile.absolutePath,
                    fileSize = totalBytesRead,
                    error = null
                )
            } finally {
                inputStream.close()
                outputStream.close()
            }
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    suspend fun downloadWithResume(
        url: String,
        fileName: String,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
        try {
            val outputFile = createOutputFile(fileName)
            val existingSize = if (outputFile.exists()) outputFile.length() else 0L
            
            val request = Request.Builder()
                .url(url)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36")
                .apply {
                    if (existingSize > 0) {
                        addHeader("Range", "bytes=$existingSize-")
                    }
                }
                .build()
            
            val response = httpClient.newCall(request).execute()
            
            if (!response.isSuccessful) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "HTTP ${response.code}: ${response.message}"
                )
            }
            
            val contentLength = response.body?.contentLength() ?: -1
            val inputStream = response.body?.byteStream() ?: throw IOException("No response body")
            
            val outputStream = if (existingSize > 0) {
                FileOutputStream(outputFile, true) // Append mode
            } else {
                FileOutputStream(outputFile)
            }
            
            val buffer = ByteArray(8192)
            var totalBytesRead = existingSize
            var bytesRead: Int
            
            try {
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    
                    if (contentLength > 0) {
                        val progress = ((totalBytesRead * 100) / (existingSize + contentLength)).toInt()
                        progressCallback(progress)
                    }
                }
                
                outputStream.flush()
                
                DownloadResult(
                    success = true,
                    filePath = outputFile.absolutePath,
                    fileSize = totalBytesRead,
                    error = null
                )
            } finally {
                inputStream.close()
                outputStream.close()
            }
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }
    
    suspend fun downloadFileWithSession(
        url: String,
        fileName: String,
        sessionSnapshot: SessionSnapshot,
        progressCallback: (Int) -> Unit
    ): DownloadResult = withContext(Dispatchers.IO) {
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
            
            if (!response.isSuccessful) {
                return@withContext DownloadResult(
                    success = false,
                    filePath = null,
                    error = "HTTP ${response.code}: ${response.message}"
                )
            }
            
            val contentLength = response.body?.contentLength() ?: -1
            val inputStream = response.body?.byteStream() ?: throw IOException("No response body")
            
            val outputFile = createOutputFile(fileName)
            val outputStream = FileOutputStream(outputFile)
            
            val buffer = ByteArray(8192)
            var totalBytesRead = 0L
            var bytesRead: Int
            
            try {
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    
                    if (contentLength > 0) {
                        val progress = ((totalBytesRead * 100) / contentLength).toInt()
                        progressCallback(progress)
                    }
                }
                
                outputStream.flush()
                
                DownloadResult(
                    success = true,
                    filePath = outputFile.absolutePath,
                    fileSize = totalBytesRead,
                    error = null
                )
            } finally {
                inputStream.close()
                outputStream.close()
            }
            
        } catch (e: Exception) {
            DownloadResult(
                success = false,
                filePath = null,
                error = e.message ?: "Unknown error occurred"
            )
        }
    }

    suspend fun getFileSize(url: String): Long = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .head() // HEAD request to get headers only
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36")
                .build()
            
            val response = httpClient.newCall(request).execute()
            
            if (response.isSuccessful) {
                response.header("Content-Length")?.toLongOrNull() ?: -1L
            } else {
                -1L
            }
        } catch (e: Exception) {
            -1L
        }
    }
    
    private fun createOutputFile(fileName: String): File {
        val downloadsDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "UltraVideoDownloader")
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }
        
        return File(downloadsDir, sanitizeFileName(fileName))
    }
    
    private fun sanitizeFileName(fileName: String): String {
        // Remove or replace invalid characters for file names
        return fileName.replace(Regex("[<>:\"/\\\\|?*]"), "_")
            .replace(Regex("\\s+"), "_")
            .take(100) // Limit length
    }
}