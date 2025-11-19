package com.example.movieapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.movieapp.BuildConfig
import com.example.movieapp.network.Genre
import com.example.movieapp.viewmodel.MovieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieList(
    navController: NavController,
    query: String?,
    minYear: Float,
    maxYear: Float,
    minRating: Float,
    maxRating: Float,
    onMovieClick: (Int) -> Unit,
    viewModel: MovieViewModel = viewModel()
) {
    val movies by viewModel.movies.collectAsState()
    val genres by viewModel.genres.collectAsState()
    val selectedGenre by viewModel.selectedGenre.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val gridState = rememberLazyGridState()

    LaunchedEffect(Unit) {
        viewModel.fetchGenres(BuildConfig.TMDB_API_KEY)
        if (query != null) {
            viewModel.searchMovies(BuildConfig.TMDB_API_KEY, query)
        } else {
            viewModel.discoverMovies(
                apiKey = BuildConfig.TMDB_API_KEY,
                minYear = minYear.toString(),
                maxYear = maxYear.toString(),
                minRating = minRating,
                maxRating = maxRating
            )
        }
    }

    val loadMore by remember {
        derivedStateOf {
            val lastVisibleItemIndex = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItemIndex >= movies.size - 5 && movies.isNotEmpty()
        }
    }

    LaunchedEffect(loadMore, selectedGenre) {
        if (loadMore && !isLoading) {
            if (query != null) {
                viewModel.searchMovies(BuildConfig.TMDB_API_KEY, query)
            } else {
                viewModel.discoverMovies(
                    apiKey = BuildConfig.TMDB_API_KEY,
                    minYear = minYear.toString(),
                    maxYear = maxYear.toString(),
                    minRating = minRating,
                    maxRating = maxRating
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movies") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            GenreList(genres = genres, selectedGenre = selectedGenre, onGenreSelected = {
                viewModel.selectGenre(it)
                if (query != null) {
                    viewModel.searchMovies(BuildConfig.TMDB_API_KEY, query)
                } else {
                    viewModel.discoverMovies(
                        apiKey = BuildConfig.TMDB_API_KEY,
                        minYear = minYear.toString(),
                        maxYear = maxYear.toString(),
                        minRating = minRating,
                        maxRating = maxRating
                    )
                }
            })

            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading && movies.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (error != null) {
                    Text(text = error ?: "", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) { 
                        items(movies) { movie ->
                            MovieItem(movie = movie) {
                                onMovieClick(movie.id)
                            }
                        }

                        if (isLoading && movies.isNotEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreList(genres: List<Genre>, selectedGenre: Genre?, onGenreSelected: (Genre?) -> Unit) {
    LazyRow(contentPadding = PaddingValues(8.dp)) {
        item {
            Button(onClick = { onGenreSelected(null) }, modifier = Modifier.padding(end = 8.dp)) {
                Text("All")
            }
        }
        items(genres) { genre ->
            FilterChip(
                selected = selectedGenre == genre,
                onClick = { onGenreSelected(genre) },
                label = { Text(genre.name) },
                modifier = Modifier.padding(end = 8.dp)
            )
        }
    }
}
