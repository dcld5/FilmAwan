package com.decloudius.filmawan.presentation.navigation

object Routes {
    const val GENRES = "genres"
    const val MOVIES = "movies/{genreIds}"
    const val DETAIL = "detail/{movieId}"
    const val PLAYER = "player/{movieId}"

    fun movies(genreIds: List<Int>): String =
        "movies/${genreIds.joinToString(",")}"

    fun detail(movieId: Int): String = "detail/$movieId"

    fun player(movieId: Int): String = "player/$movieId"
}
