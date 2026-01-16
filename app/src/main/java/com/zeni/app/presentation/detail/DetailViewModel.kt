package com.zeni.app.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeni.app.data.local.dao.BookmarkDao
import com.zeni.app.data.local.entity.BookmarkEntity
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import com.zeni.app.domain.repository.SourceRepository
import com.zeni.app.domain.source.SourceEpisode
import android.app.Application
import com.zeni.app.service.ZeniDownloadService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val app: Application,
    private val metadataRepository: MetadataRepository,
    private val sourceRepository: SourceRepository,
    private val bookmarkDao: BookmarkDao,
    private val downloadManager: DownloadManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val animeId: Int = checkNotNull(savedStateHandle["animeId"])

    private val _anime = MutableStateFlow<Anime?>(null)
    val anime: StateFlow<Anime?> = _anime

    private val _episodes = MutableStateFlow<List<SourceEpisode>>(emptyList())
    val episodes: StateFlow<List<SourceEpisode>> = _episodes

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked

    init {
        loadData()
        checkBookmarkStatus()
    }

    private fun loadData() {
        viewModelScope.launch {
            val details = metadataRepository.getAnimeDetails(animeId)
            _anime.value = details

            if (details != null) {
                loadEpisodes(details.title)
            }
        }
    }

    private fun loadEpisodes(title: String) {
        viewModelScope.launch {
            val source = sourceRepository.getActiveSource()
            // Simplified matching logic: Search and pick first
            val searchResults = source.search(title)
            val match = searchResults.firstOrNull()
            // In a real app, we would use string similarity or allow manual selection

            if (match != null) {
                val epList = source.getEpisodes(match.id)
                _episodes.value = epList
            }
        }
    }

    fun getStreamUrl(episodeId: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val source = sourceRepository.getActiveSource()
            val streams = source.getStream(episodeId)
            // Prefer 1080p or Auto
            val bestStream = streams.find { it.quality == "1080p" }
                ?: streams.find { it.quality == "Auto" }
                ?: streams.firstOrNull()

            bestStream?.let { onResult(it.url) }
        }
    }

    fun downloadEpisode(episode: SourceEpisode) {
         viewModelScope.launch {
             val source = sourceRepository.getActiveSource()
             val streams = source.getStream(episode.id)
             val bestStream = streams.find { it.quality == "1080p" } ?: streams.firstOrNull()

             if (bestStream != null) {
                 val request = DownloadRequest.Builder(
                     episode.id,
                     Uri.parse(bestStream.url)
                 ).setData(episode.title?.toByteArray())
                  .build()

                 DownloadService.sendAddDownload(
                     app,
                     ZeniDownloadService::class.java,
                     request,
                     false
                 )
             }
         }
    }

    private fun checkBookmarkStatus() {
        viewModelScope.launch {
             bookmarkDao.isBookmarked(animeId).collect {
                 _isBookmarked.value = it
             }
        }
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            val currentAnime = _anime.value ?: return@launch
            if (_isBookmarked.value) {
                bookmarkDao.deleteBookmark(BookmarkEntity(animeId, currentAnime.title, currentAnime.coverImage))
            } else {
                bookmarkDao.insertBookmark(BookmarkEntity(animeId, currentAnime.title, currentAnime.coverImage))
            }
        }
    }
}
