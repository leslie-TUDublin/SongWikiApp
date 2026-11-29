package com.example.songwiki.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit interface defining the REST API endpoints for fetching song lyrics.
 */
interface LyricsApi {

    // Performs an asynchronous GET request to: https://api.lyrics.ovh/v1/{artist}/{title}
    // Path annotations dynamically inject the artist name and song title into the URL.
    @GET("v1/{artist}/{title}")
    suspend fun getLyrics(
        @Path("artist") artist: String,
        @Path("title") title: String
    ): LyricsResponse

    companion object {
        private const val BASE_URL = "https://api.lyrics.ovh/"

        // Factory method to create and configure the Retrofit service instance.
        fun create(): LyricsApi {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                // Adds Gson converter to parse JSON responses into Kotlin objects
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(LyricsApi::class.java)
        }
    }
}
