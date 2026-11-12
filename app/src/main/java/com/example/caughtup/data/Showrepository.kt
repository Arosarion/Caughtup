package com.example.caughtup.data

import com.example.caughtup.BuildConfig
import com.example.caughtup.ui.components.CastMember
import com.example.caughtup.ui.components.EpisodeDetail
import com.example.caughtup.ui.components.EpisodeRow
import com.example.caughtup.ui.components.ShowDetail
import java.time.LocalDate
import java.time.YearMonth
import com.example.caughtup.ui.components.ReleaseEntry
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.DiscoverItem


object ShowRepository {

    private val episodeKeyRegex = Regex("""^(\d+)-S(\d+)E(\d+)$""")

    fun parseEpisodeRouteKey(key: String): Triple<Int, Int, Int>? {
        val match = episodeKeyRegex.find(key) ?: return null
        val (tvId, season, episode) = match.destructured
        return Triple(tvId.toInt(), season.toInt(), episode.toInt())
    }

    suspend fun fetchShowDetail(tvId: Int, seasonNumber: Int = 1): ShowDetail {
        val apiKey = BuildConfig.TMDB_API_KEY
        val tv = TmdbClient.api.getTvDetails(tvId, apiKey)
        val season = TmdbClient.api.getTvSeason(tvId, seasonNumber, apiKey)

        return ShowDetail(
            title = tv.name,
            rating = tv.vote_average,
            seasonCount = tv.number_of_seasons,
            episodeCount = tv.number_of_episodes,
            network = tv.networks.firstOrNull()?.name ?: "",
            genres = tv.genres.map { it.name },
            currentSeasonLabel = "Season $seasonNumber",
            synopsis = tv.overview,
            episodes = season.episodes.map { episodeDto ->
                EpisodeRow(
                    routeKey = "$tvId-S${seasonNumber}E${episodeDto.episode_number}",
                    episodeNumber = episodeDto.episode_number,
                    episodeTitle = episodeDto.name,
                    airDate = episodeDto.air_date ?: "",
                    rating = episodeDto.vote_average,
                    thumbnailUrl = TmdbClient.imageUrl(episodeDto.still_path)
                )
            },
            heroUrl = TmdbClient.imageUrl(tv.backdrop_path)
        )
    }

    suspend fun fetchEpisodeDetail(tvId: Int, seasonNumber: Int, episodeNumber: Int): EpisodeDetail {
        val apiKey = BuildConfig.TMDB_API_KEY
        val tv = TmdbClient.api.getTvDetails(tvId, apiKey)
        val season = TmdbClient.api.getTvSeason(tvId, seasonNumber, apiKey)
        val episode = season.episodes.firstOrNull { it.episode_number == episodeNumber }
            ?: error("Episode S${seasonNumber}E$episodeNumber not found for tv id $tvId")
        val credits = TmdbClient.api.getEpisodeCredits(tvId, seasonNumber, episodeNumber, apiKey)

        return EpisodeDetail(
            routeKey = "$tvId-S${seasonNumber}E$episodeNumber",
            showTitle = tv.name,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            episodeTitle = episode.name,
            runtimeMinutes = episode.runtime ?: 0,
            airDate = episode.air_date ?: "",
            synopsis = episode.overview,
            stillUrl = TmdbClient.imageUrl(episode.still_path),
            cast = credits.cast.take(10).map { castDto ->
                CastMember(
                    name = castDto.name,
                    photoUrl = TmdbClient.imageUrl(castDto.profile_path)
                )
            }
        )
    }

    suspend fun fetchShowPosterUrl(tvId: Int): String? {
        val apiKey = BuildConfig.TMDB_API_KEY
        val tv = TmdbClient.api.getTvDetails(tvId, apiKey)
        return TmdbClient.imageUrl(tv.poster_path)
    }


    suspend fun fetchEpisodeStillUrl(tvId: Int, seasonNumber: Int, episodeNumber: Int): String? {
        val apiKey = BuildConfig.TMDB_API_KEY
        val season = TmdbClient.api.getTvSeason(tvId, seasonNumber, apiKey)
        val episode = season.episodes.firstOrNull { it.episode_number == episodeNumber } ?: return null
        return TmdbClient.imageUrl(episode.still_path)
    }

    suspend fun fetchShowPremieresForMonth(month: YearMonth): List<ReleaseEntry> {
        val apiKey = BuildConfig.TMDB_API_KEY
        val response = TmdbClient.api.discoverTv(
            apiKey = apiKey,
            from = month.atDay(1).toString(),
            to = month.atEndOfMonth().toString()
        )
        return response.results.mapNotNull { dto ->
            val date = dto.first_air_date
                ?.takeIf { it.isNotBlank() }
                ?.let { LocalDate.parse(it) }
                ?: return@mapNotNull null
            ReleaseEntry(
                type = MediaType.SHOW,
                title = dto.name,
                releaseDate = date,
                posterURL = TmdbClient.imageUrl(dto.poster_path),
                showID = dto.id,
                badgeText = "Streaming"
            )
        }
    }

    private fun TmdbTvSummaryDto.toDiscoverItem() = DiscoverItem(
        title = name,
        year = first_air_date?.take(4) ?: "",
        posterUrl = TmdbClient.imageUrl(poster_path),
        tmdbId = id,
        type = MediaType.SHOW
    )

    suspend fun fetchNewShows(): List<DiscoverItem> {
        val today = LocalDate.now()
        return TmdbClient.api.discoverTv(
            apiKey = BuildConfig.TMDB_API_KEY,
            from = today.minusDays(60).toString(),
            to = today.toString()
        ).results.take(20).map { it.toDiscoverItem() }
    }

    suspend fun fetchPopularShows(): List<DiscoverItem> =
        TmdbClient.api.getPopularTv(BuildConfig.TMDB_API_KEY).results.take(20).map { it.toDiscoverItem() }

    suspend fun fetchTrendingShows(): List<DiscoverItem> =
        TmdbClient.api.getTrendingTv(BuildConfig.TMDB_API_KEY).results.take(20).map { it.toDiscoverItem() }

    suspend fun fetchAnticipatedShows(): List<DiscoverItem> {
        val today = LocalDate.now()
        return TmdbClient.api.discoverTv(
            apiKey = BuildConfig.TMDB_API_KEY,
            from = today.toString(),
            to = today.plusYears(1).toString()
        ).results.take(20).map { it.toDiscoverItem() }
    }
}
 
