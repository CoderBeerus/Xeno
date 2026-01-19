package com.zeni.app.data.remote.model

data class AniListResponse(
    val data: AniListData?
)

data class AniListData(
    val Page: AniListPage?,
    val Media: AniListMedia?
)

data class AniListPage(
    val media: List<AniListMedia>?
)

data class AniListMedia(
    val id: Int,
    val title: AniListTitle?,
    val coverImage: AniListCoverImage?,
    val description: String?,
    val averageScore: Int?,
    val episodes: Int?,
    val status: String?,
    val bannerImage: String?,
    val format: String?,
    val nextAiringEpisode: AniListNextAiringEpisode?,
    val genres: List<String>?
)

data class AniListTitle(
    val romaji: String?,
    val english: String?,
    val native: String?
)

data class AniListCoverImage(
    val extraLarge: String?,
    val large: String?,
    val medium: String?
)

data class AniListNextAiringEpisode(
    val episode: Int,
    val airingAt: Long
)
