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
import com.example.movieapp.viewmodel.RecommendationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationResultsScreen(
    genreId: String?,
    minYear: Float,
    maxYear: Float,
    minRating: Float,
    maxRating: Float,
    onMovieClick: (Int) -> Unit,
    viewModel: RecommendationViewModel = viewModel()
) {
    val recommendedMovies by viewModel.recommendedMovies.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchRecommendations(BuildConfig.TMDB_API_KEY, genreId, minYear, maxYear, minRating, maxRating)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Recommended Movies") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (recommendedMovies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "No recommendations found.")
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2)) {
                    items(recommendedMovies) { movie ->
                        MovieItem(movie = movie, onClick = { onMovieClick(movie.id) })
                    }
                }
            }
        }
    }
}