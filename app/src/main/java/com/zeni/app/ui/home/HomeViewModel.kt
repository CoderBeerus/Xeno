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

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    // Individual state holders for flexibility
    private var trendingAnime: List<Anime> = emptyList()
    private var recentAnime: List<Anime> = emptyList()
    private var popularAnime: List<Anime> = emptyList()
    private var topMovies: List<Anime> = emptyList()
    private var favorites: List<Anime> = emptyList()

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

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
        if (query.isNotEmpty()) {
            isSearching.value = true
            viewModelScope.launch {
                try {
                    val results = repository.searchAnime(query)
                    searchResults.value = results
                } catch (e: Exception) {
                    e.printStackTrace()
                    searchResults.value = emptyList()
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
                val trendingDeferred = async { repository.getTrendingAnime() }
                val recentDeferred = async { repository.getRecentlyUpdatedAnime() }
                val popularDeferred = async { repository.getPopularAnime() }
                val moviesDeferred = async { repository.getTopMovies() }
                val favoritesDeferred = async { repository.getFavoriteAnime() }

                trendingAnime = trendingDeferred.await()
                recentAnime = recentDeferred.await()
                popularAnime = popularDeferred.await()
                topMovies = moviesDeferred.await()
                favorites = favoritesDeferred.await()

                _uiState.value = HomeUiState.Success(
                    trendingAnime = trendingAnime,
                    recentAnime = recentAnime,
                    popularAnime = popularAnime,
                    topMovies = topMovies,
                    favorites = favorites
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = HomeUiState.Error(e.message ?: "Unknown error")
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
