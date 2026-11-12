package com.example.caughtup.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.caughtup.ui.components.DiscoverItem
import com.example.caughtup.ui.components.MediaType
import com.example.caughtup.ui.components.PosterTile
import com.example.caughtup.ui.components.ProfileAvatar
import com.example.caughtup.ui.components.ProfileBanner
import com.example.caughtup.ui.navigation.LIST_COMPLETED
import com.example.caughtup.ui.navigation.LIST_MY_LIST
import com.example.caughtup.ui.navigation.followListRoute
import com.example.caughtup.ui.navigation.movieDetailRoute
import com.example.caughtup.ui.navigation.ratingsRoute
import com.example.caughtup.ui.navigation.showDetailRoute
import com.example.caughtup.ui.navigation.titleListRoute
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

// Placeholder model until your own database exists. Everything the screen shows comes from here.
data class ProfileInfo(
    val name: String,
    val handle: String,
    val bannerUrl: String? = null,
    val avatarUrl: String? = null,
    val followers: Int = 0,
    val following: Int = 0,
    val titlesWatched: Int = 0,
    val myListCount: Int = 0,
    val completedCount: Int = 0,
    val favorites: List<DiscoverItem> = emptyList(),
    val isFollowing: Boolean = false
)

// Sample data so the screens aren't empty. Replace with real data from your backend later.
// (Look up real tmdbIds on themoviedb.org; null ids simply don't navigate.)
val sampleProfile = ProfileInfo(
    name = "Marcus Vance",
    handle = "@vance_marcus",
    followers = 50,
    following = 100,
    titlesWatched = 342,
    myListCount = 18,
    completedCount = 47,
    favorites = listOf(
        DiscoverItem("Blade Runner 2049", "2017", null, tmdbId = 335984),
        DiscoverItem("Monster", "2004", null, type = MediaType.SHOW),
        DiscoverItem("Star Wars", "1977", null, tmdbId = 11),
        DiscoverItem("The Penguin", "2024", null, type = MediaType.SHOW)
    )
)

val sampleOtherProfile = ProfileInfo(
    name = "Chrome Guy",
    handle = "@cosmic_drifter",
    followers = 540,
    following = 170,
    titlesWatched = 1000,
    myListCount = 50,
    completedCount = 45,
    isFollowing = true,
    favorites = listOf(
        DiscoverItem("Let The Right One In", "2008", null),
        DiscoverItem("Pan's Labyrinth", "2006", null),
        DiscoverItem("Breaking Bad", "2008", null, tmdbId = 1396, type = MediaType.SHOW),
        DiscoverItem("Batman: The Animated Series", "1992", null, type = MediaType.SHOW)
    )
)

// isOwner = true  -> your own profile (edit button, "+" tile)
// isOwner = false -> someone else's profile (back button, Follow button, view only)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    profile: ProfileInfo = sampleProfile,
    isOwner: Boolean = true,
    onEditClick: () -> Unit = {},
    onAddFavoriteClick: () -> Unit = {},
    onFollowClick: () -> Unit = {}
) {
    val openItem: (DiscoverItem) -> Unit = { item ->
        item.tmdbId?.let { id ->
            when (item.type) {
                MediaType.MOVIE -> navController.navigate(movieDetailRoute(id))
                MediaType.SHOW -> navController.navigate(showDetailRoute(id))
            }
        }
    }

    val favVm: FavoritesViewModel = viewModel()
    val saved by favVm.favorites.collectAsState()
    val favoriteItems: List<DiscoverItem> =
        if (isOwner) saved.map {
            DiscoverItem(it.title, it.year, it.posterUrl, tmdbId = it.tmdbId, type = it.type)
        } else profile.favorites

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            ProfileHeader(
                profile = profile,
                isOwner = isOwner,
                onEditClick = onEditClick,
                onBackClick = { navController.popBackStack() }
            )
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            profile.name,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            profile.handle,
                            color = HighlightedColor,
                            fontSize = 14.sp
                        )
                    }
                    if (!isOwner) {
                        Text(
                            text = if (profile.isFollowing) "Following" else "Follow",
                            color = HighlightedColor,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1C1C1E))
                                .border(1.dp, Color(0xFF2A2A2D), RoundedCornerShape(10.dp))
                                .clickable(onClick = onFollowClick)
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Tapping a count opens the follow screen already on that tab.
                    CountLabel(profile.followers, "Followers") {
                        navController.navigate(followListRoute(1))
                    }
                    CountLabel(profile.following, "Following") {
                        navController.navigate(followListRoute(0))
                    }
                }

                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clickable {
                            navController.navigate(ratingsRoute(profile.handle.removePrefix("@")))
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "My ratings",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.padding(start = 4.dp).size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF151518))
                        .border(1.dp, Color(0xFF2A2A2D), RoundedCornerShape(16.dp))
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        "TITLES WATCHED",
                        color = SecWordColor,
                        fontSize = 12.sp
                    )
                    Text(
                        profile.titlesWatched.toString(),
                        color = HighlightedColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    "My Playlists & Lists",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 28.dp, bottom = 16.dp)
                )
                ListRow(Icons.Filled.List, "My List", profile.myListCount) {
                    navController.navigate(titleListRoute(LIST_MY_LIST))
                }
                Spacer(Modifier.height(16.dp))
                ListRow(Icons.Filled.CheckCircle, "Completed Titles", profile.completedCount) {
                    navController.navigate(titleListRoute(LIST_COMPLETED))
                }
            }
        }

        item {
            Text(
                "All-Time Favorites",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 28.dp, bottom = 12.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteItems) { item ->
                    PosterTile(
                        title = item.title,
                        year = item.year,
                        posterUrl = item.posterUrl,
                        onClick = { openItem(item) },
                        width = 72.dp,
                        posterHeight = 108.dp,
                        titleSize = 11.sp,
                        yearSize = 10.sp
                    )
                }
                if (isOwner) {
                    item { AddTile(onClick = onAddFavoriteClick) }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    profile: ProfileInfo,
    isOwner: Boolean,
    onEditClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
        ProfileBanner(profile.bannerUrl, Modifier.fillMaxSize())

        if (isOwner) {
            // Edit button, top-right.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(onClick = onEditClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MoreHoriz,
                    contentDescription = "Edit profile",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            // Back button, top-left, when viewing someone else.
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Avatar hangs 24 dp below the banner.
        ProfileAvatar(
            profile.avatarUrl,
            72.dp,
            Modifier.align(Alignment.BottomStart).offset(x = 16.dp, y = 24.dp)
        )
    }
    Spacer(Modifier.height(36.dp))   // room for the part of the avatar that hangs below
}

@Composable
private fun CountLabel(count: Int, label: String, onClick: () -> Unit) {
    Row(modifier = Modifier.clickable(onClick = onClick)) {
        Text(
            count.toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            " $label",
            color = SecWordColor,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ListRow(icon: ImageVector, label: String, count: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF151518))
            .border(1.dp, Color(0xFF2A2A2D), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = HighlightedColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f).padding(start = 12.dp)
        )
        Text(
            "$count titles",
            color = SecWordColor,
            fontSize = 13.sp
        )
    }
}

// Always the last item in the favorites row. With no favorites it's the only thing there;
// once favorites exist they appear to its left.
@Composable
private fun AddTile(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier = Modifier.width(72.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .clip(shape)
                .background(Color(0xFF151518))
                .border(1.dp, Color(0xFF2A2A2D), shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = "Add a favorite",
                tint = HighlightedColor,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            "Add",
            color = SecWordColor,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileScreenPreview() {
    ProfileScreen(navController = rememberNavController())
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileScreenOtherUserPreview() {
    ProfileScreen(
        navController = rememberNavController(),
        profile = sampleOtherProfile,
        isOwner = false
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 402, heightDp = 874)
@Composable
private fun ProfileScreenEmptyPreview() {
    ProfileScreen(
        navController = rememberNavController(),
        profile = ProfileInfo(name = "New User", handle = "@new_user")
    )
}