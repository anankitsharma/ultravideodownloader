package video.best.ultravideodownloader.ui.browser.model

enum class SupportedSite(
    val displayName: String,
    val baseUrl: String,
    val iconRes: Int
) {
    FACEBOOK("Facebook", "https://facebook.com", video.best.ultravideodownloader.R.drawable.ic_facebook),
    INSTAGRAM("Instagram", "https://instagram.com", video.best.ultravideodownloader.R.drawable.ic_instagram),
    YOUTUBE("YouTube", "https://youtube.com", video.best.ultravideodownloader.R.drawable.ic_youtube),
    DAILYMOTION("Dailymotion", "https://dailymotion.com", video.best.ultravideodownloader.R.drawable.ic_dailymotion),
    TIKTOK("TikTok", "https://tiktok.com", video.best.ultravideodownloader.R.drawable.ic_tiktok),
    TWITTER("Twitter", "https://twitter.com", video.best.ultravideodownloader.R.drawable.ic_twitter)
}