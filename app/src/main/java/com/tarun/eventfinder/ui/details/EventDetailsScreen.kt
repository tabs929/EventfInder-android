package com.tarun.eventfinder.ui.details


import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.tarun.eventfinder.data.model.EventDetailsResponse
import com.tarun.eventfinder.data.model.TmAttraction
import com.tarun.eventfinder.data.model.FavoriteItem
import com.tarun.eventfinder.data.repository.FavoritesRepository
import kotlinx.coroutines.launch
import com.tarun.eventfinder.utils.formatDate
import com.tarun.eventfinder.utils.formatTime
import com.tarun.eventfinder.utils.formatSmartDateTime
import com.tarun.eventfinder.utils.formatPrice
import com.tarun.eventfinder.utils.formatStatus
import com.tarun.eventfinder.utils.formatFollowers



@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EventDetailsScreen(
    eventId: String,
    viewModel: EventDetailsViewModel,
    onBack: () -> Unit = {}
) {
    val uiState = viewModel.uiState
    LaunchedEffect(eventId) {
        viewModel.loadEventDetails(eventId)
    }

    when (uiState) {

        is EventDetailsUiState.Loading -> {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is EventDetailsUiState.Error -> {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Error loading event: ${uiState.message}")
            }
        }

        is EventDetailsUiState.Success -> {
            val event = uiState.data

            // Hoisted tabs and pager state for sync between TopBar TabRow and pager
            val tabItems = listOf(
                "Details" to Icons.Outlined.Description,
                "Artist" to Icons.Outlined.Person,
                "Venue" to Icons.Outlined.EventSeat
            )
            val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabItems.size })

            Scaffold(
                topBar = {
                    // Favorites state
                    val favoritesRepo = remember { FavoritesRepository.getInstance() }
                    val favorites by favoritesRepo.favorites.collectAsState()
                    val scope = rememberCoroutineScope()

                    Column {
                        TopAppBar(
                            title = { 
                                Text(
                                    event.name ?: "Event",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.basicMarquee()
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            navigationIcon = {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            },
                            actions = {
                                val isFavorite = favorites.any { it.eventId == (event.id ?: "") }
                                IconButton(onClick = {
                                    scope.launch {
                                        val id = event.id ?: return@launch
                                        if (favoritesRepo.isFavorite(id)) {
                                            favoritesRepo.removeFavorite(id)
                                        } else {
                                            val start = event.dates?.start
                                            val combinedDateTime = formatSmartDateTime(start?.localDate, start?.localTime)
                                            val item = FavoriteItem(
                                                eventId = id,
                                                name = event.name ?: "Event",
                                                date = combinedDateTime,
                                                venue = event.embedded?.venues?.firstOrNull()?.name,
                                                image = event.images?.firstOrNull()?.url,
                                                segment = event.classifications?.firstOrNull()?.segment?.name
                                            )
                                            favoritesRepo.addFavorite(item)
                                        }
                                    }
                                }) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = if (isFavorite) "Remove Favorite" else "Add Favorite"
                                    )
                                }
                            }
                        )
                        // TabRow attached to TopBar with icons
                        TabRow(selectedTabIndex = pagerState.currentPage) {
                            tabItems.forEachIndexed { index, pair ->
                                val title = pair.first
                                val icon = pair.second
                                Tab(
                                    selected = pagerState.currentPage == index,
                                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                    text = { Text(title) },
                                    icon = { Icon(icon, contentDescription = null) }
                                )
                            }
                        }
                    }
                }
                ) { innerPadding ->
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    ) { page ->
                        when (page) {
                            0 -> EventDetailsTab(event)
                            1 -> ArtistsTab(event, viewModel)
                            2 -> VenueTab(event)
                        }
                    }
                }
        }
    }
}

@Composable
fun DetailsContent(
    event: EventDetailsResponse,
    onBack: () -> Unit
) {
    val scroll = rememberScrollState()
    val context = LocalContext.current
    val imageUrl = event.images?.firstOrNull()?.url ?: ""
    val venue = event.embedded?.venues?.firstOrNull()
    val artist = event.embedded?.attractions?.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp)
    ) {

        // EVENT IMAGE
        Image(
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                    .error(com.tarun.eventfinder.R.drawable.error_rect)
                    .crossfade(true)
                    .build()
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(16.dp))

        // TITLE
        Text(
            text = event.name ?: "Unknown Event",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
        // DATE
        Text(
            text = event.dates?.start?.localDate ?: "Date TBD",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(12.dp))

        // VENUE INFO
        if (venue != null) {
            Text(
                text = "Venue:",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(venue.name ?: "Unknown Venue")
            Text("${venue.city?.name ?: ""}, ${venue.state?.name ?: ""}")
        }

        Spacer(Modifier.height(16.dp))

        // GENRE
        event.classifications?.firstOrNull()?.segment?.name?.let {
            Text("Genre: $it")
        }

        Spacer(Modifier.height(16.dp))

        // ARTIST (if exists)
        if (artist != null) {
            Text(
                text = "Artist:",
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = artist.name ?: "Unknown"
            )
        }

        Spacer(Modifier.height(20.dp))

        // BUY TICKETS BUTTON (only show if tickets are on sale)
        val isOffSale = event.dates?.status?.code?.equals("offsale", ignoreCase = true) == true
        
        if (!isOffSale) {
            event.url?.let { url ->
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buy Tickets")
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        com.tarun.eventfinder.ui.components.PoweredByTicketmaster(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
@Composable
fun EventDetailsTabs(event: EventDetailsResponse, viewModel: EventDetailsViewModel, modifier: Modifier = Modifier) {

    var selectedTab by remember { mutableStateOf(0) }

    val tabs = listOf("Details", "Artists", "Venue")

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        when (selectedTab) {
            0 -> EventDetailsTab(event)
            1 -> ArtistsTab(event, viewModel)
            2 -> VenueTab(event)
        }
    }
}
@Composable
fun EventDetailsTab(event: EventDetailsResponse) {

    val imageUrl = event.images?.firstOrNull()?.url ?: ""
    val venue = event.embedded?.venues?.firstOrNull()
    val start = event.dates?.start
    val status = event.dates?.status?.code
    val priceRange = event.priceRanges?.firstOrNull()
    val classification = event.classifications?.firstOrNull()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Event Card with Title and Action Icons
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "Event",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        // External link icon - opens Ticketmaster
                        event.url?.let { url ->
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "Open in Ticketmaster",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        // Share icon (only show if tickets are not off sale)
                        val isOffSale = event.dates?.status?.code?.equals("offsale", ignoreCase = true) == true
                        if (!isOffSale) {
                            IconButton(onClick = {
                                val shareText = buildString {
                                    appendLine(event.name ?: "Event")
                                    appendLine("Date: ${formatDate(start?.localDate)} • ${formatTime(start?.localTime)}")
                                    venue?.let { v ->
                                        appendLine("Venue: ${v.name ?: "N/A"}")
                                    }
                                    event.url?.let { append(it) }
                                }
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                            }) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Share Event",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Text(
                    text = "Date",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatSmartDateTime(start?.localDate, start?.localTime),
                    style = MaterialTheme.typography.bodyMedium
                )

                // Artist list
                Text(
                    text = "Artists",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                event.embedded?.attractions?.mapNotNull { it.name }?.joinToString(", ")?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Venue
                Text(
                    text = "Venue",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = venue?.name ?: "N/A",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(8.dp))

                // Genres (segment, genre, subGenre, type, subType)
                val genreItems = buildList {
                    classification?.segment?.name?.let { if (it != "Undefined") add(it) }
                    classification?.genre?.name?.let { if (it != "Undefined") add(it) }
                    classification?.subGenre?.name?.let { if (it != "Undefined") add(it) }
                    classification?.type?.name?.let { if (it != "Undefined") add(it) }
                    classification?.subType?.name?.let { if (it != "Undefined") add(it) }
                }.distinct()
                if (genreItems.isNotEmpty()) {
                    Text(
                        text = "Genres",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        var currentRow = mutableListOf<String>()
                        genreItems.forEachIndexed { index, label ->
                            currentRow.add(label)
                            if (currentRow.size == 3 || index == genreItems.lastIndex) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    currentRow.forEach { item ->
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(item) },
                                            colors = SuggestionChipDefaults.suggestionChipColors(
                                                containerColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFF5F5F5),
                                                labelColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = SuggestionChipDefaults.suggestionChipBorder(
                                                borderColor = if (isSystemInDarkTheme()) Color.DarkGray else Color(0xFFE0E0E0),
                                                enabled = true
                                            )
                                        )
                                    }
                                }
                                currentRow = mutableListOf()
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // Price Range
                priceRange?.let {
                    Text(
                        text = "Price Ranges",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = formatPrice(it.min, it.max, it.currency),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                }

                // Ticket Status
                if (!status.isNullOrBlank()) {
                    Text(
                        text = "Ticket Status",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    AssistChip(
                        onClick = {},
                        label = { Text(formatStatus(status)) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = when (status.lowercase()) {
                                "onsale" -> MaterialTheme.colorScheme.primaryContainer
                                "offsale" -> MaterialTheme.colorScheme.secondaryContainer
                                "canceled" -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    )
                }
            }
        }

        // SEATMAP
        event.seatmap?.staticUrl?.let { seatmapUrl ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Seatmap",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(LocalContext.current)
                                .data(seatmapUrl)
                                .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                                .error(com.tarun.eventfinder.R.drawable.error_rect)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        com.tarun.eventfinder.ui.components.PoweredByTicketmaster(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun VenueTab(event: EventDetailsResponse) {

    val venue = event.embedded?.venues?.firstOrNull()

    if (venue == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text("No venue information available")
        }
        return
    }

    val scroll = rememberScrollState()
    val context = LocalContext.current
    val coverImage = venue.images?.firstOrNull()?.url
    val lat = venue.location?.latitude
    val lng = venue.location?.longitude

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Venue card with cover image and clickable to open maps
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (!lat.isNullOrEmpty() && !lng.isNullOrEmpty()) {
                        val gmmIntentUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${venue.name})")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        context.startActivity(mapIntent)
                    }
                }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!coverImage.isNullOrBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(LocalContext.current)
                                .data(coverImage)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            venue.name ?: "N/A",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val addr = buildString {
                            venue.address?.line1?.let { append(it) }
                            val city = venue.city?.name
                            val state = venue.state?.stateCode ?: venue.state?.name
                            if (!city.isNullOrBlank() || !state.isNullOrBlank()) {
                                if (isNotEmpty()) append(", ")
                                append(listOfNotNull(city, state).joinToString(", "))
                            }
                        }
                        if (addr.isNotBlank()) {
                            Text(
                                addr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    venue.url?.let { url ->
                        IconButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = "Open venue on Ticketmaster",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // PHONE
        if (!venue.boxOfficeInfo?.phoneNumberDetail.isNullOrBlank()) {
            Text("Phone", fontWeight = FontWeight.SemiBold)
            Text(venue.boxOfficeInfo?.phoneNumberDetail ?: "N/A")
        }

        // OPEN HOURS
        if (!venue.boxOfficeInfo?.openHoursDetail.isNullOrBlank()) {
            Text("Open Hours", fontWeight = FontWeight.SemiBold)
            Text(venue.boxOfficeInfo?.openHoursDetail ?: "N/A")
        }

        // GENERAL RULES
        if (!venue.generalInfo?.generalRule.isNullOrBlank()) {
            Text("General Rules", fontWeight = FontWeight.SemiBold)
            Text(venue.generalInfo?.generalRule ?: "N/A")
        }

        // CHILD RULES
        if (!venue.generalInfo?.childRule.isNullOrBlank()) {
            Text("Child Rules", fontWeight = FontWeight.SemiBold)
            Text(venue.generalInfo?.childRule ?: "N/A")
        }

        Spacer(Modifier.height(20.dp))

        com.tarun.eventfinder.ui.components.PoweredByTicketmaster(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun ArtistsTab(event: EventDetailsResponse, viewModel: EventDetailsViewModel) {

    // Show artist info only for Music events; otherwise display message
    val isMusic = event.classifications?.firstOrNull()?.segment?.name?.equals("Music", ignoreCase = true) == true
    val attractions = if (isMusic) (event.embedded?.attractions ?: emptyList()) else emptyList()

    if (attractions.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No artist data",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                )
            }
        }
        return
    }

    val attraction = attractions.firstOrNull() ?: return
    val artistName = attraction.name ?: "Unknown Artist"
    val artistImage = attraction.images?.firstOrNull()?.url

    // Trigger Spotify load when tab opens
    LaunchedEffect(artistName) {
        viewModel.loadSpotifyData(artistName)
    }

    val artistInfo = viewModel.artistInfo
    val albums = viewModel.albums
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Artist header card
        Card {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(artistInfo?.imageUrl ?: artistImage)
                            .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                            .error(com.tarun.eventfinder.R.drawable.error_rect)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    contentScale = ContentScale.Crop
                )

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        artistInfo?.name ?: artistName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (artistInfo?.followerCount != null) {
                        Text("Followers: ${formatFollowers(artistInfo.followerCount)}")
                    }
                    if (artistInfo?.popularity != null) {
                        Text("Popularity: ${artistInfo.popularity}%")
                    }
                    // Genre chip
                    val genre = artistInfo?.genres?.firstOrNull()
                    if (!genre.isNullOrBlank()) {
                        AssistChip(onClick = {}, label = { Text(genre) })
                    }
                }

                // External open in Spotify icon
                artistInfo?.spotifyUrl?.let { url ->
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        context.startActivity(intent)
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open in Spotify")
                    }
                }
            }
        }


        // Albums section
        if (albums.isNotEmpty()) {
            Text("Albums", style = MaterialTheme.typography.titleMedium)

            // Reverse chronological order by release date
            val sortedAlbums = albums.sortedByDescending { album ->
                try {
                    java.time.LocalDate.parse(album.releaseDate)
                } catch (_: Exception) {
                    try { java.time.LocalDate.of(album.releaseDate?.toInt() ?: 0, 1, 1) } catch (_: Exception) { java.time.LocalDate.MIN }
                }
            }
            AlbumsGrid(sortedAlbums)
        }
    }
}

@Composable
private fun AlbumsGrid(albums: List<com.tarun.eventfinder.data.model.SpotifyAlbum>) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 600.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(albums.size) { index ->
            AlbumCard(albums[index])
        }
    }
}

@Composable
private fun AlbumCard(album: com.tarun.eventfinder.data.model.SpotifyAlbum) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !album.spotifyUrl.isNullOrBlank()) {
                album.spotifyUrl?.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(
                    ImageRequest.Builder(LocalContext.current)
                        .data(album.imageUrl)
                        .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                        .error(com.tarun.eventfinder.R.drawable.error_rect)
                        .crossfade(true)
                        .build()
                ),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(8.dp))
            Text(
                album.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium
            )
            val dateText = album.releaseDate?.let { rd ->
                try {
                    java.time.LocalDate.parse(rd).format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                } catch (_: Exception) { null }
            }
            if (!dateText.isNullOrBlank()) {
                Text(dateText, style = MaterialTheme.typography.bodySmall)
            }
            album.totalTracks?.let { tracks ->
                Text("$tracks tracks", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
