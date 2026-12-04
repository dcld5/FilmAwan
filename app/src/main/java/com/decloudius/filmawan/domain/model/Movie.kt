package com.decloudius.filmawan.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val posterUrl: String?,
    val releaseDate: String?,
    val voteAverage: Double,
) {
    val releaseYear: String?
        get() = releaseDate
            ?.take(4)
            ?.takeIf { year -> year.length == 4 && year.all(Char::isDigit) }
}

data class MoviesPage(
    val page: Int,
    val totalPages: Int,
    val movies: List<Movie>,
)
