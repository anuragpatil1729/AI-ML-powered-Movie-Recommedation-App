package com.example.movieapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.movieapp.data.FavoritesManager
import com.example.movieapp.network.Genre
import com.example.movieapp.network.Movie
import com.example.movieapp.network.MovieDetails
import com.example.movieapp.network.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MovieRepository()
    private val favoritesManager = FavoritesManager(application)

    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _topRatedMovies = MutableStateFlow<List<Movie>>(emptyList())
    val topRatedMovies: StateFlow<List<Movie>> = _topRatedMovies.asStateFlow()

    private val _upcomingMovies = MutableStateFlow<List<Movie>>(emptyList())
    val upcomingMovies: StateFlow<List<Movie>> = _upcomingMovies.asStateFlow()

    private val _genres = MutableStateFlow<List<Genre>>(emptyList())
    val genres: StateFlow<List<Genre>> = _genres.asStateFlow()

    private val _selectedGenre = MutableStateFlow<Genre?>(null)
    val selectedGenre: StateFlow<Genre?> = _selectedGenre.asStateFlow()

    private val _movieDetails = MutableStateFlow<MovieDetails?>(null)
    val movieDetails: StateFlow<MovieDetails?> = _movieDetails.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private var currentPage = 1
    private var isFetching = false

    init {
        _favorites.value = favoritesManager.getFavoriteMovies()
    }

    fun addFavorite(movieId: Int) {
        favoritesManager.addFavorite(movieId)
        _favorites.value = favoritesManager.getFavoriteMovies()
        _isFavorite.value = true
    }

    fun removeFavorite(movieId: Int) {
        favoritesManager.removeFavorite(movieId)
        _favorites.value = favoritesManager.getFavoriteMovies()
        _isFavorite.value = false
    }

    fun isFavorite(movieId: Int) {
        _isFavorite.value = _favorites.value.contains(movieId)
    }

    fun fetchHomeScreenMovies(apiKey: String) {
        fetchPopularMovies(apiKey)
        fetchTopRatedMovies(apiKey)
        fetchUpcomingMovies(apiKey)
    }

    private fun fetchPopularMovies(apiKey: String) {
        viewModelScope.launch {
            try {
                val response = repository.discoverMovies(apiKey, 1, null, "1900-01-01", "2024-12-31", 0f, 10f)
                _movies.value = response.results
            } catch (e: Exception) {
                _error.value = "Failed to fetch popular movies: ${e.message}"
            }
        }
    }

    private fun fetchTopRatedMovies(apiKey: String) {
        viewModelScope.launch {
            try {
                val response = repository.getTopRatedMovies(apiKey, 1)
                _topRatedMovies.value = response.results
            } catch (e: Exception) {
                _error.value = "Failed to fetch top rated movies: ${e.message}"
            }
        }
    }

    private fun fetchUpcomingMovies(apiKey: String) {
        viewModelScope.launch {
            try {
                val response = repository.getUpcomingMovies(apiKey, 1)
                _upcomingMovies.value = response.results
            } catch (e: Exception) {
                _error.value = "Failed to fetch upcoming movies: ${e.message}"
            }
        }
    }

    fun fetchGenres(apiKey: String) {
        viewModelScope.launch {
            try {
                val response = repository.getGenres(apiKey)
                _genres.value = response.genres
            } catch (e: Exception) {
                _error.value = "Failed to fetch genres: ${e.message}"
            }
        }
    }

    fun selectGenre(genre: Genre?) {
        if (_selectedGenre.value?.id == genre?.id) return
        _selectedGenre.value = genre
        _movies.value = emptyList()
        currentPage = 1
    }

    fun discoverMovies(
        apiKey: String,
        minYear: String,
        maxYear: String,
        minRating: Float,
        maxRating: Float
    ) {
        if (isFetching) return

        viewModelScope.launch {
            isFetching = true
            _isLoading.value = true
            try {
                val genreId = _selectedGenre.value?.id?.toString()
                val response = repository.discoverMovies(
                    apiKey = apiKey,
                    page = currentPage,
                    withGenres = genreId,
                    minYear = minYear,
                    maxYear = maxYear,
                    minRating = minRating,
                    maxRating = maxRating
                )
                _movies.value += response.results
                currentPage++
            } catch (e: Exception) {
                _error.value = "Failed to fetch movies: ${e.message}"
            } finally {
                _isLoading.value = false
                isFetching = false
            }
        }
    }

    fun searchMovies(apiKey: String, query: String) {
        if (isFetching) return

        viewModelScope.launch {
            isFetching = true
            _isLoading.value = true
            try {
                val response = repository.searchMovies(apiKey, currentPage, query)
                _movies.value += response.results
                currentPage++
            } catch (e: Exception) {
                _error.value = "Failed to fetch movies: ${e.message}"
            } finally {
                _isLoading.value = false
                isFetching = false
            }
        }
    }

    fun fetchMovieDetails(apiKey: String, movieId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _movieDetails.value = repository.getMovieDetails(apiKey, movieId)
                isFavorite(movieId)
            } catch (e: Exception) {
                _error.value = "Failed to fetch movie details: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}