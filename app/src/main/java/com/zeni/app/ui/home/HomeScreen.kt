package com.zeni.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zeni.app.ui.components.AnimeCard
import com.zeni.app.ui.components.HeroSection
import com.zeni.app.ui.components.SectionRow
import com.zeni.app.ui.theme.ZeniBackground
import com.zeni.app.ui.theme.ZeniCardSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAnimeClick: (Int) -> Unit,
    onSeeAllClick: (String) -> Unit, // Navigate to SeeAll
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var active by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = ZeniBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar Area
            SearchBar(
                query = query,
                onQueryChange = { query = it; viewModel.updateSearchQuery(it) },
                onSearch = { active = false },
                active = active,
                onActiveChange = { active = it },
                placeholder = { Text("Search Anime...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                colors = SearchBarDefaults.colors(
                    containerColor = ZeniCardSurface,
                    dividerColor = Color.Gray,
                    inputFieldColors = SearchBarDefaults.inputFieldColors(focusedTextColor = Color.White)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Search Results Logic
                // If active, show results grid.
                // Re-using Section for now or simple grid.
                val searchResults by viewModel.searchResults.collectAsState()
                LazyColumn {
                    items(searchResults.size) { i ->
                        val anime = searchResults[i]
                        Row(modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAnimeClick(anime.id) }
                            .padding(16.dp)
                        ) {
                            Text(text = anime.title, color = Color.White)
                        }
                    }
                }
            }

            // Main Content (Hero + Sections)
            // Only visible if search is not taking over (active=false)
            if (!active) {
                when (val state = uiState) {
                    is HomeUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is HomeUiState.Success -> {
                        LazyColumn {
                            // Hero (Featured - just picking first trending for demo)
                            if (state.trendingAnime.isNotEmpty()) {
                                item {
                                    HeroSection(
                                        anime = state.trendingAnime.first(),
                                        onPlayClick = { onAnimeClick(state.trendingAnime.first().id) },
                                        onMyListClick = { /* TODO Add to list directly */ }
                                    )
                                }
                            }

                            // Trending Section
                            item {
                                SectionRow(
                                    title = "Trending Now",
                                    items = state.trendingAnime,
                                    onItemClick = onAnimeClick,
                                    onSeeAllClick = { onSeeAllClick("Trending Now") }
                                )
                            }

                            // Recent Updates
                            item {
                                SectionRow(
                                    title = "New Episodes",
                                    items = state.recentAnime,
                                    onItemClick = onAnimeClick,
                                    onSeeAllClick = { onSeeAllClick("New Episodes") }
                                )
                            }

                            // Popular
                             item {
                                SectionRow(
                                    title = "Most Popular",
                                    items = state.popularAnime,
                                    onItemClick = onAnimeClick,
                                    onSeeAllClick = { onSeeAllClick("Most Popular") }
                                )
                            }

                            // Movies
                             item {
                                SectionRow(
                                    title = "Top Movies",
                                    items = state.topMovies,
                                    onItemClick = onAnimeClick,
                                    onSeeAllClick = { onSeeAllClick("Top Movies") }
                                )
                            }

                            item { Spacer(modifier = Modifier.height(80.dp)) } // Bottom padding
                        }
                    }
                    is HomeUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = state.message, color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
