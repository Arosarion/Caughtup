package com.example.caughtup.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.LocalMovies
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

// Single source of truth for every bottom-nav destination:
// route = used by NavHost for navigation, label/icon = used by BottomNavBar for display.
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Splash : Screen("splash", "Splash", Icons.Filled.Tv)
    // icon unused, never shown in nav bar
    object Shows : Screen("shows", "Shows", Icons.Filled.Tv)
    object Movies : Screen("movies", "Movies", Icons.Filled.LocalMovies)
    object Calendar : Screen("calendar", "Calendar", Icons.Filled.DateRange)
    object Explore : Screen("explore", "Explore", Icons.Filled.Search)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person)

    companion object {
        val bottomNavItems = listOf(Shows, Movies, Explore, Profile)
    }
}

// Not a bottom-nav tab — only reachable by tapping a ShowCard, so it lives outside
// the sealed class above (it has no label/icon for the nav bar).
// Uses the show's real TMDB tv id. Not wired to any tap yet (nothing currently
// navigates here) — it's ready for whenever a show's title becomes clickable
// from EpisodeDetailScreen.
const val SHOW_DETAIL_ROUTE = "show_detail/{tvId}"

fun showDetailRoute(tvId: Int) = "show_detail/$tvId"

// Takes a compact "tvId-S{season}E{episode}" key (see ShowRepository.parseEpisodeRouteKey)
// rather than three separate route arguments — one string is simpler to pass around
// than a tvId/season/episode trio, and it's exactly what EpisodeRow.routeKey already is.
const val EPISODE_DETAIL_ROUTE = "episode_detail/{episodeKey}"

fun episodeDetailRoute(episodeKey: String) = "episode_detail/$episodeKey"

// Uses a real TMDB movie id rather than a title string — titles aren't unique/reliable
// (multiple movies can share a title), and TMDB's own detail/credits endpoints need
// the numeric id anyway, so routing on it directly avoids a title round-trip.
const val MOVIE_DETAIL_ROUTE = "movie_detail/{movieId}"

fun movieDetailRoute(movieId: Int) = "movie_detail/$movieId"

const val FOLLOW_LIST_ROUTE = "follow_list/{tab}"
fun followListRoute(tab: Int) = "follow_list/$tab"     // 0 = Following, 1 = Followers

const val EDIT_PROFILE_ROUTE = "edit_profile"

const val TITLE_LIST_ROUTE = "title_list/{kind}"

fun titleListRoute(kind: String) = "title_list/$kind"

const val LIST_MY_LIST = "my_list"

const val LIST_COMPLETED = "completed"

const val LIST_RATINGS = "ratings"

const val PICK_FAVORITE_ROUTE = "pick_favorite"

const val USER_PROFILE_ROUTE = "user/{userKey}"

fun userProfileRoute(userKey: String) = "user/$userKey"

const val RATINGS_ROUTE = "ratings/{userKey}"

fun ratingsRoute(userKey: String) = "ratings/$userKey"