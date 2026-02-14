package com.tarun.eventfinder.ui.details


import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.eventfinder.data.model.EventDetailsResponse
import com.tarun.eventfinder.data.repository.EventDetailsRepository
import kotlinx.coroutines.launch
import com.tarun.eventfinder.data.repository.SpotifyRepository
import com.tarun.eventfinder.data.model.SpotifyArtistResponse
import com.tarun.eventfinder.data.model.SpotifyAlbum

sealed class EventDetailsUiState {
    object Loading : EventDetailsUiState()
    data class Success(val data: EventDetailsResponse) : EventDetailsUiState()
    data class Error(val message: String) : EventDetailsUiState()
}

class EventDetailsViewModel(
    private val repository: EventDetailsRepository = EventDetailsRepository()
) : ViewModel() {

    var artistInfo by mutableStateOf<SpotifyArtistResponse?>(null)
        private set

    var albums by mutableStateOf<List<SpotifyAlbum>>(emptyList())
        private set

    private val spotifyRepo = SpotifyRepository()

    fun loadSpotifyData(artistName: String) {
        viewModelScope.launch {
            try {
                val artist = spotifyRepo.getArtist(artistName)
                
                if (artist.id.isNullOrEmpty()) {
                    artistInfo = artist
                    return@launch
                }
                
                artistInfo = artist

                val albumResponse = spotifyRepo.getAlbums(artist.id)
                albums = albumResponse.albums ?: emptyList()
            } catch (e: Exception) {
            }
        }
    }
    var uiState: EventDetailsUiState by mutableStateOf(EventDetailsUiState.Loading)
        private set

    fun loadEventDetails(eventId: String) {
        uiState = EventDetailsUiState.Loading

        viewModelScope.launch {
            try {
                val response = repository.getEventDetails(eventId)
                uiState = EventDetailsUiState.Success(response)
            } catch (e: Exception) {
                uiState = EventDetailsUiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}
