package com.decloudius.filmawan.domain.model

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Failed(
        val message: String,
        val throwable: Throwable? = null,
    ) : Resource<Nothing>()
}
