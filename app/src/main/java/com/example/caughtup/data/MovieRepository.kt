package com.example.caughtup.data

import com.example.caughtup.BuildConfig
import com.example.caughtup.ui.components.CastMember
import com.example.caughtup.ui.components.MovieDetail
import java.time.LocalDate
import com.example.caughtup.ui.components.ReleaseEntry
import com.example.caughtup.ui.components.MediaType
import java.time.YearMonth
import com.example.caughtup.ui.components.DiscoverItem

object MovieRepository {

    suspend fun fetchMovieDetail(movieId: Int): MovieDetail {
        val apiKey = BuildConfig.TMDB_API_KEY
        val movie = TmdbClient.api.getMovieDetails(movieId, apiKey)
        val credits = TmdbClient.api.getMovieCredits(movieId, apiKey)

        return MovieDetail(
            title = movie.title,
            rating = movie.vote_average,
            runtimeMinutes = movie.runtime ?: 0,
            // release_date comes back as "2024-02-27" — the year is just the first 4 chars.
            year = movie.release_date?.take(4)?.toIntOrNull() ?: 0,
            genres = movie.genres.map { it.name },
            synopsis = movie.overview,
            cast = credits.cast.take(10).map { castDto ->
                CastMember(
                    name = castDto.name,
                    photoUrl = TmdbClient.imageUrl(castDto.profile_path)
                )
            },
            heroUrl = TmdbClient.imageUrl(movie.backdrop_path)
        )
    }

    suspend fun fetchMoviePosterUrl(movieId: Int): String? {
        val apiKey = BuildConfig.TMDB_API_KEY
        val movie = TmdbClient.api.getMovieDetails(movieId, apiKey)
        return TmdbClient.imageUrl(movie.poster_path)
    }

    suspend fun searchMovies(query: String): List<TmdbMovieSummaryDto> {
        val apiKey = BuildConfig.TMDB_API_KEY
        return TmdbClient.api.searchMovies(apiKey, query).results
    }

    suspend fun fetchUpcomingReleases(): List<ReleaseEntry> {
        val apiKey = BuildConfig.TMDB_API_KEY
        return TmdbClient.api.getUpcomingMovies(apiKey).results
            .mapNotNull { dto ->
                val date = dto.release_date
                    ?.takeIf { it.isNotBlank() }
                    ?.let { LocalDate.parse(it) }          // "2026-10-23" is already the format LocalDate expects
                    ?: return@mapNotNull null              // skip movies with no date
                ReleaseEntry(
                    type = MediaType.MOVIE,
                    title = dto.title,
                    releaseDate = date,
                    posterURL = TmdbClient.imageUrl(dto.poster_path),
                    movieID = dto.id,
                    badgeText = "Movie"
                )
            }
            .sortedBy { it.releaseDate }
    }

    suspend fun fetchReleasesForMonth(month: YearMonth): List<ReleaseEntry> {
        val apiKey = BuildConfig.TMDB_API_KEY
        val response = TmdbClient.api.discoverMovies(
            apiKey = apiKey,
            from = month.atDay(1).toString(),        // "2026-11-01"
            to = month.atEndOfMonth().toString()     // "2026-11-30"
        )
        return response.results
            .mapNotNull { dto ->
                val date = dto.release_date
                    ?.takeIf { it.isNotBlank() }
                    ?.let { LocalDate.parse(it) }
                    ?: return@mapNotNull null
                ReleaseEntry(
                    type = MediaType.MOVIE,
                    title = dto.title,
                    releaseDate = date,
                    posterURL = TmdbClient.imageUrl(dto.poster_path),
                    movieID = dto.id,
                    badgeText = "Movie"
                )
            }
            .sortedBy { it.releaseDate }
    }

    private fun TmdbMovieSummaryDto.toDiscoverItem() = DiscoverItem(
        title = title,
        year = release_date?.take(4) ?: "",
        posterUrl = TmdbClient.imageUrl(poster_path),
        tmdbId = id,
        type = MediaType.MOVIE
    )

    suspend fun fetchNewMovies(): List<DiscoverItem> =
        TmdbClient.api.getNowPlayingMovies(BuildConfig.TMDB_API_KEY).results.take(20).map { it.toDiscoverItem() }

    suspend fun fetchPopularMovies(): List<DiscoverItem> =
        TmdbClient.api.getPopularMovies(BuildConfig.TMDB_API_KEY).results.take(20).map { it.toDiscoverItem() }

    suspend fun fetchTrendingMovies(): List<DiscoverItem> =
        TmdbClient.api.getTrendingMovies(BuildConfig.TMDB_API_KEY).results.take(20).map { it.toDiscoverItem() }

    suspend fun fetchAnticipatedMovies(): List<DiscoverItem> {
        val today = LocalDate.now()
        return TmdbClient.api.discoverMovies(
            apiKey = BuildConfig.TMDB_API_KEY,
            from = today.toString(),
            to = today.plusYears(1).toString()
        ).results.take(20).map { it.toDiscoverItem() }
    }
}