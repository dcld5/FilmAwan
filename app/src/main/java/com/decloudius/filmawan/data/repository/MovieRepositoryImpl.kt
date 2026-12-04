package com.decloudius.filmawan.data.repository

import com.decloudius.filmawan.data.mapper.toDomain
import com.decloudius.filmawan.data.mapper.toMovieDetail
import com.decloudius.filmawan.data.remote.TmdbApiService
import com.decloudius.filmawan.data.remote.toUserMessage
import com.decloudius.filmawan.domain.model.MoviesPage
import com.decloudius.filmawan.domain.model.Resource
import com.decloudius.filmawan.domain.model.Video
import com.decloudius.filmawan.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApiService,
) : MovieRepository {
    override fun getMoviesByGenre(
        genreIds: List<Int>,
        page: Int,
        sortBy: String,
        voteCountGte: Int?,
        language: String,
    ): Flow<Resource<MoviesPage>> = flow {
        emit(Resource.Loading)
        try {
            val response = api.discoverMovies(
                withGenres = genreIds.joinToString(","),
                page = page,
                sortBy = sortBy,
                voteCountGte = voteCountGte,
                language = language,
            )
            emit(Resource.Success(response.toDomain()))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (throwable: Exception) {
            emit(Resource.Failed(throwable.toUserMessage(), throwable))
        }
    }

    override fun getMovieDetail(movieId: Int, language: String) = flow {
        emit(Resource.Loading)
        try {
            emit(Resource.Success(api.getMovieDetail(movieId, language = language).toMovieDetail()))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (throwable: Exception) {
            emit(Resource.Failed(throwable.toUserMessage(), throwable))
        }
    }

    override fun getMovieTrailer(movieId: Int, language: String) = flow {
        emit(Resource.Loading)
        try {
            val trailer = api.getMovieVideos(movieId, language).results
                .map { Video(it.id, it.key, it.name, it.site, it.type, it.official) }
                .filter { it.isTrailer }
                .sortedWith(compareByDescending<Video> { it.official }.thenByDescending { it.name.contains("official", true) })
                .firstOrNull()
            emit(Resource.Success(trailer))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (throwable: Exception) {
            emit(Resource.Failed(throwable.toUserMessage(), throwable))
        }
    }

    override fun getMovieReviews(movieId: Int, page: Int, language: String) = flow {
        emit(Resource.Loading)
        try {
            emit(Resource.Success(api.getMovieReviews(movieId, page, language).toDomain()))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (throwable: Exception) {
            emit(Resource.Failed(throwable.toUserMessage(), throwable))
        }
    }
}
