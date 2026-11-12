package com.example.caughtup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.PosterTile
import com.example.caughtup.ui.components.ProfileAvatar

// Placeholder data until your database exists. (Real tmdbIds make the tiles tappable.)
private val sampleRatedShows = listOf(
    DiscoverItem("Dark", "2017", null, tmdbId = 70523, type = MediaType.SHOW, rating = 5.0),
    DiscoverItem("Wonder Man", "2026", null, type = MediaType.SHOW, rating = 4.4),
    DiscoverItem("A Knight of the Seven Kingdoms", "2025", null, type = MediaType.SHOW, rating = 5.0)
)
private val sampleRatedMovies = listOf(
    DiscoverItem("Raiders of the Lost Ark", "1981", null, tmdbId = 85, rating = 4.8),
    DiscoverItem("Fight Club", "1999", null, tmdbId = 550, rating = 4.6),
    DiscoverItem("Ghost In The Shell", "1995", null, rating = 4.6)
)

// owner = null means "my own ratings" (title only).
// owner = someone else shows their name under the title and their avatar top-right.
@Composable
fun MyRatingsScreen(
    navController: NavHostController,
    owner: ProfileInfo? = null,
    shows: List<DiscoverItem> = sampleRatedShows,
    movies: List<DiscoverItem> = sampleRatedMovies
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("My Ratings", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    if (owner != null) {
                        Text(owner.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
                if (owner != null) {
                    ProfileAvatar(
                        model = owner.avatarUrl,
                        size = 44.dp,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)
                    )
                }
            }
        }
        item { RatingSection("Shows", shows, navController) }
        item { RatingSection("Movies", movies, navController) }
    }
}

@Composable
private fun RatingSection(heading: String, items: List<DiscoverItem>, navController: NavHostController) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(heading, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
        if (items.isEmpty()) {
            Text("Nothing rated yet", color = Color(0xFF8E8E93), modifier = Modifier.padding(start = 16.dp, top = 12.dp))
        } else {
            LazyRow(
                modifier = Modifier.padding(top = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items) { item ->
                    Column {
                        PosterTile(
                            title = item.title,
                            year = item.year,
                            posterUrl = item.posterUrl,
                            onClick = { openItem(navController, item) },
                            width = 110.dp,
                            posterHeight = 156.dp,
                            titleSize = 14.sp,
                            yearSize = 13.sp
                        )
                        Row(
                            modifier = Modifier.width(110.dp).padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                            Text(formatRating(item.rating), color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

// 5.0 -> "5/5", 4.4 -> "4.4/5"
private fun formatRating(r: Double?): String {
    if (r == null) return "–"
    val text = if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
    return "$text/5"
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun MyRatingsScreenPreview() {
    MyRatingsScreen(navController = rememberNavController())
}