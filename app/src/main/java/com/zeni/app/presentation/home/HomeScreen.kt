package com.zeni.app.presentation.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zeni.app.presentation.components.AnimeCard
import com.zeni.app.presentation.components.ContinueWatchingCard

@Composable
fun HomeScreen(
    onAnimeClick: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val trending by viewModel.trendingState.collectAsState()
    val recent by viewModel.recentState.collectAsState()
    val continueWatching by viewModel.continueWatchingState.collectAsState()
    val animeCache by viewModel.animeCache.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (continueWatching.isNotEmpty()) {
            Text(text = "Continue Watching", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow {
                items(continueWatching) { history ->
                    ContinueWatchingCard(
                        history = history,
                        anime = animeCache[history.animeId],
                        onClick = onAnimeClick
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Text(text = "Trending Anime", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow {
            items(trending) { anime ->
                AnimeCard(anime = anime, onClick = onAnimeClick)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Recently Updated", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow {
            items(recent) { anime ->
                AnimeCard(anime = anime, onClick = onAnimeClick)
            }
        }
    }
}
