package com.decloudius.filmawan.presentation.movies

import com.decloudius.filmawan.domain.model.Movie

data class MovieListUiState(
    val isInitialLoading: Boolean = false,
    val movies: List<Movie> = emptyList(),
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val isAppending: Boolean = false,
    val errorMessage: String? = null,
    val appendErrorMessage: String? = null,
) {
    val showEmpty: Boolean
        get() = !isInitialLoading && errorMessage == null && movies.isEmpty()

    val canLoadMore: Boolean
        get() = !isInitialLoading && currentPage > 0 &&
            currentPage < totalPages &&
            !isAppending &&
            appendErrorMessage == null &&
            errorMessage == null
}
