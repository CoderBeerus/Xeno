package com.zeni.app.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun PlayerScreen(
    animeId: Int,
    episodeId: String,
    streamUrl: String,
    onBack: () -> Unit = {},
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(streamUrl) {
        viewModel.initializePlayer(animeId, episodeId, streamUrl)
    }

    // Lifecycle Observer for Auto-Pause
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.player?.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Immersive Mode (Hide System Bars)
    DisposableEffect(Unit) {
        if (activity != null) {
            val window = activity.window
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)

            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())

            onDispose {
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        } else {
            onDispose { }
        }
    }

    // Player State for UI
    var isControlsVisible by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentTime by remember { mutableLongStateOf(0L) }
    var totalTime by remember { mutableLongStateOf(0L) }
    var bufferedPercentage by remember { mutableIntStateOf(0) }

    // Gesture States
    var showGestureOverlay by remember { mutableStateOf(false) }
    var gestureIcon by remember { mutableStateOf<ImageVector?>(null) }
    var gestureText by remember { mutableStateOf("") }

    // Auto-hide controls
    LaunchedEffect(isControlsVisible, isPlaying) {
        if (isControlsVisible && isPlaying) {
            delay(3000)
            isControlsVisible = false
        }
    }

    // Periodic update of player status
    LaunchedEffect(viewModel.player) {
        while (true) {
            viewModel.player?.let { player ->
                isPlaying = player.isPlaying
                currentTime = player.currentPosition
                totalTime = player.duration.coerceAtLeast(0L)
                bufferedPercentage = player.bufferedPercentage
            }
            delay(500) // Update every 500ms
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. Video Player Layer
        viewModel.player?.let { player ->
            VideoPlayer(player = player)
        }

        // 2. Gesture Capture Layer (Invisible)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            val width = size.width
                            if (offset.x < width / 2) {
                                // Rewind 10s
                                viewModel.player?.let {
                                    it.seekTo((it.currentPosition - 10000).coerceAtLeast(0))
                                    currentTime = it.currentPosition
                                    gestureIcon = null
                                    gestureText = "-10s"
                                    showGestureOverlay = true
                                }
                            } else {
                                // Forward 10s
                                viewModel.player?.let {
                                    it.seekTo(it.currentPosition + 10000)
                                    currentTime = it.currentPosition
                                    gestureIcon = null
                                    gestureText = "+10s"
                                    showGestureOverlay = true
                                }
                            }
                        },
                        onTap = {
                            isControlsVisible = !isControlsVisible
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { showGestureOverlay = true },
                        onDragEnd = {
                        }
                    ) { change, dragAmount ->
                        val width = size.width
                        val isLeft = change.position.x < width / 2
                        val sensitivity = 0.01f

                        if (isLeft) {
                            // Brightness
                            activity?.window?.attributes?.let { attributes ->
                                var brightness = attributes.screenBrightness
                                if (brightness < 0) brightness = 0.5f
                                brightness = (brightness - dragAmount * sensitivity / 5).coerceIn(0.01f, 1f)
                                attributes.screenBrightness = brightness
                                activity.window.attributes = attributes

                                gestureIcon = Icons.Default.BrightnessMedium
                                gestureText = "${(brightness * 100).toInt()}%"
                            }
                        } else {
                            // Volume
                            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

                            if (abs(dragAmount) > 10) {
                                val direction = if (dragAmount > 0) -1 else 1
                                val newVolume = (currentVolume + direction).coerceIn(0, maxVolume)
                                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVolume, 0)

                                gestureIcon = Icons.Default.VolumeUp
                                gestureText = "${(newVolume * 100 / maxVolume)}%"
                            }
                        }
                    }
                }
        )

        // 3. UI Controls Layer
        PlayerControls(
            isVisible = isControlsVisible,
            isPlaying = isPlaying,
            title = "Episode $episodeId",
            currentTime = currentTime,
            totalTime = totalTime,
            bufferPercentage = bufferedPercentage,
            onPauseToggle = {
                viewModel.player?.let {
                    if (it.isPlaying) it.pause() else it.play()
                    isPlaying = it.isPlaying
                    isControlsVisible = true
                }
            },
            onSeek = { pos ->
                viewModel.player?.seekTo(pos)
                currentTime = pos
                isControlsVisible = true
            },
            onBack = {
                onBack()
            },
            onForward10 = {
                viewModel.player?.let {
                    it.seekTo(it.currentPosition + 10000)
                    isControlsVisible = true
                }
            },
            onReplay10 = {
                viewModel.player?.let {
                    it.seekTo((it.currentPosition - 10000).coerceAtLeast(0))
                    isControlsVisible = true
                }
            }
        )

        // 4. Gesture Feedback Overlay
        AnimatedVisibility(
            visible = showGestureOverlay,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    gestureIcon?.let {
                        Icon(it, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                    }
                    Text(
                        text = gestureText,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Auto hide overlay
            LaunchedEffect(gestureText, showGestureOverlay) {
                if (showGestureOverlay) {
                    delay(1000)
                    showGestureOverlay = false
                }
            }
        }

        // 5. Loading/Error State
        when (val state = uiState) {
            is PlayerUiState.Loading -> {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            is PlayerUiState.Error -> {
                Text(
                    text = state.message,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            else -> {}
        }
    }
}
