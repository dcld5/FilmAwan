package com.decloudius.filmawan.domain.usecase

import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.model.Video
import com.decloudius.filmawan.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieTrailerUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    operator fun invoke(movieId: Int): Flow<Resource<Video?>> = repository.getMovieTrailer(movieId)
}
