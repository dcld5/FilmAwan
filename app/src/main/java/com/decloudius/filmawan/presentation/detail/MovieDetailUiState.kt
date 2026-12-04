package com.decloudius.filmawan.presentation.detail

import com.decloudius.filmawan.domain.model.MovieDetail
import com.decloudius.filmawan.domain.model.Review

sealed interface DetailLoadState {
    data object Loading : DetailLoadState
    data class Success(val detail: MovieDetail) : DetailLoadState
    data class Error(val message: String) : DetailLoadState
}

data class MovieDetailUiState(
    val detailState: DetailLoadState = DetailLoadState.Loading,
    val reviews: List<Review> = emptyList(),
    val reviewsLoading: Boolean = true,
    val reviewsAppending: Boolean = false,
    val reviewsError: String? = null,
    val reviewPage: Int = 0,
    val reviewTotalPages: Int = 0,
) {
    val canLoadMoreReviews get() = !reviewsLoading && !reviewsAppending && reviewsError == null && reviewPage < reviewTotalPages
}
