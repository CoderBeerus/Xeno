package com.zeni.app.domain.source

interface AnimeSource {
    val name: String

    suspend fun search(query: String): List<SourceAnime>

    suspend fun getEpisodes(animeId: String): List<SourceEpisode>

    suspend fun getStream(episodeId: String): List<SourceStream>
}
