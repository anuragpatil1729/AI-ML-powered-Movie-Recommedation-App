package com.example.movieapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movieapp.BuildConfig
import com.example.movieapp.viewmodel.FavoriteMoviesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: FavoriteMoviesViewModel = viewModel(), onMovieClick: (Int) -> Unit) {
    val favoriteMovies by viewModel.favoriteMovies.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchFavoriteMovies(BuildConfig.TMDB_API_KEY)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Favorites") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (favoriteMovies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No favorites yet.")
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2)) {
                    items(favoriteMovies) { movie ->
                        MovieItem(movie = movie, onClick = { onMovieClick(movie.id) })
                    }
                }
            }
        }
    }
}