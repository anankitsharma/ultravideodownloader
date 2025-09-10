package video.best.ultravideodownloader.downloader.model

data class SessionSnapshot(
    val cookies: Map<String, String>,
    val referer: String,
    val userAgent: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun create(
            cookies: Map<String, String> = emptyMap(),
            referer: String = "",
            userAgent: String = ""
        ): SessionSnapshot {
            return SessionSnapshot(
                cookies = cookies,
                referer = referer,
                userAgent = userAgent
            )
        }
    }
}
