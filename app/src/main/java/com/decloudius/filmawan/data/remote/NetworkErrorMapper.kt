package com.decloudius.filmawan.data.remote

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException -> "No internet connection. Check your network and try again."
    is SocketTimeoutException -> "The request timed out. Please try again."
    is IOException -> "Network error. Please try again."
    is HttpException -> when (code()) {
        401 -> "Authentication failed. Check your TMDB access token."
        404 -> "The requested resource was not found."
        429 -> "Too many requests. Please wait a moment and try again."
        in 500..599 -> "TMDB is temporarily unavailable. Please try again later."
        else -> "Something went wrong (HTTP ${code()})."
    }
    else -> localizedMessage?.takeIf { it.isNotBlank() } ?: "Something went wrong. Please try again."
}
