package com.decloudius.filmawan.data.remote

import com.decloudius.filmawan.BuildConfig

object TmdbImageUrl {
    fun poster(path: String?, size: String = "w342"): String? = image(path, size)

    fun backdrop(path: String?, size: String = "w780"): String? = image(path, size)

    fun profile(path: String?, size: String = "w185"): String? = image(path, size)

    private fun image(path: String?, size: String): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.TMDB_IMAGE_BASE_URL}$size$it" }
}
