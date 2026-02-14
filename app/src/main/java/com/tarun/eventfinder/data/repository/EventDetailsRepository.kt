package com.tarun.eventfinder.data.repository

import com.tarun.eventfinder.data.api.RetrofitInstance
import com.tarun.eventfinder.data.model.EventDetailsResponse

class EventDetailsRepository {
    suspend fun getEventDetails(id: String): EventDetailsResponse {
        return RetrofitInstance.api.getEventDetails(id)
    }
}
