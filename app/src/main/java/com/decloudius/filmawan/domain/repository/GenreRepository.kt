package com.decloudius.filmawan.domain.repository

import com.decloudius.filmawan.domain.model.Genre
import com.decloudius.filmawan.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface GenreRepository {
    fun getMovieGenres(): Flow<Resource<List<Genre>>>
}
