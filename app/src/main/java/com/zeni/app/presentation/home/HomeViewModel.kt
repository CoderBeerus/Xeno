package com.zeni.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeni.app.data.local.dao.WatchHistoryDao
import com.zeni.app.data.local.entity.WatchHistoryEntity
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MetadataRepository,
    private val watchHistoryDao: WatchHistoryDao
) : ViewModel() {

    private val _trendingState = MutableStateFlow<List<Anime>>(emptyList())
    val trendingState: StateFlow<List<Anime>> = _trendingState

    private val _recentState = MutableStateFlow<List<Anime>>(emptyList())
    val recentState: StateFlow<List<Anime>> = _recentState

    private val _continueWatchingState = MutableStateFlow<List<WatchHistoryEntity>>(emptyList())
    val continueWatchingState: StateFlow<List<WatchHistoryEntity>> = _continueWatchingState

    private val _animeCache = MutableStateFlow<Map<Int, Anime>>(emptyMap())
    val animeCache: StateFlow<Map<Int, Anime>> = _animeCache

    init {
        fetchData()
        observeHistory()
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                _trendingState.value = repository.getTrendingAnime()
                _recentState.value = repository.getRecentlyUpdatedAnime()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            watchHistoryDao.getAllHistory().collect { historyList ->
                _continueWatchingState.value = historyList

                // Fetch metadata for history items if not in cache
                historyList.forEach { history ->
                    if (!_animeCache.value.containsKey(history.animeId)) {
                        val anime = repository.getAnimeDetails(history.animeId)
                        if (anime != null) {
                            _animeCache.value += (history.animeId to anime)
                        }
                    }
                }
            }
        }
    }
}
