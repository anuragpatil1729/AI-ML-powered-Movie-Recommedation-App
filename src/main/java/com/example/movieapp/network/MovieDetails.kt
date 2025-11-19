package com.example.movieapp.network

import com.google.gson.annotations.SerializedName

data class MovieDetails(
    val id: Int,
    val title: String,
    val overview: String,
    @SerializedName("poster_path") val posterPath: String,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("vote_average") val voteAverage: Float,
    @SerializedName("watch/providers") val watchProviders: WatchProvidersResponse,
    val credits: Credits
)

data class WatchProvidersResponse(
    val results: Map<String, WatchProviderCountry>
)

data class WatchProviderCountry(
    val flatrate: List<WatchProvider>?
)

data class WatchProvider(
    @SerializedName("provider_name") val providerName: String,
    @SerializedName("logo_path") val logoPath: String
)

data class Credits(
    val cast: List<CastMember>
)

data class CastMember(
    val name: String,
    @SerializedName("profile_path") val profilePath: String?
)
