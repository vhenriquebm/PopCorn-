package com.example.popcorn.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.popcorn.di.DependencyContainer
import com.example.popcorn.ui.details.MovieDetailsScreen
import com.example.popcorn.ui.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class DetailsRoute(val movieId: Int)

@Composable
fun PopCornNavHost(container: DependencyContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                container = container,
                onMovieClick = { movieId ->
                    navController.navigate(DetailsRoute(movieId))
                }
            )
        }
        composable<DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<DetailsRoute>()
            MovieDetailsScreen(
                container = container,
                movieId = route.movieId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
