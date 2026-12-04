package com.decloudius.filmawan.data.mapper

import com.decloudius.filmawan.data.remote.TmdbImageUrl
import com.decloudius.filmawan.data.remote.dto.MovieDetailDto
import com.decloudius.filmawan.data.remote.dto.ReviewsResponseDto
import com.decloudius.filmawan.domain.model.CastMember
import com.decloudius.filmawan.domain.model.MovieDetail
import com.decloudius.filmawan.domain.model.Review
import com.decloudius.filmawan.domain.model.ReviewsPage
import com.decloudius.filmawan.domain.model.Video

fun MovieDetailDto.toMovieDetail(): MovieDetail = MovieDetail(
    id = id,
    title = title,
    overview = overview,
    posterUrl = TmdbImageUrl.poster(posterPath, "w500"),
    backdropUrl = TmdbImageUrl.backdrop(backdropPath),
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    voteCount = voteCount,
    genres = genres.map { it.toDomain() },
    cast = credits?.cast.orEmpty().sortedBy { it.order }.map {
        CastMember(it.id, it.name, it.character,
            TmdbImageUrl.profile(it.profilePath), it.order)
    },
    director = credits?.crew.orEmpty().firstOrNull {
        it.job.equals("Director", true) }?.name,
    videos = videos?.results.orEmpty().map {
        Video(it.id, it.key, it.name, it.site, it.type, it.official) },
)

fun ReviewsResponseDto.toDomain(): ReviewsPage = ReviewsPage(
    page = page,
    totalPages = totalPages,
    reviews = results.map {
        Review(
            id = it.id,
            author = it.authorDetails?.name?.
            takeIf(String::isNotBlank) ?: it.authorDetails?.username?.
            takeIf(String::isNotBlank) ?: it.author,
            rating = it.authorDetails?.rating,
            date = it.createdAt,
            content = it.content,
            avatarUrl = it.authorDetails?.avatarPath?.let { path ->
                if (path.startsWith("/http")) path.removePrefix("/") else TmdbImageUrl.profile(path)
            },
        )
    },
)
