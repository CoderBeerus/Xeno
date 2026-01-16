package com.zeni.app.presentation.player

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.zeni.app.data.local.dao.WatchHistoryDao
import com.zeni.app.data.local.entity.WatchHistoryEntity
import com.zeni.app.domain.repository.SourceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val app: Application,
    private val sourceRepository: SourceRepository,
    private val dataSourceFactory: androidx.media3.datasource.DataSource.Factory,
    private val watchHistoryDao: WatchHistoryDao
) : ViewModel() {

    private var _player: ExoPlayer? = null
    val player: ExoPlayer? get() = _player

    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState

    private var progressJob: Job? = null
    private var currentUrl: String? = null

    private var currentAnimeId: Int = 0
    private var currentEpisodeId: String = ""

    fun initializePlayer(animeId: Int, episodeId: String, url: String) {
        currentAnimeId = animeId
        currentEpisodeId = episodeId

        if (_player == null) {
            val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
            _player = ExoPlayer.Builder(app)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()
        }

        if (currentUrl != url) {
            currentUrl = url
            val mediaItem = MediaItem.fromUri(url)
            _player?.setMediaItem(mediaItem)
            _player?.prepare()

            // Check for existing history to resume
            viewModelScope.launch {
                val history = watchHistoryDao.getHistoryForEpisode(animeId, episodeId)
                if (history != null && history.position > 0) {
                     _player?.seekTo(history.position)
                }
                _player?.playWhenReady = true
            }

            _uiState.value = PlayerUiState.Playing

            startProgressTracking()
        }
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                delay(5000)
                _player?.let { player ->
                    if (player.isPlaying) {
                        saveProgress(player.currentPosition, player.duration)
                    }
                }
            }
        }
    }

    private fun saveProgress(position: Long, duration: Long) {
        if (currentAnimeId == 0 || currentEpisodeId.isEmpty()) return

        viewModelScope.launch {
            // Parse episode number safely from ID or just store 0 if unknown
            // Assuming episodeId might look like "ep-1", "1", etc.
            val epNum = currentEpisodeId.replace(Regex("[^0-9.]"), "").toIntOrNull() ?: 0

            watchHistoryDao.saveHistory(
                WatchHistoryEntity(
                    animeId = currentAnimeId,
                    lastEpisodeId = currentEpisodeId,
                    lastEpisodeNumber = epNum,
                    position = position,
                    duration = duration
                )
            )
        }
    }

    fun releasePlayer() {
        progressJob?.cancel()
        _player?.release()
        _player = null
        currentUrl = null
    }

    override fun onCleared() {
        super.onCleared()
        releasePlayer()
    }
}

sealed class PlayerUiState {
    object Loading : PlayerUiState()
    object Playing : PlayerUiState()
    data class Error(val message: String) : PlayerUiState()
}
