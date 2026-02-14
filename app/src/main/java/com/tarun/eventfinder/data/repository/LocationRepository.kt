package com.tarun.eventfinder.data.repository

import com.tarun.eventfinder.data.api.RetrofitInstance
import com.tarun.eventfinder.data.model.PlacePrediction
import kotlinx.coroutines.delay

class LocationRepository {

    private val placesApi = RetrofitInstance.placesApi
    private val GOOGLE_MAPS_API_KEY = ""

    suspend fun getLocationSuggestions(query: String): Result<List<String>> {
        return try {
            if (query.trim().length < 2) {
                return Result.success(emptyList())
            }

            // Add small delay to debounce rapid typing
            delay(300)

            val response = placesApi.getPlaceSuggestions(
                input = query,
                types = "(cities)",  // Focus on cities for event searches
                apiKey = GOOGLE_MAPS_API_KEY
            )

            if (response.isSuccessful && response.body() != null) {
                val predictions = response.body()!!.predictions?.map {
                    it.description ?: ""
                } ?: emptyList()

                Result.success(predictions)
            } else {
                // Fallback to simple suggestions if API fails
                Result.success(getSimpleFallbackSuggestions(query))
            }
        } catch (e: Exception) {
            // If Google API fails, use simple fallback
            Result.success(getSimpleFallbackSuggestions(query))
        }
    }

    /**
     * Fallback suggestions when Google Places API is unavailable
     * This is what you're currently using in SearchScreen
     */
    private fun getSimpleFallbackSuggestions(query: String): List<String> {
        val trimmed = query.trim()
        return if (trimmed.length >= 2) {
            listOf(
                "$trimmed, USA",
                "$trimmed, CA",
                "$trimmed, United Kingdom"
            )
        } else {
            emptyList()
        }
    }

    companion object {
        @Volatile
        private var instance: LocationRepository? = null

        fun getInstance(): LocationRepository {
            return instance ?: synchronized(this) {
                instance ?: LocationRepository().also { instance = it }
            }
        }
    }
}

