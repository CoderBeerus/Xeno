package com.zeni.app.ui.home

import com.zeni.app.domain.model.Anime

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val trendingAnime: List<Anime>,
        val recentAnime: List<Anime>,
        val popularAnime: List<Anime>,
        val topMovies: List<Anime>,
        val favorites: List<Anime>
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
