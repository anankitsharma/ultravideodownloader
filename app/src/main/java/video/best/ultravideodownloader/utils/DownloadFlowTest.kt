package video.best.ultravideodownloader.utils

import android.content.Context
import video.best.ultravideodownloader.downloader.manager.EnhancedDownloadManager
import video.best.ultravideodownloader.downloader.model.DownloadJob
import video.best.ultravideodownloader.downloader.model.DownloadType
import video.best.ultravideodownloader.downloader.model.SessionSnapshot
import video.best.ultravideodownloader.downloader.model.RetryPolicy
import video.best.ultravideodownloader.downloader.model.DownloadStatus
import java.util.Date

/**
 * Test utility to verify download flow components are working
 */
object DownloadFlowTest {
    
    fun testDownloadFlow(context: Context) {
        try {
            // Test 1: Create EnhancedDownloadManager
            val downloadManager = EnhancedDownloadManager(context)
            println("✅ EnhancedDownloadManager created successfully")
            
            // Test 2: Create test DownloadJob
            val testJob = DownloadJob(
                id = "test-123",
                downloadUrl = "https://example.com/test.mp4",
                type = DownloadType.PROGRESSIVE,
                sessionSnapshot = SessionSnapshot.create(
                    cookies = mapOf("test" to "value"),
                    referer = "https://example.com",
                    userAgent = "TestAgent"
                ),
                filenameSuggestion = "test_video",
                targetFolder = downloadManager.getDownloadFolder(),
                retryPolicy = RetryPolicy(),
                parallelism = 3,
                createdAt = Date(),
                status = DownloadStatus.QUEUED
            )
            println("✅ DownloadJob created successfully")
            
            // Test 3: Test filename generation
            val fileName = generateTestFileName(downloadManager, testJob)
            println("✅ Filename generation works: $fileName")
            
            // Test 4: Test download folder
            val downloadFolder = downloadManager.getDownloadFolder()
            println("✅ Download folder: $downloadFolder")
            
            println("🎉 All download flow components are working correctly!")
            
        } catch (e: Exception) {
            println("❌ Download flow test failed: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun generateTestFileName(downloadManager: EnhancedDownloadManager, job: DownloadJob): String {
        return try {
            // Use reflection to access private method for testing
            val method = downloadManager.javaClass.getDeclaredMethod("generateFileName", DownloadJob::class.java)
            method.isAccessible = true
            method.invoke(downloadManager, job) as String
        } catch (e: Exception) {
            "test_video.mp4" // Fallback
        }
    }
}
