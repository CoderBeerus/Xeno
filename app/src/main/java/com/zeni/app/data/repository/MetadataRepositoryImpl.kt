package com.zeni.app.data.repository

import com.zeni.app.data.remote.AniListApi
import com.zeni.app.data.remote.AniListQueries
import com.zeni.app.data.remote.model.AniListMedia
import com.zeni.app.data.remote.model.GraphQLRequest
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import javax.inject.Inject

class MetadataRepositoryImpl @Inject constructor(
    private val api: AniListApi
) : MetadataRepository {

    override suspend fun getTrendingAnime(): List<Anime> {
        val request = GraphQLRequest(query = AniListQueries.TRENDING)
        return fetchList(request)
    }

    override suspend fun getRecentlyUpdatedAnime(): List<Anime> {
        val request = GraphQLRequest(query = AniListQueries.RECENT)
        return fetchList(request)
    }

    override suspend fun getPopularAnime(): List<Anime> {
        val request = GraphQLRequest(query = AniListQueries.POPULAR)
        return fetchList(request)
    }

    override suspend fun getTopMovies(): List<Anime> {
        val request = GraphQLRequest(query = AniListQueries.TOP_MOVIES)
        return fetchList(request)
    }

    override suspend fun getFavoriteAnime(): List<Anime> {
        val request = GraphQLRequest(query = AniListQueries.FAVORITES)
        return fetchList(request)
    }

    override suspend fun searchAnime(query: String): List<Anime> {
        val request = GraphQLRequest(
            query = AniListQueries.SEARCH,
            variables = mapOf("search" to query)
        )
        return fetchList(request)
    }

    override suspend fun getAnimeDetails(id: Int): Anime? {
        val request = GraphQLRequest(
            query = AniListQueries.DETAILS,
            variables = mapOf("id" to id)
        )
        val response = api.getAnime(request)
        return response.data?.Media?.toAnime()
    }

    private suspend fun fetchList(request: GraphQLRequest): List<Anime> {
        try {
            val response = api.getAnime(request)
            return response.data?.Page?.media?.map { it.toAnime() } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    private fun AniListMedia.toAnime(): Anime {
        return Anime(
            id = this.id,
            title = this.title?.english ?: this.title?.romaji ?: this.title?.native ?: "Unknown",
            coverImage = this.coverImage?.extraLarge ?: this.coverImage?.large ?: "",
            bannerImage = this.bannerImage,
            description = this.description ?: "",
            rating = this.averageScore,
            episodes = this.episodes,
            status = this.status ?: "UNKNOWN",
            format = this.format,
            nextAiringEpisode = this.nextAiringEpisode?.episode,
            genres = this.genres ?: emptyList()
        )
    }
}
