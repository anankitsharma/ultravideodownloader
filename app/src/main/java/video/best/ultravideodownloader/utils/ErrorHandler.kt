package video.best.ultravideodownloader.utils

import android.content.Context
import android.widget.Toast
import video.best.ultravideodownloader.R

object ErrorHandler {
    
    fun handleDownloadError(context: Context, error: String, showToast: Boolean = true) {
        val userMessage = when {
            error.contains("401") || error.contains("403") -> 
                context.getString(R.string.error_token_expired)
            error.contains("404") -> 
                context.getString(R.string.error_file_not_found)
            error.contains("500") || error.contains("502") || error.contains("503") -> 
                context.getString(R.string.error_server_error)
            error.contains("timeout", ignoreCase = true) -> 
                context.getString(R.string.error_timeout)
            error.contains("network", ignoreCase = true) -> 
                context.getString(R.string.error_network)
            error.contains("storage", ignoreCase = true) || error.contains("space", ignoreCase = true) -> 
                context.getString(R.string.error_storage)
            error.contains("DRM", ignoreCase = true) || error.contains("encrypted", ignoreCase = true) -> 
                context.getString(R.string.error_drm_protected)
            else -> context.getString(R.string.error_generic)
        }
        
        if (showToast) {
            Toast.makeText(context, userMessage, Toast.LENGTH_LONG).show()
        }
    }
    
    fun getErrorType(error: String): ErrorType {
        return when {
            error.contains("401") || error.contains("403") -> ErrorType.AUTHENTICATION
            error.contains("404") -> ErrorType.NOT_FOUND
            error.contains("500") || error.contains("502") || error.contains("503") -> ErrorType.SERVER_ERROR
            error.contains("timeout", ignoreCase = true) -> ErrorType.TIMEOUT
            error.contains("network", ignoreCase = true) -> ErrorType.NETWORK
            error.contains("storage", ignoreCase = true) || error.contains("space", ignoreCase = true) -> ErrorType.STORAGE
            error.contains("DRM", ignoreCase = true) || error.contains("encrypted", ignoreCase = true) -> ErrorType.DRM_PROTECTED
            else -> ErrorType.UNKNOWN
        }
    }
}

enum class ErrorType {
    AUTHENTICATION,
    NOT_FOUND,
    SERVER_ERROR,
    TIMEOUT,
    NETWORK,
    STORAGE,
    DRM_PROTECTED,
    UNKNOWN
}
