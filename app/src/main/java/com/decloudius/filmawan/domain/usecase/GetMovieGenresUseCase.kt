package com.decloudius.filmawan.domain.usecase

import com.decloudius.filmawan.domain.model.Genre
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.repository.GenreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieGenresUseCase @Inject constructor(
    private val repository: GenreRepository,
) {
    operator fun invoke(): Flow<Resource<List<Genre>>> = repository.getMovieGenres()
}
