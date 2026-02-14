package com.tarun.eventfinder.data.api


import com.tarun.eventfinder.data.model.SpotifyAlbumResponse
import com.tarun.eventfinder.data.model.SpotifySearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpotifyApi {

    @GET("api/spotify/artist")
    suspend fun searchArtist(
        @Query("q") name: String
    ): SpotifySearchResponse

    @GET("api/spotify/albums/{artistId}")
    suspend fun getAlbums(
        @Path("artistId") artistId: String
    ): SpotifyAlbumResponse
}
