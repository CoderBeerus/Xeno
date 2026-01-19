package com.zeni.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zeni.app.data.local.dao.WatchHistoryDao
import com.zeni.app.data.local.entity.WatchHistoryEntity
import com.zeni.app.domain.model.Anime
import com.zeni.app.domain.repository.MetadataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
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

    private val _popularState = MutableStateFlow<List<Anime>>(emptyList())
    val popularState: StateFlow<List<Anime>> = _popularState

    private val _topMoviesState = MutableStateFlow<List<Anime>>(emptyList())
    val topMoviesState: StateFlow<List<Anime>> = _topMoviesState

    private val _favoritesState = MutableStateFlow<List<Anime>>(emptyList())
    val favoritesState: StateFlow<List<Anime>> = _favoritesState

    private val _continueWatchingState = MutableStateFlow<List<WatchHistoryEntity>>(emptyList())
    val continueWatchingState: StateFlow<List<WatchHistoryEntity>> = _continueWatchingState

    private val _animeCache = MutableStateFlow<Map<Int, Anime>>(emptyMap())
    val animeCache: StateFlow<Map<Int, Anime>> = _animeCache

    // Search
    val searchQuery = MutableStateFlow("")
    val searchResults = MutableStateFlow<List<Anime>>(emptyList())
    val isSearching = MutableStateFlow(false)

    init {
        fetchData()
        observeHistory()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        if (query.isNotEmpty()) {
            isSearching.value = true
            viewModelScope.launch {
                try {
                    searchResults.value = repository.searchAnime(query)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            isSearching.value = false
            searchResults.value = emptyList()
        }
    }

    fun clearSearch() {
        searchQuery.value = ""
        isSearching.value = false
        searchResults.value = emptyList()
    }

    private fun fetchData() {
        viewModelScope.launch {
            try {
                val trending = async { repository.getTrendingAnime() }
                val recent = async { repository.getRecentlyUpdatedAnime() }
                val popular = async { repository.getPopularAnime() }
                val movies = async { repository.getTopMovies() }
                val favorites = async { repository.getFavoriteAnime() }

                _trendingState.value = trending.await()
                _recentState.value = recent.await()
                _popularState.value = popular.await()
                _topMoviesState.value = movies.await()
                _favoritesState.value = favorites.await()
            } catch (e: Exception) {
                e.printStackTrace()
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
