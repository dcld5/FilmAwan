package com.decloudius.filmawan.data.remote

import com.decloudius.filmawan.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}")
            .header("Accept", "application/json")
            .build()
        return chain.proceed(request)
    }
}
