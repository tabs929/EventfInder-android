package com.tarun.eventfinder.data.model

import com.google.gson.annotations.SerializedName

data class SpotifySearchResponse(
    @SerializedName("artists") val artists: SpotifyArtistsContainer?
)

data class SpotifyArtistsContainer(
    @SerializedName("items") val items: List<SpotifyArtistItem>?
)

data class SpotifyArtistItem(
    @SerializedName("id") val id: String?,
    @SerializedName("name") val name: String?,
    @SerializedName("popularity") val popularity: Int?,
    @SerializedName("followers") val followers: SpotifyFollowers?,
    @SerializedName("images") val images: List<SpotifyImage>?,
    @SerializedName("genres") val genres: List<String>?,
    @SerializedName("external_urls") val externalUrls: SpotifyExternalUrls?
)

data class SpotifyExternalUrls(
    @SerializedName("spotify") val spotify: String?
)

// --- App-facing flattened artist model used by UI ---
data class SpotifyArtistResponse(
    @SerializedName("name")
    val name: String?,
    @SerializedName("followers")
    val followers: SpotifyFollowers?,
    @SerializedName("popularity")
    val popularity: Int?,
    @SerializedName("spotify")
    val spotifyUrl: String?,
    @SerializedName("images")
    val images: List<SpotifyImage>?,
    @SerializedName("id")
    val id: String?,
    @SerializedName("genres")
    val genres: List<String>? = null
) {
    // Helper to get follower count
    val followerCount: Int?
        get() = followers?.total
    
    // Helper to get first image URL
    val imageUrl: String?
        get() = images?.firstOrNull()?.url
}

data class SpotifyFollowers(
    @SerializedName("total")
    val total: Int?
)

data class SpotifyImage(
    @SerializedName("url")
    val url: String?,
    @SerializedName("height")
    val height: Int?,
    @SerializedName("width")
    val width: Int?
)

data class SpotifyAlbumResponse(
    @SerializedName(value = "albums", alternate = ["items"]) val albums: List<SpotifyAlbum>?
)

data class SpotifyAlbum(
    @SerializedName("name") val name: String,
    @SerializedName("images") val images: List<SpotifyImage>?,
    @SerializedName("external_urls") val externalUrls: SpotifyExternalUrls?,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("total_tracks") val totalTracks: Int? = null
) {
    val imageUrl: String?
        get() = images?.firstOrNull()?.url

    val spotifyUrl: String?
        get() = externalUrls?.spotify
}
