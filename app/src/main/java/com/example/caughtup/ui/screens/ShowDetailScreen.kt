package com.example.caughtup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.caughtup.data.local.entity.TitleStatus
import com.example.caughtup.ui.components.EpisodeRow
import com.example.caughtup.ui.components.ShowDetail
import com.example.caughtup.ui.navigation.episodeDetailRoute
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import com.example.caughtup.ui.components.MediaType
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import com.example.caughtup.ui.components.ConfirmDialog
import com.example.caughtup.ui.components.showToast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults

@Composable
fun ShowDetailScreen(
    show: ShowDetail?,
    tvId: Int,
    navController: NavController,
    onSeasonChange: (Int) -> Unit,
    selectedSeason: Int,
    vm: TrackViewModel = viewModel()
) {
    if (show == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Couldn't find that show.", color = SecWordColor, fontSize = 16.sp)
        }
        return
    }

    val tracked by vm.observeShow(tvId).collectAsState(initial = null)
    val watchedRows by vm.observeWatched(tvId).collectAsState(initial = emptyList())
    val watchedKeys = remember(watchedRows) {
        watchedRows.map { it.season to it.episode }.toSet()
    }

    val satus = tracked?.status
    val isInWatchlist = satus == TitleStatus.WATCHLIST || satus == TitleStatus.WATCHING
    val isWatched = satus == TitleStatus.COMPLETED

    // Next Up = the first unwatched episode AFTER the furthest one you've watched.
    val nextUpNumber: Int? =
        if (isInWatchlist && !isWatched) {
            val last = watchedKeys.maxWithOrNull(compareBy({ it.first }, { it.second }))
            when {
                last == null -> show.episodes.firstOrNull()?.episodeNumber
                selectedSeason < last.first -> null
                selectedSeason == last.first ->
                    show.episodes.firstOrNull { it.episodeNumber > last.second }?.episodeNumber
                selectedSeason == last.first + 1 -> show.episodes.firstOrNull()?.episodeNumber
                else -> null
            }
        } else null

    val context = LocalContext.current
    var removeDialog by rememberSaveable { mutableStateOf(false) }
    var pendingEpisode by rememberSaveable { mutableStateOf<Int?>(null) }
    var unwatchDialog by rememberSaveable { mutableStateOf(false) }

    val onBookmarkTap: () -> Unit = {
        if (isInWatchlist) removeDialog = true
        else {
            vm.toggleWatchlist(show, tvId, false)
            showToast(context, "Added \"${show.title}\" to Watchlist")
        }
    }
    val onMarkWatchedTap: () -> Unit = {
        if (isWatched) unwatchDialog = true
        else {
            vm.markShowWatched(show, tvId)
            showToast(context, "Marked \"${show.title}\" as watched")
        }
    }

    if (removeDialog) {
        ConfirmDialog(
            title = "Remove from Watchlist?",
            message = "Remove \"${show.title}\" from your watchlist? Your watched episodes will be cleared.",
            onConfirm = {
                vm.toggleWatchlist(show, tvId, true)
                removeDialog = false
                showToast(context, "Removed \"${show.title}\" from Watchlist")
            },
            onDismiss = { removeDialog = false }
        )
    }
    if (unwatchDialog) {
        ConfirmDialog(
            title = "Unmark as watched?",
            message = "\"${show.title}\" will go back to your watchlist and its watched episodes will be cleared.",
            confirmText = "Unmark",
            onConfirm = {
                vm.unmarkShowWatched(show, tvId)
                unwatchDialog = false
                showToast(context, "Moved \"${show.title}\" back to Watchlist")
            },
            onDismiss = { unwatchDialog = false }
        )
    }

    pendingEpisode?.let { ep ->
        val missing = show.episodes.map { it.episodeNumber }
            .filter { it < ep && (selectedSeason to it) !in watchedKeys }
        AlertDialog(
            onDismissRequest = { pendingEpisode = null },
            title = { Text("Mark earlier episodes?") },
            text = {
                Column {
                    Text(
                        "You have ${missing.size} unmarked episode${if (missing.size == 1) "" else "s"} " +
                                "before E$ep. Mark them as watched too?"
                    )
                    TextButton(onClick = {
                        vm.stopAskingAboutSkipped(tvId)
                        vm.toggleEpisode(show, tvId, selectedSeason, ep, true)
                        pendingEpisode = null
                        showToast(context, "Marked E$ep. We won't ask again for this show.")
                    },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2F6F9F))
                    ) { Text("No, and don't ask again for this show") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.markEpisodesWatched(show, tvId, selectedSeason, missing + ep)
                    pendingEpisode = null
                    showToast(context, "Marked ${missing.size + 1} episodes as watched")
                },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2F6F9F))
                ) { Text("Mark all") }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.toggleEpisode(show, tvId, selectedSeason, ep, true)
                    pendingEpisode = null
                    showToast(context, "Episode marked as watched")
                },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF2F6F9F))
                ) { Text("Just this one") }
            }
        )
    }

    val favVm: FavoritesViewModel = viewModel()
    val isFavorite by favVm.isFavorite(tvId, MediaType.SHOW).collectAsState(initial = false)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                if (show.heroRes != null) {
                    Image(
                        painter = painterResource(id = show.heroRes),
                        contentDescription = show.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = show.heroUrl,
                        contentDescription = show.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC000000))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircleIconButton(
                        icon = Icons.Filled.ArrowBack,
                        tint = Color.White,
                        onClick = { navController.popBackStack() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircleIconButton(
                            icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            tint = if (isFavorite) Color.Red else Color.White,
                            onClick = {
                                favVm.toggle(
                                    tmdbId = tvId,
                                    type = MediaType.SHOW,
                                    title = show.title,
                                    year = "",
                                    posterUrl = show.heroUrl,
                                    currentlyFavorite = isFavorite
                                )
                                showToast(context, if (isFavorite)
                                    "Removed from Favorites" else "Added to Favorites")
                            }
                        )
                        CircleIconButton(
                            icon = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            tint = if (isInWatchlist) HighlightedColor else Color.White,
                            onClick = onBookmarkTap
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Text(
                    text = show.title,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = HighlightedColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = " ${show.rating} · ${show.seasonCount} season${if (show.seasonCount == 1) "" else "s"} · ${show.network}",
                        color = SecWordColor,
                        fontSize = 14.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    show.genres.forEach { genre -> GenreChip(text = genre) }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionButton(
                        text = "In Watchlist",
                        icon = if (isInWatchlist) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        isActive = isInWatchlist,
                        modifier = Modifier.weight(1f).border(
                            width = 1.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ),
                        onClick = onBookmarkTap
                    )
                    ActionButton(
                        text = "Mark Watched",
                        icon = if (isWatched) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        isActive = isWatched,
                        modifier = Modifier.weight(1f).border(
                            width = 1.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp)
                        ),
                        onClick = onMarkWatchedTap
                    )
                }

                // Season dropdown: picking one calls onSeasonChange, which CaughtupApp uses
                // to re-fetch that season's episode list from TMDB.
                var seasonMenuExpanded by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF000000))
                            .border(
                                width = 1.dp,
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { seasonMenuExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = show.currentSeasonLabel, color = Color.White, fontSize = 14.sp)
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = seasonMenuExpanded,
                        onDismissRequest = { seasonMenuExpanded = false }
                    ) {
                        (1..show.seasonCount).forEach { seasonNumber ->
                            DropdownMenuItem(
                                text = { Text("Season $seasonNumber") },
                                onClick = {
                                    seasonMenuExpanded = false
                                    if (seasonNumber != selectedSeason) {
                                        onSeasonChange(seasonNumber)
                                    }
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Synopsis",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp)
                )
                Text(
                    text = show.synopsis,
                    color = SecWordColor,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = "Episodes",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }

        items(show.episodes) { episode ->
            val watched = (selectedSeason to episode.episodeNumber) in watchedKeys
            EpisodeRowCard(
                episode = episode,
                isWatched = watched,
                isNextUp = episode.episodeNumber == nextUpNumber,
                onClick = { navController.navigate(episodeDetailRoute(episode.routeKey)) },
                onToggleWatched = {
                    val hasSkipped = show.episodes.any {
                        it.episodeNumber < episode.episodeNumber &&
                                (selectedSeason to it.episodeNumber) !in watchedKeys
                    }
                    if (!watched && hasSkipped && vm.askAboutSkippedEpisodes(tvId)) {
                        pendingEpisode = episode.episodeNumber
                    } else {
                        vm.toggleEpisode(show, tvId, selectedSeason, episode.episodeNumber, !watched)
                        showToast(context, if (watched) "Episode unmarked" else "Episode marked as watched")
                    }
                }
            )
        }
    }
}

@Composable
private fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0x66000000)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick) {
            Icon(imageVector = icon, contentDescription = null, tint = tint)
        }
    }
}

@Composable
private fun GenreChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF000000))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = SecWordColor, fontSize = 13.sp)
    }
}

@Composable
private fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) HighlightedColor.copy(alpha = 0.15f) else Color(0xFF000000))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) HighlightedColor else SecWordColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            color = if (isActive) HighlightedColor else SecWordColor,
            fontSize = 13.sp,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
private fun EpisodeRowCard(
    episode: EpisodeRow,
    isWatched: Boolean,
    isNextUp: Boolean,
    onClick: () -> Unit,
    onToggleWatched: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (isNextUp) HighlightedColor else Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(96.dp)
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF000000))
        ) {
            if (episode.thumbnailRes != null) {
                Image(
                    painter = painterResource(id = episode.thumbnailRes),
                    contentDescription = episode.episodeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (episode.thumbnailUrl != null) {
                AsyncImage(
                    model = episode.thumbnailUrl,
                    contentDescription = episode.episodeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = "E${episode.episodeNumber} · ${episode.episodeTitle}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isNextUp) "Next Up · ${episode.airDate}" else episode.airDate,
                color = if (isNextUp) HighlightedColor else SecWordColor,
                fontSize = 12.sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = HighlightedColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = " ${episode.rating}",
                color = SecWordColor,
                fontSize = 12.sp
            )
        }

        // The check is now a real button: a 40dp tap target around the 22dp circle.
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onToggleWatched),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (isWatched) HighlightedColor else Color(0xFF000000))
                    .border(1.dp, if (isWatched) HighlightedColor else SecWordColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = if (isWatched) "Watched" else "Mark as watched",
                    tint = if (isWatched) Color.White else SecWordColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
