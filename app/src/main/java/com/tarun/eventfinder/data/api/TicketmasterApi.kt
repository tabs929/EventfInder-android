package com.tarun.eventfinder.data.api

import com.tarun.eventfinder.data.model.AutoCompleteResponse
import com.tarun.eventfinder.data.model.SearchResponse
import com.tarun.eventfinder.data.model.EventDetailsResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TicketmasterApi {

    @GET("/api/suggest")
    suspend fun getAutoComplete(
        @Query("keyword") keyword: String
    ): AutoCompleteResponse

    @GET("/api/events")
    suspend fun searchEvents(
        @Query("keyword") keyword: String,
        @Query("radius") radius: String,
        @Query("unit") unit: String = "miles",
        @Query("latlong") latlong: String
    ): SearchResponse

    @GET("/api/event/{id}")
    suspend fun getEventDetails(
        @Path("id") id: String
    ): EventDetailsResponse
}
