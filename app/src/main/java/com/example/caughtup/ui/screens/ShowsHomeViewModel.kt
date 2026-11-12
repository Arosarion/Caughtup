package com.example.caughtup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.caughtup.data.ShowRepository
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.EpisodeProgress
import com.example.caughtup.data.local.entity.TitleStatus
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.ui.components.EpisodeRow
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.ShowDetail
import com.example.caughtup.ui.components.ShowPreview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

private const val USER = 1

// What the Shows tab displays. Every card is ONE EPISODE of a tracked show.
data class ShowsHomeState(
    val nextUp: List<ShowPreview> = emptyList(),     // WATCHING  -> next unwatched episode
    val watchNext: List<ShowPreview> = emptyList(),  // WATCHLIST -> first unwatched episode
    val lastSeen: List<ShowPreview> = emptyList()    // COMPLETED -> last episode watched
)

private class HomeInputs(
    val watchlist: List<TrackedTitle>,
    val watching: List<TrackedTitle>,
    val completed: List<TrackedTitle>,
    val progress: List<EpisodeProgress>
)

class ShowsHomeViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val dao = db.trackedTitleDao()
    private val progressDao = db.episodeProgressDao()

    // (tvId, season) -> that season's episode list, so we don't re-download it every time.
    private val seasonCache = mutableMapOf<Pair<Int, Int>, ShowDetail>()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<ShowsHomeState> =
        combine(
            dao.observe(USER, MediaType.SHOW, TitleStatus.WATCHLIST),
            dao.observe(USER, MediaType.SHOW, TitleStatus.WATCHING),
            dao.observe(USER, MediaType.SHOW, TitleStatus.COMPLETED),
            progressDao.observeAll(USER)
        ) { w, g, c, p -> HomeInputs(w, g, c, p) }
            .mapLatest { buildState(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShowsHomeState())

    private suspend fun buildState(input: HomeInputs): ShowsHomeState {
        val byShow = input.progress.groupBy { it.showId }

        fun watchedOf(show: TrackedTitle): Set<Pair<Int, Int>> =
            byShow[show.tmdbId].orEmpty().map { it.season to it.episode }.toSet()

        return ShowsHomeState(
            nextUp = input.watching.map { nextEpisodeCard(it, watchedOf(it)) },
            watchNext = input.watchlist.map { nextEpisodeCard(it, watchedOf(it)) },
            lastSeen = input.completed.map { lastEpisodeCard(it, byShow[it.tmdbId].orEmpty()) }
        )
    }

    // One season's episode list from TMDB (cached). null if the network call fails.
    private suspend fun loadSeason(tvId: Int, season: Int): ShowDetail? {
        seasonCache[tvId to season]?.let { return it }
        return try {
            ShowRepository.fetchShowDetail(tvId, season).also { seasonCache[tvId to season] = it }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    // The first episode (starting at the latest season you've touched) that isn't watched yet.
    private suspend fun nextEpisodeCard(show: TrackedTitle, watched: Set<Pair<Int, Int>>): ShowPreview {
        var seasonNo = watched.maxOfOrNull { it.first } ?: 1
        var detail = loadSeason(show.tmdbId, seasonNo)
        while (true) {
            val d = detail ?: break
            val ep = d.episodes.firstOrNull { (seasonNo to it.episodeNumber) !in watched }
            if (ep != null) return episodeCard(show, seasonNo, ep, watched = false)
            seasonNo++
            if (seasonNo > d.seasonCount) break
            detail = loadSeason(show.tmdbId, seasonNo)
        }
        return fallbackCard(show, "${show.tmdbId}-S1E1", "Couldn't load the next episode")
    }

    // The most recent episode (highest season/episode) of a completed show.
    private suspend fun lastEpisodeCard(show: TrackedTitle, rows: List<EpisodeProgress>): ShowPreview {
        val last = rows.maxWithOrNull(compareBy<EpisodeProgress>({ it.season }, { it.episode }))
            ?: return fallbackCard(show, "${show.tmdbId}-S1E1", "Completed")
        val ep = loadSeason(show.tmdbId, last.season)
            ?.episodes?.firstOrNull { it.episodeNumber == last.episode }
        return if (ep != null) {
            episodeCard(show, last.season, ep, watched = true)
        } else {
            fallbackCard(show, "${show.tmdbId}-S${last.season}E${last.episode}", "Completed")
        }
    }

    private fun episodeCard(show: TrackedTitle, season: Int, ep: EpisodeRow, watched: Boolean) =
        ShowPreview(
            title = show.title,
            topTag = "S${season}E${ep.episodeNumber}",
            caption = if (ep.airDate.isNotBlank()) "${ep.episodeTitle} · ${ep.airDate}" else ep.episodeTitle,
            posterUrl = ep.thumbnailUrl ?: show.posterUrl,
            isWatched = watched,
            tmdbId = show.tmdbId,
            episodeRouteKey = ep.routeKey
        )

    private fun fallbackCard(show: TrackedTitle, routeKey: String, caption: String) =
        ShowPreview(
            title = show.title,
            topTag = "",
            caption = caption,
            posterUrl = show.posterUrl,
            tmdbId = show.tmdbId,
            episodeRouteKey = routeKey
        )
}