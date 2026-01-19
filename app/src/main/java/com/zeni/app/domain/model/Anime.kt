package com.zeni.app.domain.model

data class Anime(
    val id: Int,
    val title: String,
    val coverImage: String,
    val bannerImage: String?,
    val description: String,
    val rating: Int?, // 0-100
    val episodes: Int?,
    val status: String,
    val format: String?,
    val nextAiringEpisode: Int?,
    val genres: List<String>
)
