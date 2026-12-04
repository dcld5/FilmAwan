package com.decloudius.filmawan.di

import com.decloudius.filmawan.data.repository.GenreRepositoryImpl
import com.decloudius.filmawan.data.repository.MovieRepositoryImpl
import com.decloudius.filmawan.domain.repository.GenreRepository
import com.decloudius.filmawan.domain.repository.MovieRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGenreRepository(impl: GenreRepositoryImpl): GenreRepository

    @Binds
    @Singleton
    abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository
}

