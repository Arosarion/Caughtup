package com.example.caughtup.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.caughtup.data.ShowRepository
import com.example.caughtup.data.local.AppDatabase
import com.example.caughtup.data.local.entity.EpisodeProgress
import com.example.caughtup.data.local.entity.TitleStatus
import com.example.caughtup.data.local.entity.TrackedTitle
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.MovieDetail
import com.example.caughtup.ui.components.ShowDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import android.content.Context
import kotlinx.coroutines.flow.first

private const val USER = 1   // the single local user

/*
 * A show has exactly ONE status in tracked_titles: WATCHLIST, WATCHING or COMPLETED.
 * Changing the status moves it between lists, so it can never be in two at once.
 *
 *   bookmark (not in watchlist)  -> WATCHLIST (old watched episodes cleared)
 *   bookmark (in watchlist)      -> removed completely
 *   check ANY episode            -> WATCHING   (tracked automatically if it wasn't)
 *   check the LAST episode       -> COMPLETED
 *   un-check every episode       -> WATCHLIST
 *   "Mark Watched"               -> every episode watched + COMPLETED
 *   "Mark Watched" again         -> all episodes cleared + WATCHLIST
 */
class TrackViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val dao = db.trackedTitleDao()
    private val progressDao = db.episodeProgressDao()
    private val prefs = app.getSharedPreferences("caughtup_prefs", Context.MODE_PRIVATE)

    // ---------- SHOWS ----------

    fun observeShow(tvId: Int) = dao.observeOne(tvId, MediaType.SHOW)

    fun observeWatched(tvId: Int) = progressDao.observeForShow(USER, tvId)

    // true/false for ONE episode, given its route key ("95350-S1E4"). Used by the episode screen.
    fun observeEpisodeWatched(routeKey: String): Flow<Boolean> {
        val parsed = ShowRepository.parseEpisodeRouteKey(routeKey) ?: return flowOf(false)
        val (tvId, season, episode) = parsed
        return progressDao.observeForShow(USER, tvId).map { rows ->
            rows.any { it.season == season && it.episode == episode }
        }
    }


    // Creates the row if the show isn't tracked yet, otherwise only changes its status.
    private suspend fun ensureTracked(show: ShowDetail, tvId: Int, status: TitleStatus) {
        val existing = dao.get(USER, tvId, MediaType.SHOW)
        if (existing == null) {
            dao.upsert(
                TrackedTitle(
                    userId = USER,
                    tmdbId = tvId,
                    type = MediaType.SHOW,
                    title = show.title,
                    year = "",
                    posterUrl = show.heroUrl,
                    status = status
                )
            )
        } else {
            dao.setStatus(USER, tvId, MediaType.SHOW, status)
        }
    }

    // inWatchlist = the show is currently WATCHLIST or WATCHING (NOT completed).
    fun toggleWatchlist(show: ShowDetail, tvId: Int, inWatchlist: Boolean) {
        viewModelScope.launch {
            db.withTransaction {
                if (inWatchlist) {
                    progressDao.clearShow(USER, tvId)
                    dao.remove(USER, tvId, MediaType.SHOW)
                } else {
                    // Not tracked, or COMPLETED: start fresh on the watchlist.
                    progressDao.clearShow(USER, tvId)
                    ensureTracked(show, tvId, TitleStatus.WATCHLIST)
                }
            }
        }
    }

    private suspend fun applyEpisodeChange(
        show: ShowDetail, tvId: Int, season: Int, episode: Int, nowWatched: Boolean
    ) {
        db.withTransaction {
            if (nowWatched) {
                progressDao.upsert(EpisodeProgress(USER, tvId, season, episode))
            } else {
                progressDao.remove(USER, tvId, season, episode)
            }
            val watchedCount = progressDao.countForShow(USER, tvId)
            val status = when {
                watchedCount == 0 -> TitleStatus.WATCHLIST
                show.episodeCount in 1..watchedCount -> TitleStatus.COMPLETED
                else -> TitleStatus.WATCHING
            }
            ensureTracked(show, tvId, status)
        }
    }

    // The check circle on an episode row of the SHOW screen (we already have the ShowDetail).
    fun toggleEpisode(show: ShowDetail, tvId: Int, season: Int, episode: Int, nowWatched: Boolean) {
        viewModelScope.launch { applyEpisodeChange(show, tvId, season, episode, nowWatched) }
    }

    // The Mark Watched button on the EPISODE screen (only has the route key, so it looks the show up).
    fun toggleEpisodeFromDetail(routeKey: String, nowWatched: Boolean) {
        viewModelScope.launch {
            val parsed = ShowRepository.parseEpisodeRouteKey(routeKey) ?: return@launch
            val (tvId, season, episode) = parsed
            try {
                val show = ShowRepository.fetchShowDetail(tvId, season)
                applyEpisodeChange(show, tvId, season, episode, nowWatched)
            } catch (e: Exception) {
                Log.e("CU_TOGGLE", "toggleEpisodeFromDetail failed", e)
            }
        }
    }

    // "Mark Watched": every episode of every season, then COMPLETED.
    fun markShowWatched(show: ShowDetail, tvId: Int) {
        viewModelScope.launch {
            try {
                val existing = progressDao.observeForShow(USER, tvId).first()
                    .associateBy { it.season to it.episode }
                val rows = mutableListOf<EpisodeProgress>()
                for (season in 1..show.seasonCount) {
                    val detail = ShowRepository.fetchShowDetail(tvId, season)
                    detail.episodes.forEach { ep ->
                        val parsed = ShowRepository.parseEpisodeRouteKey(ep.routeKey)
                        if (parsed != null) {
                            rows.add(
                                EpisodeProgress(
                                    USER, tvId, parsed.second, parsed.third,
                                    rating = existing[parsed.second to parsed.third]?.rating
                                )
                            )
                        }
                    }
                }
                db.withTransaction {
                    progressDao.upsertAll(rows)
                    ensureTracked(show, tvId, TitleStatus.COMPLETED)
                }
            } catch (e: Exception) {
                Log.e("CU_TOGGLE", "markShowWatched failed", e)
            }
        }
    }

    // Tapping "Mark Watched" a second time: start over, back on the watchlist.
    fun unmarkShowWatched(show: ShowDetail, tvId: Int) {
        viewModelScope.launch {
            db.withTransaction {
                progressDao.clearShow(USER, tvId)
                ensureTracked(show, tvId, TitleStatus.WATCHLIST)
            }
        }
    }

    fun observeEpisodeRating(routeKey: String): Flow<Int?> {
        val parsed = ShowRepository.parseEpisodeRouteKey(routeKey) ?: return flowOf(null)
        val (tvId, season, episode) = parsed
        return progressDao.observeForShow(USER, tvId).map { rows ->
            rows.firstOrNull { it.season == season && it.episode == episode }?.rating
        }
    }

    // rating = null clears the rating (the episode stays watched). Rating also marks it watched.
    fun rateEpisodeFromDetail(routeKey: String, rating: Int?) {
        viewModelScope.launch {
            val parsed = ShowRepository.parseEpisodeRouteKey(routeKey) ?: return@launch
            val (tvId, season, episode) = parsed
            try {
                val show = ShowRepository.fetchShowDetail(tvId, season)
                db.withTransaction {
                    progressDao.upsert(EpisodeProgress(USER, tvId, season, episode, rating = rating))
                    val watchedCount = progressDao.countForShow(USER, tvId)
                    val status = when {
                        show.episodeCount in 1..watchedCount -> TitleStatus.COMPLETED
                        else -> TitleStatus.WATCHING
                    }
                    ensureTracked(show, tvId, status)
                }
            } catch (e: Exception) {
                Log.e("CU_TOGGLE", "rateEpisodeFromDetail failed", e)
            }
        }
    }

    // "Don't ask again for this show" is remembered on the device.
    fun askAboutSkippedEpisodes(tvId: Int): Boolean =
        !prefs.getBoolean("no_backfill_prompt_$tvId", false)

    fun stopAskingAboutSkipped(tvId: Int) {
        prefs.edit().putBoolean("no_backfill_prompt_$tvId", true).apply()
    }

    // Marks a set of episodes of one season as watched (existing ones and their ratings are left alone).
    fun markEpisodesWatched(show: ShowDetail, tvId: Int, season: Int, episodes: List<Int>) {
        viewModelScope.launch {
            db.withTransaction {
                val existing = progressDao.observeForShow(USER, tvId).first()
                    .map { it.season to it.episode }.toSet()
                val rows = episodes
                    .filter { (season to it) !in existing }
                    .map { EpisodeProgress(USER, tvId, season, it) }
                progressDao.upsertAll(rows)
                val watchedCount = progressDao.countForShow(USER, tvId)
                val status = when {
                    watchedCount == 0 -> TitleStatus.WATCHLIST
                    show.episodeCount in 1..watchedCount -> TitleStatus.COMPLETED
                    else -> TitleStatus.WATCHING
                }
                ensureTracked(show, tvId, status)
            }
        }
    }

    // ---------- MOVIES ----------

    fun observeMovie(movieId: Int) = dao.observeOne(movieId, MediaType.MOVIE)

    fun saveMovie(movie: MovieDetail, movieId: Int, status: TitleStatus) {
        viewModelScope.launch {
            val existing = dao.get(USER, movieId, MediaType.MOVIE)
            dao.upsert(
                TrackedTitle(
                    userId = USER,
                    tmdbId = movieId,
                    type = MediaType.MOVIE,
                    title = movie.title,
                    year = movie.year.toString(),
                    posterUrl = movie.heroUrl,
                    status = status,
                    rating = existing?.rating,
                    addedAt = existing?.addedAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    // Rating a movie marks it COMPLETED. rating = null clears the rating only.
    fun rateMovie(movie: MovieDetail, movieId: Int, rating: Int?) {
        viewModelScope.launch {
            val existing = dao.get(USER, movieId, MediaType.MOVIE)
            dao.upsert(
                TrackedTitle(
                    userId = USER,
                    tmdbId = movieId,
                    type = MediaType.MOVIE,
                    title = movie.title,
                    year = movie.year.toString(),
                    posterUrl = movie.heroUrl,
                    status = if (rating != null) TitleStatus.COMPLETED
                    else existing?.status ?: TitleStatus.WATCHLIST,
                    rating = rating?.toDouble(),
                    addedAt = existing?.addedAt ?: System.currentTimeMillis()
                )
            )
        }
    }

    fun removeMovie(movieId: Int) {
        viewModelScope.launch { dao.remove(USER, movieId, MediaType.MOVIE) }
    }
}
