package com.example.caughtup.data

import android.graphics.Region
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Describes TMDB's endpoints to Retrofit. Retrofit generates the actual networking
// code for this interface at runtime — we never implement these functions ourselves.

// TODO Add api calls for trending, popular, most anticipated, new etc Shows and movies

interface TmdbApiService {

    // ---------- Movies ----------

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbMovieSearchResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): TmdbMovieDto

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): TmdbCreditsDto

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String,
        @Query("region") region: String = "US"
    ): TmdbMovieSearchResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("primary_release_date.gte") from: String,
        @Query("primary_release_date.lte") to: String,
        @Query("region") region: String = "US",
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbMovieSearchResponse

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("region") region: String = "US"
    ): TmdbMovieSearchResponse

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String,
        @Query("region") region: String = "US"
    ): TmdbMovieSearchResponse

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(@Query("api_key")
                                      apiKey: String): TmdbMovieSearchResponse


    // ---------- TV Shows ----------

    @GET("tv/{tv_id}")
    suspend fun getTvDetails(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String
    ): TmdbTvDto

    // One season at a time — TMDB nests episodes under their season, there's no
    // single call that returns "every episode of every season" at once.
    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getTvSeason(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String
    ): TmdbSeasonDto

    @GET("tv/{tv_id}/season/{season_number}/episode/{episode_number}/credits")
    suspend fun getEpisodeCredits(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Path("episode_number") episodeNumber: Int,
        @Query("api_key") apiKey: String
    ): TmdbCreditsDto

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("api_key") apiKey: String,
        @Query("first_air_date.gte") from: String,
        @Query("first_air_date.lte") to: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_original_language") language: String = "en"
    ): TmdbTvDiscoverResponse


    @GET("trending/tv/week")
    suspend fun getTrendingTv(@Query("api_key")
                                  apiKey: String): TmdbTvDiscoverResponse

    @GET("tv/popular")
    suspend fun getPopularTv(@Query("api_key")
                                 apiKey: String): TmdbTvDiscoverResponse



    // ---------- Search ----------
    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbMultiSearchResponse

    @GET("discover/movie")
    suspend fun discoverMoviesByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genres: String? = null,      // "18,878" = Drama AND Sci-fi; null = no filter
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_count.gte") minVotes: Int = 50         // hides obscure entries with almost no votes
    ): TmdbMovieSearchResponse

    @GET("discover/tv")
    suspend fun discoverTvByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genres: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("vote_count.gte") minVotes: Int = 50
    ): TmdbTvDiscoverResponse
}