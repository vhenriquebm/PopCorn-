package com.example.popcorn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private enum class MainTab(
    val title: String,
    val icon: ImageVector
) {
    Home("Início", Icons.Filled.Home),
    Search("Pesquisar", Icons.Filled.Search),
    Favorites("Favoritos", Icons.Filled.Favorite)
}

@Composable
fun PopCornNavHost(container: DependencyContainer) {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(MainTab.Home) }

    Scaffold(
        containerColor = PopCornColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF121212),
                contentColor = Color.White
            ) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PopCornColors.Accent,
                            selectedTextColor = PopCornColors.Accent,
                            indicatorColor = PopCornColors.Accent.copy(alpha = 0.16f),
                            unselectedIconColor = Color.White.copy(alpha = 0.72f),
                            unselectedTextColor = Color.White.copy(alpha = 0.72f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            MainTab.Home -> {
                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier.padding(innerPadding)
                ) {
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

            MainTab.Search -> TabPlaceholder(
                title = "Pesquisar",
                message = "Encontre filmes para assistir.",
                icon = Icons.Filled.Search,
                modifier = Modifier.padding(innerPadding)
            )

            MainTab.Favorites -> TabPlaceholder(
                title = "Favoritos",
                message = "Seus filmes favoritos aparecerão aqui.",
                icon = Icons.Filled.Favorite,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun TabPlaceholder(
    title: String,
    message: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PopCornColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PopCornColors.Accent,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 14.sp
            )
        }
    }
}
