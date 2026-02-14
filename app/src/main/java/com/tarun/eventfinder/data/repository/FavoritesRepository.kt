package com.tarun.eventfinder.data.repository

import android.util.Log
import com.tarun.eventfinder.data.api.FavoritesApi
import com.tarun.eventfinder.data.api.RetrofitInstance
import com.tarun.eventfinder.data.model.FavoriteItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FavoritesRepository(
    private val api: FavoritesApi = RetrofitInstance.favoritesApi
) {
    private val _favorites = MutableStateFlow<List<FavoriteItem>>(emptyList())
    val favorites: StateFlow<List<FavoriteItem>> = _favorites.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun loadFavorites() {
        try {
            val response = api.getFavorites()
            response.forEachIndexed { index, item ->
                item.addedAt = try {
                    if (!item.addedAtString.isNullOrBlank()) {
                        java.time.Instant.parse(item.addedAtString).toEpochMilli()
                    } else {
                        System.currentTimeMillis() - (index * 1000)
                    }
                } catch (e: Exception) {
                    System.currentTimeMillis() - (index * 1000)
                }
            }
            _favorites.value = response
            _error.value = null
        } catch (e: Exception) {
            _favorites.value = emptyList()
            _error.value = e.message
        }
    }

    suspend fun addFavorite(item: FavoriteItem) {
        try {
            item.addedAt = System.currentTimeMillis()
            api.addFavorite(item)
            loadFavorites()
        } catch (e: Exception) {
        }
    }

    suspend fun removeFavorite(eventId: String) {
        try {
            api.removeFavorite(eventId)
            loadFavorites()
        } catch (e: Exception) {
        }
    }

    fun isFavorite(eventId: String): Boolean {
        return _favorites.value.any { it.eventId == eventId }
    }

    companion object {
        @Volatile
        private var INSTANCE: FavoritesRepository? = null

        fun getInstance(): FavoritesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FavoritesRepository().also { INSTANCE = it }
            }
        }
    }
}
