package com.tarun.eventfinder.data.repository


import android.util.Log
import com.tarun.eventfinder.data.api.RetrofitInstance
import com.tarun.eventfinder.data.model.SearchResponse
import com.tarun.eventfinder.data.model.AutoCompleteResponse

class SearchRepository {

    suspend fun searchEvents(
        keyword: String,
        radius: String,
        latlong: String
    ): SearchResponse {
        val response = RetrofitInstance.api.searchEvents(
            keyword = keyword,
            radius = radius,
            latlong = latlong
        )
        return response
    }

    suspend fun getAutoComplete(keyword: String): AutoCompleteResponse {
        return RetrofitInstance.api.getAutoComplete(keyword)
    }
}
