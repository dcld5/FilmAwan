package com.decloudius.filmawan.presentation.player

import com.decloudius.filmawan.domain.model.Video

sealed interface TrailerPlayerUiState {
    data object Loading : TrailerPlayerUiState
    data class Error(val message: String) : TrailerPlayerUiState
    data object NoTrailer : TrailerPlayerUiState
    data class Ready(val trailer: Video, val startPositionSeconds: Float = 0f) : TrailerPlayerUiState
}
