package com.zeni.app.data.source

import com.zeni.app.domain.source.AnimeSource
import com.zeni.app.domain.source.SourceAnime
import com.zeni.app.domain.source.SourceEpisode
import com.zeni.app.domain.source.SourceStream
import kotlinx.coroutines.delay
import javax.inject.Inject

class MockSource @Inject constructor() : AnimeSource {
    override val name: String = "Mock Source"

    override suspend fun search(query: String): List<SourceAnime> {
        delay(500) // Simulate network
        return listOf(
            SourceAnime("1", "Mock Naruto", "https://via.placeholder.com/150", "/category/naruto"),
            SourceAnime("2", "Mock One Piece", "https://via.placeholder.com/150", "/category/one-piece"),
            SourceAnime("3", "$query The Animation", "https://via.placeholder.com/150", "/category/query")
        )
    }

    override suspend fun getEpisodes(animeId: String): List<SourceEpisode> {
        delay(500)
        // Simulate a standard 24-episode season
        return (1..24).map {
            SourceEpisode("ep-$it", it.toFloat(), "Episode $it", "/episode/$it")
        }
    }

    override suspend fun getStream(episodeId: String): List<SourceStream> {
        delay(500)
        // Return a reliable test stream (Big Buck Bunny or similar, but HLS preferred)
        // Using a public HLS test stream
        return listOf(
            SourceStream(
                url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                quality = "Auto",
                isM3u8 = true
            ),
             SourceStream(
                url = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                quality = "1080p",
                isM3u8 = true
            )
        )
    }
}
