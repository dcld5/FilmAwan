package com.decloudius.filmawan.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decloudius.filmawan.domain.model.Movie
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.usecase.GetMoviesByGenreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val getMoviesByGenre: GetMoviesByGenreUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val genreIds: List<Int> = savedStateHandle
        .get<String>(GENRE_IDS_ARG)
        .orEmpty()
        .split(",")
        .mapNotNull { it.trim().toIntOrNull() }

    private val _uiState = MutableStateFlow(MovieListUiState())
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        loadPage(page = 1, reset = true)
    }

    fun retryAppend() {
        val state = _uiState.value
        if (state.isInitialLoading || state.isAppending || state.appendErrorMessage == null) return
        if (state.currentPage > 0 && state.currentPage < state.totalPages) {
            loadPage(page = state.currentPage + 1, reset = false)
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.canLoadMore) return
        loadPage(page = state.currentPage + 1, reset = false)
    }

    private fun loadPage(page: Int, reset: Boolean) {
        if (genreIds.isEmpty()) {
            _uiState.update {
                MovieListUiState(
                    isInitialLoading = false,
                    errorMessage = "No genres selected.",
                )
            }
            return
        }

        if (!reset && (_uiState.value.isInitialLoading || _uiState.value.isAppending)) return
        loadJob?.cancel()
        // Publish before launching: scroll/retry callbacks may repeat before collection starts.
        _uiState.update { state ->
            if (reset) {
                MovieListUiState(isInitialLoading = true)
            } else {
                state.copy(isAppending = true, appendErrorMessage = null)
            }
        }
        loadJob = viewModelScope.launch {
            getMoviesByGenre(
                genreIds = genreIds,
                page = page,
            ).collect { resource ->
                when (resource) {
                    is Resource.Loading -> Unit

                    is Resource.Failed -> {
                        _uiState.update { state ->
                            if (reset || state.movies.isEmpty()) {
                                state.copy(
                                    isInitialLoading = false,
                                    isAppending = false,
                                    errorMessage = resource.message,
                                    appendErrorMessage = null,
                                )
                            } else {
                                state.copy(
                                    isAppending = false,
                                    appendErrorMessage = resource.message,
                                )
                            }
                        }
                    }

                    is Resource.Success -> {
                        val pageData = resource.data
                        _uiState.update { state ->
                            val merged = if (reset) {
                                pageData.movies.distinctBy { it.id }
                            } else {
                                mergeMovies(state.movies, pageData.movies)
                            }
                            state.copy(
                                isInitialLoading = false,
                                isAppending = false,
                                movies = merged,
                                currentPage = pageData.page,
                                totalPages = pageData.totalPages,
                                errorMessage = null,
                                appendErrorMessage = null,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun mergeMovies(existing: List<Movie>, incoming: List<Movie>): List<Movie> {
        if (incoming.isEmpty()) return existing
        val seen = existing.mapTo(mutableSetOf()) { it.id }
        return existing + incoming.filter { seen.add(it.id) }
    }

    companion object {
        const val GENRE_IDS_ARG = "genreIds"
    }
}
