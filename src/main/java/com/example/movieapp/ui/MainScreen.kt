package com.example.movieapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

sealed class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Search : BottomNavItem("search", "Search", Icons.Default.Search)
    object Favorites : BottomNavItem("favorites", "Favorites", Icons.Default.Favorite)
    object Recommend : BottomNavItem("recommend", "Recommend", Icons.Default.Star)
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Favorites,
        BottomNavItem.Recommend,
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = BottomNavItem.Home.route, Modifier.padding(innerPadding)) {
            composable(BottomNavItem.Home.route) { 
                HomeScreen(onMovieClick = { movieId ->
                    navController.navigate("movieDetail/$movieId")
                }, onSearchClick = {
                    navController.navigate("search")
                })
            }
            composable(BottomNavItem.Search.route) {
                SearchScreen(onSearchClick = { query, minYear, maxYear, minRating, maxRating ->
                    val route = "movieList?query=$query&minYear=$minYear&maxYear=$maxYear&minRating=$minRating&maxRating=$maxRating"
                    navController.navigate(route)
                })
            }
            composable(BottomNavItem.Favorites.route) { 
                FavoritesScreen(onMovieClick = { movieId ->
                    navController.navigate("movieDetail/$movieId")
                }) 
            }
            composable(BottomNavItem.Recommend.route) {
                RecommendationScreen(onSearchClick = { genreId, minYear, maxYear, minRating, maxRating ->
                    val route = "recommendationResults?genreId=$genreId&minYear=$minYear&maxYear=$maxYear&minRating=$minRating&maxRating=$maxRating"
                    navController.navigate(route)
                })
            }
            composable(
                "movieList?query={query}&minYear={minYear}&maxYear={maxYear}&minRating={minRating}&maxRating={maxRating}",
                arguments = listOf(
                    navArgument("query") { type = NavType.StringType; nullable = true },
                    navArgument("minYear") { type = NavType.FloatType },
                    navArgument("maxYear") { type = NavType.FloatType },
                    navArgument("minRating") { type = NavType.FloatType },
                    navArgument("maxRating") { type = NavType.FloatType },
                )
            ) { backStackEntry ->
                val arguments = backStackEntry.arguments!!
                val query = arguments.getString("query")
                val minYear = arguments.getFloat("minYear")
                val maxYear = arguments.getFloat("maxYear")
                val minRating = arguments.getFloat("minRating")
                val maxRating = arguments.getFloat("maxRating")

                MovieList(
                    navController = navController,
                    query = query,
                    minYear = minYear,
                    maxYear = maxYear,
                    minRating = minRating,
                    maxRating = maxRating,
                    onMovieClick = { movieId ->
                        navController.navigate("movieDetail/$movieId")
                    }
                )
            }
            composable(
                "recommendationResults?genreId={genreId}&minYear={minYear}&maxYear={maxYear}&minRating={minRating}&maxRating={maxRating}",
                arguments = listOf(
                    navArgument("genreId") { type = NavType.StringType; nullable = true },
                    navArgument("minYear") { type = NavType.FloatType },
                    navArgument("maxYear") { type = NavType.FloatType },
                    navArgument("minRating") { type = NavType.FloatType },
                    navArgument("maxRating") { type = NavType.FloatType },
                )
            ) { backStackEntry ->
                val arguments = backStackEntry.arguments!!
                val genreId = arguments.getString("genreId")
                val minYear = arguments.getFloat("minYear")
                val maxYear = arguments.getFloat("maxYear")
                val minRating = arguments.getFloat("minRating")
                val maxRating = arguments.getFloat("maxRating")

                RecommendationResultsScreen(
                    genreId = genreId,
                    minYear = minYear,
                    maxYear = maxYear,
                    minRating = minRating,
                    maxRating = maxRating,
                    onMovieClick = { movieId ->
                        navController.navigate("movieDetail/$movieId")
                    }
                )
            }
            composable(
                "movieDetail/{movieId}",
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId")
                if (movieId != null) {
                    MovieDetailScreen(movieId = movieId, navController = navController)
                }
            }
        }
    }
}