package com.zeni.app.presentation.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun PlayerScreen(
    animeId: Int,
    episodeId: String,
    streamUrl: String,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    LaunchedEffect(streamUrl) {
        viewModel.initializePlayer(animeId, episodeId, streamUrl)
    }

    viewModel.player?.let { player ->
        VideoPlayer(player = player)
    }
}
