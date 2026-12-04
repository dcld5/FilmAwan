package com.decloudius.filmawan.presentation.genres

import com.decloudius.filmawan.domain.model.Genre

data class GenreUiState(
    val isLoading: Boolean = false,
    val genres: List<Genre> = emptyList(),
    val filteredGenres: List<Genre> = emptyList(),
    val selectedGenres: List<Genre> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
) {
    val isSearchEnabled: Boolean get() = selectedGenres.isNotEmpty()
    val showEmptySearch: Boolean
        get() = !isLoading && errorMessage == null && genres.isNotEmpty() && filteredGenres.isEmpty()
}
