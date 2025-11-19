package com.example.movieapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.movieapp.BuildConfig
import com.example.movieapp.network.Movie
import com.example.movieapp.viewmodel.MovieViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MovieViewModel = viewModel(), onMovieClick: (Int) -> Unit, onSearchClick: () -> Unit) {
    val popularMovies by viewModel.movies.collectAsState()
    val topRatedMovies by viewModel.topRatedMovies.collectAsState()
    val upcomingMovies by viewModel.upcomingMovies.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchHomeScreenMovies(BuildConfig.TMDB_API_KEY)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movie App") },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                MovieBanner(movie = popularMovies.firstOrNull(), onMovieClick = onMovieClick)
            }
            item {
                MovieList(title = "Popular", movies = popularMovies, onMovieClick = onMovieClick)
            }
            item {
                MovieList(title = "Top Rated", movies = topRatedMovies, onMovieClick = onMovieClick)
            }
            item {
                MovieList(title = "Upcoming", movies = upcomingMovies, onMovieClick = onMovieClick)
            }
        }
    }
}

@Composable
fun MovieBanner(movie: Movie?, onMovieClick: (Int) -> Unit) {
    movie?.let { movie ->
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clickable { onMovieClick(movie.id) }) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500/${movie.backdropPath}",
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun MovieList(title: String, movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow {
            items(movies) { movie ->
                MovieItem(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}
