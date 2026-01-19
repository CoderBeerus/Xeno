package com.zeni.app.ui.mylist

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zeni.app.data.local.entity.BookmarkEntity
import com.zeni.app.domain.model.Anime
import com.zeni.app.ui.components.AnimeCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyListScreen(
    onAnimeClick: (Int) -> Unit,
    viewModel: MyListViewModel = hiltViewModel()
) {
    val bookmarks by viewModel.bookmarks.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My List") })
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            items(bookmarks) { bookmark ->
                AnimeCard(
                    anime = bookmark.toAnime(),
                    onClick = onAnimeClick
                )
            }
        }
    }
}

private fun BookmarkEntity.toAnime(): Anime {
    return Anime(
        id = this.animeId,
        title = this.title,
        coverImage = this.coverImage,
        bannerImage = null,
        description = "",
        rating = null,
        episodes = null,
        status = "",
        format = null,
        nextAiringEpisode = null
    )
}
