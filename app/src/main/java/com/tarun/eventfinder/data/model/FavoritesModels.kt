package com.tarun.eventfinder.data.model

import com.google.gson.annotations.SerializedName

data class FavoritesListResponse(
    val favorites: List<FavoriteItem>
)

data class FavoriteItem(
    val eventId: String,
    val name: String,
    val date: String?,
    val venue: String?,
    val image: String?,
    val segment: String?,
    @SerializedName("addedAt")
    val addedAtString: String? = null, // Backend sends ISO date string
    @Transient
    var addedAt: Long = 0L // Client-side timestamp, not serialized
)

data class FavoriteBody(
    val eventId: String,
    val name: String,
    val date: String?,
    val venue: String?,
    val image: String?,
    val segment: String?
)

data class BasicResponse(
    val message: String
)
