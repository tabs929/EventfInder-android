package com.tarun.eventfinder.data.api

import com.tarun.eventfinder.data.model.FavoriteItem
import com.tarun.eventfinder.data.model.FavoritesListResponse
import retrofit2.http.*

interface FavoritesApi {

    @GET("api/favorites")
    suspend fun getFavorites(): List<FavoriteItem>

    @POST("api/favorites")
    suspend fun addFavorite(
        @Body favorite: FavoriteItem
    )

    @DELETE("api/favorites/{eventId}")
    suspend fun removeFavorite(
        @Path("eventId") eventId: String
    )
}
