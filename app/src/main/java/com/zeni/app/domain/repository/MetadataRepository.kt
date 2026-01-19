package com.zeni.app.domain.repository

import com.zeni.app.domain.model.Anime

interface MetadataRepository {
    suspend fun getTrendingAnime(): List<Anime>
    suspend fun getRecentlyUpdatedAnime(): List<Anime>
    suspend fun getPopularAnime(): List<Anime>
    suspend fun getTopMovies(): List<Anime>
    suspend fun getFavoriteAnime(): List<Anime>
    suspend fun searchAnime(query: String): List<Anime>
    suspend fun getAnimeDetails(id: Int): Anime?
}
