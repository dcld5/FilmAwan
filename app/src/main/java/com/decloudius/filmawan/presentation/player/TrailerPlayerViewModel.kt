package com.decloudius.filmawan.presentation.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.usecase.GetMovieTrailerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class TrailerPlayerViewModel @Inject constructor(
    private val getMovieTrailer: GetMovieTrailerUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val movieId = savedStateHandle.get<Int>("movieId") ?: 0
    private val savedState = savedStateHandle
    private val _uiState = MutableStateFlow<TrailerPlayerUiState>(TrailerPlayerUiState.Loading)
    val uiState: StateFlow<TrailerPlayerUiState> = _uiState.asStateFlow()

    init { loadTrailer() }

    fun loadTrailer() {
        if (movieId <= 0) {
            _uiState.value = TrailerPlayerUiState.NoTrailer
            return
        }
        viewModelScope.launch {
            getMovieTrailer(movieId).collect { result ->
                when (result) {
                    Resource.Loading -> _uiState.value = TrailerPlayerUiState.Loading
                    is Resource.Failed -> _uiState.value = TrailerPlayerUiState.Error(result.message)
                    is Resource.Success -> {
                        val trailer = result.data
                        _uiState.value = if (trailer == null) TrailerPlayerUiState.NoTrailer
                        else TrailerPlayerUiState.Ready(trailer, savedState.get<Float>(POSITION_KEY) ?: 0f)
                    }
                }
            }
        }
    }

    fun savePosition(seconds: Float) {
        savedState[POSITION_KEY] = seconds.coerceAtLeast(0f)
        val current = _uiState.value
        if (current is TrailerPlayerUiState.Ready) {
            _uiState.value = current.copy(startPositionSeconds = seconds.coerceAtLeast(0f))
        }
    }

    private companion object { const val POSITION_KEY = "trailer_position_seconds" }
}
