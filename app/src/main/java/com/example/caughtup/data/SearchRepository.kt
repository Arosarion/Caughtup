package com.example.caughtup.data

import com.example.caughtup.BuildConfig
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object SearchRepository {

    // TMDB genre IDs. Movies and TV use different lists, so each gets its own map.
    private val movieGenreIds = mapOf(
        "Action" to 28, "Adventure" to 12, "Animation" to 16, "Comedy" to 35,
        "Crime" to 80, "Documentary" to 99, "Drama" to 18, "Family" to 10751,
        "Fantasy" to 14, "Horror" to 27, "Mystery" to 9648, "Romance" to 10749,
        "Sci-fi" to 878, "Thriller" to 53
    )

    // Horror, Romance and Thriller don't exist as TV genres in TMDB.
    private val tvGenreIds = mapOf(
        "Action" to 10759, "Adventure" to 10759, "Animation" to 16, "Comedy" to 35,
        "Crime" to 80, "Documentary" to 99, "Drama" to 18, "Family" to 10751,
        "Fantasy" to 10765, "Mystery" to 9648, "Sci-fi" to 10765
    )

    private fun prettyDate(raw: String?): String =
        try {
            LocalDate.parse(raw).format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))
        } catch (e: Exception) {
            ""
        }

    suspend fun searchTitles(query: String): List<DiscoverItem> =
        TmdbClient.api.searchMulti(BuildConfig.TMDB_API_KEY, query).results
            // Drop people for now; they'll come from your own backend later.
            .filter { it.media_type == "movie" || it.media_type == "tv" }
            .map { dto ->
                val isMovie = dto.media_type == "movie"
                val rawDate = if (isMovie) dto.release_date else dto.first_air_date
                DiscoverItem(
                    title = (if (isMovie) dto.title else dto.name) ?: "",
                    year = rawDate?.take(4) ?: "",
                    posterUrl = TmdbClient.imageUrl(dto.poster_path),
                    tmdbId = dto.id,
                    type = if (isMovie) MediaType.MOVIE else MediaType.SHOW,
                    date = prettyDate(rawDate)
                )
            }

    suspend fun browseByFilters(filters: Set<String>): List<DiscoverItem> = coroutineScope {
        val genres = filters - setOf("Movies", "Shows")
        val wantMovies = "Shows" !in filters
        val wantShows = "Movies" !in filters
        val apiKey = BuildConfig.TMDB_API_KEY

        val movies = async {
            if (!wantMovies) return@async emptyList<DiscoverItem>()
            val ids = genres.mapNotNull { movieGenreIds[it] }.distinct().joinToString(",")
            TmdbClient.api.discoverMoviesByGenre(apiKey, ids.ifEmpty { null }).results.map {
                DiscoverItem(
                    title = it.title,
                    year = it.release_date?.take(4) ?: "",
                    posterUrl = TmdbClient.imageUrl(it.poster_path),
                    tmdbId = it.id,
                    type = MediaType.MOVIE,
                    date = prettyDate(it.release_date)
                )
            }
        }

        val shows = async {
            if (!wantShows) return@async emptyList<DiscoverItem>()
            val ids = genres.map { tvGenreIds[it] }
            // AND logic: if a selected genre doesn't exist for TV, no show can match.
            if (ids.any { it == null }) return@async emptyList<DiscoverItem>()
            val joined = ids.filterNotNull().distinct().joinToString(",")
            TmdbClient.api.discoverTvByGenre(apiKey, joined.ifEmpty { null }).results.map {
                DiscoverItem(
                    title = it.name,
                    year = it.first_air_date?.take(4) ?: "",
                    posterUrl = TmdbClient.imageUrl(it.poster_path),
                    tmdbId = it.id,
                    type = MediaType.SHOW,
                    date = prettyDate(it.first_air_date)
                )
            }
        }

        movies.await() + shows.await()
    }
}