package com.example.caughtup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.caughtup.ui.theme.HighlightedColor
import com.example.caughtup.ui.theme.SecWordColor
import com.example.caughtup.ui.components.ReleaseEntry
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.ui.text.style.TextAlign
import com.example.caughtup.ui.components.MediaType
import androidx.compose.foundation.layout.Spacer
import java.time.YearMonth
import java.time.Month
import java.time.Year
import java.time.format.TextStyle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import com.example.caughtup.ui.navigation.episodeDetailRoute
import com.example.caughtup.ui.navigation.movieDetailRoute
import androidx.compose.foundation.layout.heightIn
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.caughtup.ui.navigation.showDetailRoute

@Composable
fun CalendarScreen(
    navController:
    NavHostController,
    releases: List<ReleaseEntry>,
    selectedMonth: YearMonth,
    onMonthChange: (YearMonth) -> Unit

    ) {

    // Empty list
    val visibleReleases = releases.filter {
        YearMonth.from(it.releaseDate) == selectedMonth
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(
                    icon = Icons.Filled.ArrowBack,
                    tint = Color.White,
                    onClick = { navController.popBackStack() }
                )

                Text(
                    text = "Calendar",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(40.dp))
            }
        }



        item {
            MonthYearSelector(
                selected = selectedMonth,
                onSelectedChange = onMonthChange
            )
        }

        if (visibleReleases.isEmpty()) {
            item {
                Text(
                    text = "No releases this month.",
                    color = SecWordColor,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            items(visibleReleases) { entry ->
                ReleaseRowCard(
                    entry = entry,
                    onClick = {
                        when (entry.type) {
                            MediaType.MOVIE -> entry.movieID?.let {
                                navController.navigate(
                                    movieDetailRoute(it)
                                )
                            }

                            MediaType.SHOW ->
                                entry.showID?.let { navController.navigate(showDetailRoute(it)) }
                                    ?: entry.routeKey?.let{ navController.navigate(
                                        episodeDetailRoute(it)
                                    ) }
                        }
                    }
                )
            }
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
private fun MonthYearSelector(
    selected: YearMonth,
    onSelectedChange: (YearMonth) -> Unit
) {
    var monthMenuOpen by remember { mutableStateOf(false) }
    var yearMenuOpen by remember { mutableStateOf(false) }

    val locale = LocalConfiguration.current.locales[0]
    val thisYear = Year.now().value
    val years = (thisYear..thisYear + 2).toList()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Month dropdown
        Box {
            Row(
                modifier = Modifier.clickable { monthMenuOpen = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.month.getDisplayName(TextStyle.FULL, locale),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.White)
            }
            DropdownMenu(
                expanded = monthMenuOpen,
                onDismissRequest = { monthMenuOpen = false },
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .background(Color(0xFF1C1C1E))
            ) {
                Month.values().forEach { month ->
                    DropdownMenuItem(
                        text = {
                            Text( text = month.getDisplayName(TextStyle.FULL, locale),
                                color = Color.White)},
                        onClick = {
                            onSelectedChange(selected.withMonth(month.value))
                            monthMenuOpen = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Year dropdown
        Box {
            Row(
                modifier = Modifier.clickable { yearMenuOpen = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.year.toString(),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.White)
            }
            DropdownMenu(
                expanded = yearMenuOpen,
                onDismissRequest = { yearMenuOpen = false },
                modifier = Modifier
                    .heightIn(max = 300.dp)
                    .background(Color(0xFF1C1C1E))
            ) {
                years.forEach { year ->
                    DropdownMenuItem(
                        text = { Text(text = year.toString(), color = Color.White) },
                        onClick = {
                            onSelectedChange(selected.withYear(year))
                            yearMenuOpen = false
                        }
                    )
                }
            }
        }
    }
}
@Composable
private fun ReleaseRowCard(entry: ReleaseEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = Color.White,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = entry.posterURL,
            contentDescription = entry.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .width(60.dp)
                .height(90.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(text = entry.badgeText, color = HighlightedColor)
            Text(text = entry.title, color = Color.White)
            Text(
                text = entry.releaseDate.format(
                    DateTimeFormatter.ofPattern("MMMM d, yyyy")
                ), color = SecWordColor
            )
        }
    }
}



