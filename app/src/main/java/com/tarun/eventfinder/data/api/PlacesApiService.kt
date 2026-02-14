package com.tarun.eventfinder.data.api

import com.tarun.eventfinder.data.model.PlacesAutocompleteResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {

    @GET("maps/api/place/autocomplete/json")
    suspend fun getPlaceSuggestions(
        @Query("input") input: String,
        @Query("types") types: String = "(cities)",  // Focus on cities
        @Query("key") apiKey: String
    ): Response<PlacesAutocompleteResponse>
}

