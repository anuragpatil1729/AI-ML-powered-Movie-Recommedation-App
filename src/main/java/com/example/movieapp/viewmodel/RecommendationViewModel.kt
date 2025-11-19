package com.example.movieapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.network.Movie
import com.example.movieapp.network.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecommendationViewModel : ViewModel() {

    private val repository = MovieRepository()

    private val _recommendedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val recommendedMovies: StateFlow<List<Movie>> = _recommendedMovies.asStateFlow()

    fun fetchRecommendations(
        apiKey: String,
        genreId: String?,
        minYear: Float,
        maxYear: Float,
        minRating: Float,
        maxRating: Float
    ) {
        viewModelScope.launch {
            try {
                val response = repository.discoverMovies(
                    apiKey = apiKey,
                    page = 1,
                    withGenres = genreId,
                    minYear = minYear.toInt().toString(),
                    maxYear = maxYear.toInt().toString(),
                    minRating = minRating,
                    maxRating = maxRating
                )
                _recommendedMovies.value = response.results
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}