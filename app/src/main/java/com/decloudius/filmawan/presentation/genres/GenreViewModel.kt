package com.decloudius.filmawan.presentation.genres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decloudius.filmawan.domain.model.Genre
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.usecase.GetMovieGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class GenreViewModel @Inject constructor(
    private val getMovieGenres: GetMovieGenresUseCase,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filterQuery = MutableStateFlow("")
    private val selectedGenreIds = MutableStateFlow<Set<Int>>(emptySet())
    private val genresResource = MutableStateFlow<Resource<List<Genre>>>(Resource.Loading)

    val uiState: StateFlow<GenreUiState> = combine(
        genresResource,
        filterQuery,
        searchQuery,
        selectedGenreIds,
    ) { resource, query, rawQuery, selectedIds ->
        when (resource) {
            is Resource.Loading -> GenreUiState(
                isLoading = true,
                searchQuery = rawQuery,
            )
            is Resource.Failed -> GenreUiState(
                isLoading = false,
                errorMessage = resource.message,
                searchQuery = rawQuery,
            )
            is Resource.Success -> {
                val genres = resource.data
                val selected = genres.filter { it.id in selectedIds }
                val filtered = if (query.isBlank()) {
                    genres
                } else {
                    genres.filter { it.name.contains(query, ignoreCase = true) }
                }
                GenreUiState(
                    isLoading = false,
                    genres = genres,
                    filteredGenres = filtered,
                    selectedGenres = selected,
                    searchQuery = rawQuery,
                    errorMessage = null,
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GenreUiState(isLoading = true),
    )

    init {
        viewModelScope.launch {
            searchQuery
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collect { query ->
                    filterQuery.value = query
                }
        }
        loadGenres()
    }

    fun loadGenres() {
        viewModelScope.launch {
            getMovieGenres().collect { resource ->
                genresResource.value = resource
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onGenreClick(genre: Genre) {
        selectedGenreIds.update { current ->
            if (genre.id in current) current - genre.id else current + genre.id
        }
    }

    fun onRemoveSelectedGenre(genreId: Int) {
        selectedGenreIds.update { it - genreId }
    }

    fun onClearAllSelected() {
        selectedGenreIds.value = emptySet()
    }

    fun selectedGenreIdsInOrder(): List<Int> =
        uiState.value.selectedGenres.map { it.id }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}
