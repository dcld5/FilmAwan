package com.decloudius.filmawan.presentation.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.decloudius.filmawan.R
import com.decloudius.filmawan.presentation.common.ErrorState
import com.decloudius.filmawan.presentation.common.EmptyState
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.loadOrCueVideo

@Composable
fun TrailerPlayerRoute(
    onBack: () -> Unit,
    viewModel: TrailerPlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrailerPlayerScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::loadTrailer,
        onPositionChanged = viewModel::savePosition,
    )
}

@Composable
fun TrailerPlayerScreen(
    state: TrailerPlayerUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPositionChanged: (Float) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.player_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
            )
        },
    ) { padding ->
        when (state) {
            TrailerPlayerUiState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            is TrailerPlayerUiState.Error -> ErrorState(
                icon = Icons.Default.ErrorOutline,
                message = state.message,
                retryLabel = stringResource(R.string.action_retry),
                onRetry = onRetry,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
            TrailerPlayerUiState.NoTrailer -> EmptyState(
                icon = Icons.Default.PlayCircle,
                title = stringResource(R.string.player_no_trailer),
                modifier = Modifier.fillMaxSize().padding(padding),
            )
            is TrailerPlayerUiState.Ready -> Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = state.trailer.name,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                YouTubeTrailer(
                    videoId = state.trailer.key,
                    startPositionSeconds = state.startPositionSeconds,
                    onPositionChanged = onPositionChanged,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                )
            }
        }
    }
}

@Composable
private fun YouTubeTrailer(
    videoId: String,
    startPositionSeconds: Float,
    onPositionChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val playerView = remember(context) { YouTubePlayerView(context) }

    AndroidView(
        modifier = modifier,
        factory = {
            playerView.apply {
                lifecycleOwner.lifecycle.addObserver(this)
                addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                    override fun onReady(player: YouTubePlayer) {
                        player.loadOrCueVideo(lifecycleOwner.lifecycle, videoId, startPositionSeconds)
                    }

                    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                        onPositionChanged(second)
                    }
                })
            }
        },
        update = { },
    )

    DisposableEffect(lifecycleOwner, playerView) {
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(playerView)
            playerView.release()
        }
    }
}
