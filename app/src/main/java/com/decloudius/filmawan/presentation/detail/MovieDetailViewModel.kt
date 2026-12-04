package com.decloudius.filmawan.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.usecase.GetMovieDetailUseCase
import com.decloudius.filmawan.domain.usecase.GetMovieReviewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val getMovieDetail: GetMovieDetailUseCase,
    private val getMovieReviews: GetMovieReviewsUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val movieId = savedStateHandle.get<Int>("movieId") ?: 0
    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()
    private var detailJob: Job? = null
    private var reviewsJob: Job? = null

    init { refreshDetail(); loadReviews(1, reset = true) }

    fun refreshDetail() {
        detailJob?.cancel()
        _uiState.update { it.copy(detailState = DetailLoadState.Loading) }
        detailJob = viewModelScope.launch {
            getMovieDetail(movieId).collect { result ->
                when (result) {
                    Resource.Loading -> Unit
                    is Resource.Failed -> _uiState.update { it.copy(detailState = DetailLoadState.Error(result.message)) }
                    is Resource.Success -> _uiState.update { it.copy(detailState = DetailLoadState.Success(result.data)) }
                }
            }
        }
    }

    fun refreshReviews() = loadReviews(1, reset = true)
    fun retryReviews() {
        val state = _uiState.value
        if (state.reviews.isNotEmpty()) loadReviews(state.reviewPage + 1, reset = false) else refreshReviews()
    }
    fun loadNextReviews() {
        val state = _uiState.value
        if (state.canLoadMoreReviews) loadReviews(state.reviewPage + 1, reset = false)
    }

    private fun loadReviews(page: Int, reset: Boolean) {
        if (movieId <= 0 || (!reset && (_uiState.value.reviewsAppending || _uiState.value.reviewsLoading))) return
        reviewsJob?.cancel()
        _uiState.update { state ->
            if (reset) state.copy(reviewsLoading = true, reviewsAppending = false, reviewsError = null, reviews = emptyList(), reviewPage = 0)
            else state.copy(reviewsAppending = true, reviewsError = null)
        }
        reviewsJob = viewModelScope.launch {
            getMovieReviews(movieId, page).collect { result ->
                when (result) {
                    Resource.Loading -> Unit
                    is Resource.Failed -> _uiState.update { it.copy(reviewsLoading = false, reviewsAppending = false, reviewsError = result.message) }
                    is Resource.Success -> _uiState.update { state ->
                        val incoming = result.data.reviews
                        val merged = if (reset) incoming.distinctBy { it.id } else {
                            val seen = state.reviews.mapTo(mutableSetOf()) { it.id }
                            state.reviews + incoming.filter { seen.add(it.id) }
                        }
                        state.copy(reviews = merged, reviewsLoading = false, reviewsAppending = false, reviewsError = null, reviewPage = result.data.page, reviewTotalPages = result.data.totalPages)
                    }
                }
            }
        }
    }
}
