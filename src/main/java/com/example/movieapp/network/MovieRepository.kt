package com.example.movieapp.network

class MovieRepository {

    suspend fun discoverMovies(
        apiKey: String, 
        page: Int, 
        withGenres: String?,
        minYear: String,
        maxYear: String,
        minRating: Float,
        maxRating: Float
    ): MovieListResponse {
        return RetrofitInstance.api.discoverMovies(
            apiKey = apiKey, 
            page = page, 
            withGenres = withGenres,
            minYear = minYear,
            maxYear = maxYear,
            minRating = minRating,
            maxRating = maxRating
        )
    }

    suspend fun searchMovies(apiKey: String, page: Int, query: String): MovieListResponse {
        return RetrofitInstance.api.searchMovies(apiKey, page, query)
    }

    suspend fun getGenres(apiKey: String): GenreListResponse {
        return RetrofitInstance.api.getGenres(apiKey)
    }

    suspend fun getTopRatedMovies(apiKey: String, page: Int): MovieListResponse {
        return RetrofitInstance.api.getTopRatedMovies(apiKey, page)
    }

    suspend fun getUpcomingMovies(apiKey: String, page: Int): MovieListResponse {
        return RetrofitInstance.api.getUpcomingMovies(apiKey, page)
    }

    suspend fun getMovieDetails(apiKey: String, movieId: Int): MovieDetails {
        return RetrofitInstance.api.getMovieDetails(movieId, apiKey)
    }
}