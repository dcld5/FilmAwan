package com.decloudius.filmawan.domain.repository

import com.decloudius.filmawan.domain.model.MoviesPage
import com.decloudius.filmawan.domain.model.MovieDetail
import com.decloudius.filmawan.domain.model.ReviewsPage
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getMoviesByGenre(
        genreIds: List<Int>,
        page: Int,
        sortBy: String,
        voteCountGte: Int? = null,
        language: String = "en-US",
    ): Flow<Resource<MoviesPage>>

    fun getMovieDetail(movieId: Int, language: String = "en-US"): Flow<Resource<MovieDetail>>

    fun getMovieReviews(movieId: Int, page: Int, language: String = "en-US"): Flow<Resource<ReviewsPage>>

    fun getMovieTrailer(movieId: Int, language: String = "en-US"): Flow<Resource<Video?>>
}
