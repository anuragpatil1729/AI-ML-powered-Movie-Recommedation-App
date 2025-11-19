package com.example.movieapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.FavoritesManager
import com.example.movieapp.network.Movie
import com.example.movieapp.network.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoriteMoviesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository()
    private val favoritesManager = FavoritesManager(application)

    private val _favoriteMovies = MutableStateFlow<List<Movie>>(emptyList())
    val favoriteMovies: StateFlow<List<Movie>> = _favoriteMovies.asStateFlow()

    fun fetchFavoriteMovies(apiKey: String) {
        viewModelScope.launch {
            val favoriteIds = favoritesManager.getFavoriteMovies()
            val movies = favoriteIds.mapNotNull { id ->
                try {
                    repository.getMovieDetails(apiKey, id).let { movieDetails -> 
                        Movie(movieDetails.id, movieDetails.title, movieDetails.overview, movieDetails.posterPath, movieDetails.backdropPath)
                    }
                } catch (e: Exception) {
                    null
                }
            }
            _favoriteMovies.value = movies
        }
    }
}