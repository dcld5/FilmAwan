package com.decloudius.filmawan.data.remote

import com.decloudius.filmawan.data.remote.dto.DiscoverMovieResponseDto
import com.decloudius.filmawan.data.remote.dto.GenreListResponseDto
import com.decloudius.filmawan.data.remote.dto.MovieDetailDto
import com.decloudius.filmawan.data.remote.dto.ReviewsResponseDto
import com.decloudius.filmawan.data.remote.dto.VideosResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApiService {
    @GET("3/genre/movie/list")
    suspend fun getMovieGenres(
        @Query("language") language: String = "en-US",
    ): GenreListResponseDto

    @GET("3/discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") withGenres: String,
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_count.gte") voteCountGte: Int? = null,
        @Query("language") language: String = "en-US",
    ): DiscoverMovieResponseDto

    @GET("3/movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "credits,videos",
        @Query("language") language: String = "en-US",
    ): MovieDetailDto

    @GET("3/movie/{movie_id}/videos")
    suspend fun getMovieVideos(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US",
    ): VideosResponseDto

    @GET("3/movie/{movie_id}/reviews")
    suspend fun getMovieReviews(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US",
    ): ReviewsResponseDto
}

