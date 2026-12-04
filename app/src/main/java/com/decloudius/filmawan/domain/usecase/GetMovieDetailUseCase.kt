package com.decloudius.filmawan.domain.usecase

import com.decloudius.filmawan.domain.model.MovieDetail
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieDetailUseCase @Inject constructor(private val repository: MovieRepository) {
    operator fun invoke(movieId: Int): Flow<Resource<MovieDetail>> = repository.getMovieDetail(movieId)
}
