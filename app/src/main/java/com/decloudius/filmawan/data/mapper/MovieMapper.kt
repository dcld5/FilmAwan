package com.decloudius.filmawan.data.mapper

import com.decloudius.filmawan.data.remote.TmdbImageUrl
import com.decloudius.filmawan.data.remote.dto.DiscoverMovieResponseDto
import com.decloudius.filmawan.data.remote.dto.MovieDto
import com.decloudius.filmawan.domain.model.Movie
import com.decloudius.filmawan.domain.model.MoviesPage

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title,
    posterUrl = TmdbImageUrl.poster(posterPath),
    releaseDate = releaseDate,
    voteAverage = voteAverage,
)

fun DiscoverMovieResponseDto.toDomain(): MoviesPage = MoviesPage(
    page = page,
    totalPages = totalPages,
    movies = results.map { it.toDomain() },
)
