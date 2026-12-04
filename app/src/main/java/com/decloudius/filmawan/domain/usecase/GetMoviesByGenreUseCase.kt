package com.decloudius.filmawan.domain.usecase

import com.decloudius.filmawan.domain.model.MoviesPage
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoviesByGenreUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    operator fun invoke(
        genreIds: List<Int>,
        page: Int,
    ): Flow<Resource<MoviesPage>> = repository.getMoviesByGenre(
        genreIds = genreIds,
        page = page,
        sortBy = "popularity.desc",
    )
}
