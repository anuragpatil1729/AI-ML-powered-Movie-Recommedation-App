package com.example.movieapp.data

import android.content.Context
import java.io.File

class FavoritesManager(context: Context) {
    private val favoritesFile = File(context.filesDir, "favorites.txt")

    fun getFavoriteMovies(): Set<Int> {
        if (!favoritesFile.exists()) {
            return emptySet()
        }
        return favoritesFile.readLines().mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun addFavorite(movieId: Int) {
        favoritesFile.appendText("$movieId\n")
    }

    fun removeFavorite(movieId: Int) {
        val favorites = getFavoriteMovies().toMutableSet()
        if (favorites.remove(movieId)) {
            favoritesFile.writeText(favorites.joinToString("\n"))
        }
    }
}