package com.decloudius.filmawan.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.decloudius.filmawan.presentation.genres.GenreRoute
import com.decloudius.filmawan.presentation.detail.MovieDetailRoute
import com.decloudius.filmawan.presentation.movies.MovieListRoute
import com.decloudius.filmawan.presentation.player.TrailerPlayerRoute

@Composable
fun FilmAwanNavHost(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.GENRES,
    ) {
        composable(Routes.GENRES) {
            GenreRoute(
                onSearchMovies = { genreIds ->
                    navController.navigate(Routes.movies(genreIds))
                },
            )
        }
        composable(
            route = Routes.MOVIES,
            arguments = listOf(
                navArgument("genreIds") { type = NavType.StringType },
            ),
        ) {
            MovieListRoute(
                onBack = { navController.popBackStack() },
                onMovieClick = { movieId ->
                    navController.navigate(Routes.detail(movieId))
                },
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("movieId") { type = NavType.IntType },
            ),
        ) {
            MovieDetailRoute(
                onBack = { navController.popBackStack() },
                onWatchTrailer = { movieId -> navController.navigate(Routes.player(movieId)) },
            )
        }
        composable(
            route = Routes.PLAYER,
            arguments = listOf(navArgument("movieId") { type = NavType.IntType }),
        ) {
            TrailerPlayerRoute(onBack = { navController.popBackStack() })
        }
    }
}
