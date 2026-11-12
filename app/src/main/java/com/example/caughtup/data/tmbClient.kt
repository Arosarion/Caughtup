package com.example.caughtup.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// One shared Retrofit instance for the whole app, built lazily the first time it's
// actually used. IMAGE_BASE_URL is separate from the API base URL — TMDB serves
// images from a different host, and poster_path/backdrop_path/profile_path values
// from the API are only a partial path (e.g. "/abc123.jpg") that need this prefix
// to become a real loadable URL.
object TmdbClient {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500"

    val api: TmdbApiService by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }

    // Turns a partial TMDB image path (e.g. "/abc123.jpg") into a full loadable URL.
    // Returns null if the path itself is null, so it's safe to feed straight into
    // posterUrl/heroUrl/photoUrl fields that already expect a nullable String.
    fun imageUrl(path: String?): String? {
        if (path == null) return null
        return "$IMAGE_BASE_URL$path"
    }
}