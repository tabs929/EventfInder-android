package com.tarun.eventfinder.data.repository


import android.util.Log
import com.tarun.eventfinder.data.api.RetrofitInstance
import com.tarun.eventfinder.data.model.SpotifyArtistResponse

class SpotifyRepository {

    suspend fun getArtist(name: String): SpotifyArtistResponse {
        val search = RetrofitInstance.spotifyApi.searchArtist(name)
        val item = search.artists?.items?.firstOrNull()
        return if (item == null) {
            SpotifyArtistResponse(
                name = name,
                followers = null,
                popularity = null,
                spotifyUrl = null,
                images = null,
                id = null,
                genres = emptyList()
            )
        } else {
            SpotifyArtistResponse(
                name = item.name,
                followers = item.followers,
                popularity = item.popularity,
                spotifyUrl = item.externalUrls?.spotify,
                images = item.images,
                id = item.id,
                genres = item.genres
            )
        }
    }

    suspend fun getAlbums(artistId: String) =
        RetrofitInstance.spotifyApi.getAlbums(artistId)
}
