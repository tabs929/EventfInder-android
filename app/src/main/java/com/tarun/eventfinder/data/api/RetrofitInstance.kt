package com.tarun.eventfinder.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val BASE_URL = "https://events-app-rjislh7vga-wl.a.run.app/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val ticketmasterApi: TicketmasterApi by lazy {
        retrofit.create(TicketmasterApi::class.java)
    }

    val api: TicketmasterApi by lazy { ticketmasterApi }

    val favoritesApi: FavoritesApi by lazy {
        retrofit.create(FavoritesApi::class.java)
    }

    val spotifyApi: SpotifyApi by lazy {
        retrofit.create(SpotifyApi::class.java)
    }

    private const val PLACES_BASE_URL = "https://maps.googleapis.com/"

    private val placesRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(PLACES_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val placesApi: PlacesApiService by lazy {
        placesRetrofit.create(PlacesApiService::class.java)
    }
}
