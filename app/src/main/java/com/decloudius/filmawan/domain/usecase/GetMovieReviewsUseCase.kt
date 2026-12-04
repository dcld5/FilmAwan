package com.decloudius.filmawan.domain.usecase

import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.model.ReviewsPage
import com.decloudius.filmawan.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieReviewsUseCase @Inject constructor(private val repository: MovieRepository) {
    operator fun invoke(movieId: Int, page: Int): Flow<Resource<ReviewsPage>> = repository.getMovieReviews(movieId, page)
}
