package com.zeni.app.domain.source

data class SourceAnime(
    val id: String, // Source-specific ID
    val title: String,
    val coverImage: String?,
    val url: String // Page URL
)

data class SourceEpisode(
    val id: String, // Source-specific ID
    val number: Float,
    val title: String?,
    val url: String
)

data class SourceStream(
    val url: String,
    val quality: String, // "720p", "1080p", "Auto"
    val isM3u8: Boolean,
    val headers: Map<String, String> = emptyMap()
)
