package com.decloudius.filmawan.data.repository

import com.decloudius.filmawan.data.mapper.toDomain
import com.decloudius.filmawan.data.remote.TmdbApiService
import com.decloudius.filmawan.data.remote.toUserMessage
import com.decloudius.filmawan.domain.model.Genre
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.repository.GenreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GenreRepositoryImpl @Inject constructor(
    private val api: TmdbApiService,
) : GenreRepository {
    override fun getMovieGenres(): Flow<Resource<List<Genre>>> = flow {
        emit(Resource.Loading)
        try {
            val genres = api.getMovieGenres().genres.map { it.toDomain() }
            emit(Resource.Success(genres))
        } catch (throwable: Throwable) {
            emit(Resource.Failed(throwable.toUserMessage(), throwable))
        }
    }
}
