package com.example.caughtup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.caughtup.data.MovieRepository
import com.example.caughtup.data.ShowRepository
import com.example.caughtup.ui.components.BottomNavBar
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.EpisodeDetail
import com.example.caughtup.ui.components.MovieDetail
import com.example.caughtup.ui.components.ShowDetail
import com.example.caughtup.ui.navigation.EPISODE_DETAIL_ROUTE
import com.example.caughtup.ui.navigation.MOVIE_DETAIL_ROUTE
import com.example.caughtup.ui.navigation.SHOW_DETAIL_ROUTE
import com.example.caughtup.ui.navigation.Screen
import com.example.caughtup.ui.screens.CalendarScreen
import com.example.caughtup.ui.screens.EpisodeDetailScreen
import com.example.caughtup.ui.screens.MovieDetailScreen
import com.example.caughtup.ui.screens.MovieScreen
import com.example.caughtup.ui.screens.ProfileScreen
import com.example.caughtup.ui.screens.ShowDetailScreen
import com.example.caughtup.ui.screens.ShowsHomeScreen
import com.example.caughtup.ui.screens.SplashScreen
import com.example.caughtup.ui.theme.CaughtupBackground
import com.example.caughtup.ui.theme.PrimaryWordColor
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.ReleaseEntry
import com.example.caughtup.ui.screens.SearchTitleScreen
import java.time.YearMonth
import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import com.example.caughtup.ui.components.DiscoverState
import com.example.caughtup.ui.navigation.EDIT_PROFILE_ROUTE
import com.example.caughtup.ui.navigation.FOLLOW_LIST_ROUTE
import com.example.caughtup.ui.navigation.LIST_COMPLETED
import com.example.caughtup.ui.navigation.LIST_MY_LIST
import com.example.caughtup.ui.navigation.PICK_FAVORITE_ROUTE
import com.example.caughtup.ui.navigation.TITLE_LIST_ROUTE
import com.example.caughtup.ui.screens.FollowListScreen
import com.example.caughtup.ui.navigation.followListRoute
import com.example.caughtup.ui.screens.EditProfileScreen
import com.example.caughtup.ui.screens.TitleListScreen
import com.example.caughtup.ui.screens.sampleProfile
import com.example.caughtup.ui.navigation.RATINGS_ROUTE
import com.example.caughtup.ui.navigation.USER_PROFILE_ROUTE
import com.example.caughtup.ui.screens.MyRatingsScreen
import com.example.caughtup.ui.screens.PersonItem
import com.example.caughtup.ui.screens.sampleOtherProfile
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.caughtup.ui.screens.FavoritesViewModel
import com.example.caughtup.ui.screens.FollowListViewModel
import com.example.caughtup.ui.screens.TitleListViewModel
import com.example.caughtup.ui.screens.RatingsViewModel
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.caughtup.ui.components.showToast
import com.example.caughtup.ui.components.errorMessage
import com.example.caughtup.ui.components.isOnline
import com.example.caughtup.ui.components.showToast
import kotlinx.coroutines.CancellationException
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaughtupApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val main = Handler(Looper.getMainLooper())
        var wasLost = false

        if (!isOnline(context)) {
            wasLost = true
            showToast(context, "No internet connection. Some content can't be loaded.")
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) {
                wasLost = true
                main.post { showToast(context, "No internet connection. Some content can't be loaded.") }
            }
            override fun onAvailable(network: Network) {
                if (wasLost) {
                    wasLost = false
                    main.post { showToast(context, "Back online") }
                }
            }
        }
        cm.registerDefaultNetworkCallback(callback)
        onDispose { cm.unregisterNetworkCallback(callback) }
    }
    // The splash screen owns the whole display briefly — no top bar, no bottom
    // nav bar while it's showing. Everything else keeps both, same as before.
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showChrome = currentRoute != Screen.Splash.route
    val showTopBar = showChrome
            && currentRoute != Screen.Calendar.route
            && currentRoute != FOLLOW_LIST_ROUTE
            && currentRoute != Screen.Profile.route
            && currentRoute != EDIT_PROFILE_ROUTE
            && currentRoute != TITLE_LIST_ROUTE
            && currentRoute != RATINGS_ROUTE
            && currentRoute != USER_PROFILE_ROUTE
    val showBottomBar = showChrome && currentRoute != EDIT_PROFILE_ROUTE

    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = { Text("Caughtup") },
                    actions = {
                        IconButton(onClick = { navController.navigate(Screen.Calendar.route){launchSingleTop = true} }) {
                            Icon(imageVector = Icons.Filled.DateRange, contentDescription = "Calendar")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CaughtupBackground,
                        titleContentColor = PrimaryWordColor
                    )
                )
            }
        },
        bottomBar = { if (showBottomBar) BottomNavBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = if (showChrome) Modifier.padding(innerPadding) else Modifier
        ) {
            composable(Screen.Splash.route) { SplashScreen(navController = navController) }
            composable(Screen.Shows.route) { ShowsHomeScreen(navController = navController) }
            composable(Screen.Movies.route) { MovieScreen(navController = navController) }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    navController = navController,
                    profile = sampleProfile,
                    onEditClick = { navController.navigate(EDIT_PROFILE_ROUTE) },
                    onAddFavoriteClick = { navController.navigate(PICK_FAVORITE_ROUTE) }
                )
            }
            composable(EDIT_PROFILE_ROUTE){
                EditProfileScreen(
                    navController = navController,
                    profile = sampleProfile
                )
            }
            composable(PICK_FAVORITE_ROUTE) {
                val favoritesVm: FavoritesViewModel = viewModel()
                SearchTitleScreen(
                    navController = navController,
                    onPick = { item ->
                        favoritesVm.add(item)
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = FOLLOW_LIST_ROUTE,
                arguments = listOf(navArgument("tab") { type = NavType.IntType })
            ) { backStackEntry ->
                val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                val followVm: FollowListViewModel = viewModel()
                val following by followVm.following.collectAsState()
                val followers by followVm.followers.collectAsState()
                FollowListScreen(
                    navController = navController,
                    startTab = tab,
                    following = following,
                    followers = followers
                )
            }

            composable(Screen.Explore.route) {
                var discover by remember { mutableStateOf(DiscoverState()) }

                LaunchedEffect(Unit) {
                    discover = coroutineScope {
                        val newShows = async { loadRow("newShows") { ShowRepository.fetchNewShows() } }
                        val popularShows = async { loadRow("popularShows") { ShowRepository.fetchPopularShows() } }
                        val trendingShows = async { loadRow("trendingShows") { ShowRepository.fetchTrendingShows() } }
                        val anticipatedShows = async { loadRow("anticipatedShows") { ShowRepository.fetchAnticipatedShows() } }
                        val newMovies = async { loadRow("newMovies") { MovieRepository.fetchNewMovies() } }
                        val popularMovies = async { loadRow("popularMovies") { MovieRepository.fetchPopularMovies() } }
                        val trendingMovies = async { loadRow("trendingMovies") { MovieRepository.fetchTrendingMovies() } }
                        val anticipatedMovies = async { loadRow("anticipatedMovies") { MovieRepository.fetchAnticipatedMovies() } }

                        DiscoverState(
                            newShows = newShows.await(),
                            popularShows = popularShows.await(),
                            trendingShows = trendingShows.await(),
                            anticipatedShows = anticipatedShows.await(),
                            newMovies = newMovies.await(),
                            popularMovies = popularMovies.await(),
                            trendingMovies = trendingMovies.await(),
                            anticipatedMovies = anticipatedMovies.await()
                        )
                    }
                }

                SearchTitleScreen(navController = navController, state = discover)
            }

            composable(
                route = SHOW_DETAIL_ROUTE,
                arguments = listOf(navArgument("tvId") { type = NavType.IntType })
            ) { backStackEntry ->
                val tvId = backStackEntry.arguments?.getInt("tvId") ?: -1

                // Which season is currently displayed — starts at 1, but changes
                // whenever the user picks a different one from ShowDetailScreen's
                // season dropdown, which re-triggers the LaunchedEffect below to
                // fetch that season's real episode list from TMDB.
                var selectedSeason by remember(tvId) { mutableStateOf(1) }
                var show by remember(tvId) { mutableStateOf<ShowDetail?>(null) }
                var failed by remember(tvId) { mutableStateOf(false) }

                LaunchedEffect(tvId, selectedSeason) {
                    failed = false
                    show = null
                    try {
                        show = ShowRepository.fetchShowDetail(tvId, selectedSeason)
                    } catch (e: Exception) {
                        if(e is CancellationException) throw e
                        failed = true
                        showToast(context, errorMessage(e, context, "this show"))
                    }
                }

                when {
                    show != null -> ShowDetailScreen(
                        show = show,
                        tvId = tvId,
                        selectedSeason = selectedSeason,
                        onSeasonChange = { selectedSeason = it },
                        navController = navController
                    )
                    failed -> LoadFailedMessage("Couldn't load this show. Check your connection and try again.")
                    else -> LoadingSpinner()
                }
            }

            composable(
                route = EPISODE_DETAIL_ROUTE,
                arguments = listOf(navArgument("episodeKey") { type = NavType.StringType })
            ) { backStackEntry ->
                val episodeKey = backStackEntry.arguments?.getString("episodeKey")
                val parsed = episodeKey?.let { ShowRepository.parseEpisodeRouteKey(it) }

                var episode by remember(episodeKey) { mutableStateOf<EpisodeDetail?>(null) }
                var failed by remember(episodeKey) { mutableStateOf(false) }

                LaunchedEffect(episodeKey) {
                    failed = false
                    episode = null
                    if (parsed == null) {
                        failed = true
                        return@LaunchedEffect
                    }
                    val (tvId, season, episodeNumber) = parsed
                    try {
                        episode = ShowRepository.fetchEpisodeDetail(tvId, season, episodeNumber)
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        failed = true
                        showToast(context, errorMessage(e, context, "this episode"))
                    }
                }

                when {
                    episode != null -> EpisodeDetailScreen(episode = episode, navController = navController)
                    failed -> LoadFailedMessage("Couldn't load this episode. Check your connection and try again.")
                    else -> LoadingSpinner()
                }
            }

            composable(
                route = MOVIE_DETAIL_ROUTE,
                arguments = listOf(navArgument("movieId") { type = NavType.IntType })
            ) { backStackEntry ->
                val movieId = backStackEntry.arguments?.getInt("movieId") ?: -1

                var movie by remember(movieId) { mutableStateOf<MovieDetail?>(null) }
                var failed by remember(movieId) { mutableStateOf(false) }

                LaunchedEffect(movieId) {
                    failed = false
                    movie = null
                    try {
                        movie = MovieRepository.fetchMovieDetail(movieId)
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        failed = true
                        showToast(context, errorMessage(e, context, "this movie"))
                    }
                }

                when {
                    movie != null -> MovieDetailScreen(
                        movie = movie,
                        movieId = movieId,
                        navController = navController
                    )
                    failed -> LoadFailedMessage("Couldn't load this movie. Check your connection and try again.")
                    else -> LoadingSpinner()
                }
            }

            composable(Screen.Calendar.route) {
                var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
                var releases by remember { mutableStateOf<List<ReleaseEntry>>(emptyList()) }

                LaunchedEffect(selectedMonth) {
                    releases = try {
                        val movies = MovieRepository.fetchReleasesForMonth(selectedMonth)
                        val shows = ShowRepository.fetchShowPremieresForMonth(selectedMonth)
                        (movies + shows).sortedBy { it.releaseDate }
                    } catch (e: Exception) {
                        emptyList()
                    }
                }

                CalendarScreen(
                    navController = navController,
                    releases = releases,
                    selectedMonth = selectedMonth,
                    onMonthChange = { selectedMonth = it }
                )
            }

            composable(
                route = TITLE_LIST_ROUTE,
                arguments = listOf(navArgument("kind") { type = NavType.StringType })
            ) { entry ->
                val listVm: TitleListViewModel = viewModel()
                val myList by listVm.myList.collectAsState()
                val completed by listVm.completed.collectAsState()
                when (entry.arguments?.getString("kind")) {
                    LIST_MY_LIST -> TitleListScreen(
                        navController, "My List", myList,
                        "Your list is empty. Add shows and movies from Explore."
                    )
                    LIST_COMPLETED -> TitleListScreen(
                        navController, "Completed Titles", completed,
                        "Nothing completed yet."
                    )
                }
            }

            composable(
                route = RATINGS_ROUTE,
                arguments = listOf(navArgument("userKey") { type = NavType.StringType })
            ) { entry ->
                val userKey = entry.arguments?.getString("userKey")
                val isMine = userKey == "me"
                if (isMine) {
                    val ratingsVm: RatingsViewModel = viewModel()
                    val ratedShows by ratingsVm.shows.collectAsState()
                    val ratedMovies by ratingsVm.movies.collectAsState()
                    MyRatingsScreen(
                        navController = navController,
                        owner = null,
                        shows = ratedShows,
                        movies = ratedMovies
                    )
                } else {
                    MyRatingsScreen(navController = navController, owner = sampleOtherProfile)
                }
            }

            composable(
                route = USER_PROFILE_ROUTE,
                arguments = listOf(navArgument("userKey") { type = NavType.StringType })
            ) { entry ->
                // later: load the profile for entry.arguments?.getString("userKey")
                ProfileScreen(
                    navController = navController,
                    profile = sampleOtherProfile,
                    isOwner = false
                )
            }
        }
    }
}

// Small shared pieces for the three detail routes above — all three need the same
// "still loading" / "network call failed" placeholders while real data comes in.
@Composable
private fun LoadingSpinner() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = PrimaryWordColor)
    }
}

@Composable
private fun LoadFailedMessage(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, color = Color.White)
    }
}


private suspend fun loadRow(
    name: String,
    block: suspend () -> List<DiscoverItem>
): List<DiscoverItem> =
    try {
        block().also { Log.d("Discover", "$name -> ${it.size} items") }
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        Log.e("Discover", "$name failed", e)
        emptyList()
    }
