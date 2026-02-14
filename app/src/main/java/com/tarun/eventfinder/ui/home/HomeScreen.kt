package com.tarun.eventfinder.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.tarun.eventfinder.data.model.FavoriteItem
import com.tarun.eventfinder.data.repository.FavoritesRepository
import com.tarun.eventfinder.ui.components.CategoryBadge
import com.tarun.eventfinder.ui.components.PoweredByTicketmaster
import com.tarun.eventfinder.utils.getTimeElapsed
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val snackbarHostState = remember { SnackbarHostState() }
    val isDarkMode = isSystemInDarkTheme()
    val headerColor = MaterialTheme.colorScheme.primaryContainer
    val titleColor = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
    val iconColor = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onPrimaryContainer

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Surface(color = headerColor) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
                ) {
                    Text(
                        text = "Event Search",
                        color = titleColor,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                    IconButton(
                        onClick = { navController.navigate("search") },
                        modifier = Modifier.align(Alignment.BottomEnd)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = iconColor
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val favoritesRepo = remember { FavoritesRepository.getInstance() }
        val favorites by favoritesRepo.favorites.collectAsState()
        val error by favoritesRepo.error.collectAsState()
        LaunchedEffect(Unit) {
            favoritesRepo.loadFavorites()
        }

        LaunchedEffect(error) {
            error?.let {
                snackbarHostState.showSnackbar("Unable to load favorites: $it")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Current Date header
            val today = LocalDate.now()
            val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy")
            Text(
                text = today.format(formatter),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
            
            // Favorites header strip - uses Material3 semantic color
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Favorites",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            if (favorites.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "No favorites",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp)
                    )
                }
                
                // Powered by TicketMaster right after the card
                PoweredByTicketmaster(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            } else {
                val sorted = favorites.sortedBy { it.addedAt }
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sorted) { favorite ->
                        FavoriteEventCard(
                            favorite = favorite,
                            onClick = { navController.navigate("details/${favorite.eventId}") }
                        )
                    }
                    
                    // Powered by TicketMaster right after the last favorite item
                    item {
                        PoweredByTicketmaster(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteEventCard(
    favorite: FavoriteItem,
    onClick: () -> Unit
) {
    val isDarkMode = isSystemInDarkTheme()

    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(favorite.addedAt) {
        while (true) {
            currentTime = System.currentTimeMillis()
            val elapsedSeconds = (currentTime - favorite.addedAt) / 1000
            kotlinx.coroutines.delay(if (elapsedSeconds < 60) 1000L else 60000L)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(favorite.image)
                        .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                        .error(com.tarun.eventfinder.R.drawable.error_rect)
                        .memoryCacheKey(favorite.image)
                        .diskCacheKey(favorite.image)
                        .size(144, 144)
                        .crossfade(200) // Faster crossfade (200ms)
                        .build(),
                    contentScale = ContentScale.Crop
                ),
                contentDescription = favorite.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(6.dp)), // Square with subtle rounded corners
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                // Event title - white in dark mode, dark gray in light mode
                Text(
                    favorite.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                // Date and time - light gray in dark mode, dark gray in light mode
                Text(
                    favorite.date ?: "Date TBD",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Time elapsed and arrow on the right, slightly lower to create space from title
            Row(
                modifier = Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (favorite.addedAt > 0) {
                    Text(
                        getTimeElapsed(favorite.addedAt),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "View details",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
