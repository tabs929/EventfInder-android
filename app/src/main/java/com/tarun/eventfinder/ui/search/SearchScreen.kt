package com.tarun.eventfinder.ui.search

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.tarun.eventfinder.data.model.FavoriteItem
import com.tarun.eventfinder.data.repository.FavoritesRepository
import com.tarun.eventfinder.ui.components.PoweredByTicketmaster
import com.tarun.eventfinder.ui.search.components.CategoryTabsRow
import com.tarun.eventfinder.utils.LocationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val DEFAULT_FALLBACK_LATLONG = "34.0522,-118.2437"

@Composable
fun DistanceField(
    distance: Int,
    onDistanceChange: (Int) -> Unit
) {
    var text by remember(distance) { mutableStateOf(distance.toString()) }
    var isError by remember { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.clickable {
                        val newDistance = (distance - 1).coerceAtLeast(1)
                        onDistanceChange(newDistance)
                        isError = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Decrease distance",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier.clickable {
                        val newDistance = (distance + 1).coerceAtMost(100)
                        onDistanceChange(newDistance)
                        isError = false
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Increase distance",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            TextField(
                value = text,
                onValueChange = { newValue ->
                    val digitsOnly = newValue.filter { it.isDigit() }
                    text = digitsOnly
                    val numeric = digitsOnly.toIntOrNull()
                    if (numeric != null && numeric > 0) {
                        onDistanceChange(numeric)
                        isError = false
                    } else if (digitsOnly.isNotEmpty()) {
                        // User typed 0 or invalid number
                        isError = true
                    }
                },
                modifier = Modifier
                    .widthIn(min = 40.dp, max = 60.dp)
                    .height(48.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium,
                isError = isError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    errorContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    errorTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            Text(
                text = "mi",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Error message
        if (isError) {
            Text(
                text = "Distance must be greater than 0",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelector(
    useCurrentLocation: Boolean,
    manualLocation: String,
    onModeChange: (Boolean) -> Unit,
    onManualLocationChange: (String) -> Unit,
    distance: Int,
    onDistanceChange: (Int) -> Unit,
    locationError: String?,
    viewModel: SearchViewModel? = null,
    onShowSuggestionsChange: (Boolean) -> Unit = {}
) {
    // Local state for manual location text
    var locationText by rememberSaveable { mutableStateOf(manualLocation) }

    // Keep local text in sync if filters change externally
    LaunchedEffect(manualLocation) {
        if (manualLocation != locationText) {
            locationText = manualLocation
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
            if (useCurrentLocation && manualLocation.isBlank()) {
                // Show "Current Location" as non-editable text with dropdown
                val interactionSource = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            // Switch to manual location mode when clicked
                            onModeChange(false)
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Location",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Change location",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                // Manual location input
                TextField(
                    value = locationText,
                    onValueChange = { value ->
                        locationText = value
                        onManualLocationChange(value)
                        onModeChange(value.isBlank())

                        // Load suggestions from Google Places API via ViewModel
                        if (viewModel != null && value.trim().length >= 2) {
                            viewModel.loadLocationSuggestions(value)
                            onShowSuggestionsChange(true)
                        } else if (viewModel != null) {
                            viewModel.clearLocationSuggestions()
                            onShowSuggestionsChange(false)
                        } else {
                            onShowSuggestionsChange(value.trim().length >= 2)
                        }
                    },
                    placeholder = { Text("Enter location") },
                    singleLine = true,
                    isError = locationError != null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    supportingText = if (locationError != null) {
                        {
                            Text(
                                text = locationError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    } else null,
                    trailingIcon = {
                        // When in manual mode, show an up-arrow to switch back to current location
                        IconButton(onClick = {
                            onShowSuggestionsChange(false)
                            locationText = ""
                            onManualLocationChange("")
                            onModeChange(true)
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowDropUp,
                                contentDescription = "Use current location",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            DistanceField(
                distance = distance,
                onDistanceChange = onDistanceChange
            )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController, vm: SearchViewModel = viewModel()) {
    val context = LocalContext.current
    val filters by vm.filters.collectAsState()
    val suggestions by vm.suggestions.collectAsState()
    val suggestLoading by vm.suggestLoading.collectAsState()
    val uiState by vm.uiState.collectAsState()
    val hasSearchedInSession by vm.hasSearchedInSession.collectAsState()
    val favoritesRepo = remember { FavoritesRepository.getInstance() }
    val favorites by favoritesRepo.favorites.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        favoritesRepo.loadFavorites()
    }
    val headerColor = MaterialTheme.colorScheme.primaryContainer
    val isDarkMode = isSystemInDarkTheme()
    val headerTextColor = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onPrimaryContainer

    var showKeywordError by rememberSaveable { mutableStateOf(false) }
    var locationError by rememberSaveable { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var suggestionJob by remember { mutableStateOf<Job?>(null) }
    var pendingSearchAfterPermission by remember { mutableStateOf(false) }
    var keywordText by rememberSaveable { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }
    var showLocationSuggestions by remember { mutableStateOf(false) }  // Location suggestions visibility
    val minSuggestLength = 1

    LaunchedEffect(filters.keyword) {
        // Sync local text if filters changed externally (e.g., navigation back)
        if (filters.keyword != keywordText) keywordText = filters.keyword
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    suspend fun performSearch(currentFilters: SearchFilters) {
        showKeywordError = false
        locationError = null

        if (currentFilters.keyword.isBlank()) {
            showKeywordError = true
            return
        }

        isSearching = true
        focusManager.clearFocus()
        vm.clearSuggestions()

        try {
            val latlong = if (currentFilters.useCurrentLocation && currentFilters.manualLocation.isBlank()) {
                val detected = LocationHelper.getCurrentLatLongFast(context)
                if (detected == null) {
                    snackbarHostState.showSnackbar(
                        "Unable to determine current location. Check that location services are enabled. Using Los Angeles as fallback."
                    )
                    DEFAULT_FALLBACK_LATLONG
                } else {
                    detected
                }
            } else {
                val raw = currentFilters.manualLocation.trim()
                if (raw.isBlank()) {
                    locationError = "Location is required"
                    DEFAULT_FALLBACK_LATLONG
                } else if (LocationHelper.isLatLongFormat(raw)) {
                    raw
                } else {
                    val resolved = LocationHelper.geocodeLocation(context, raw)
                    if (resolved == null) {
                        // Fall back even when Geocoder is present but returns no match
                        snackbarHostState.showSnackbar(
                            "Couldn’t resolve location. Using Los Angeles as a fallback."
                        )
                        DEFAULT_FALLBACK_LATLONG
                    } else {
                        resolved
                    }
                }
            }

            val keyword = currentFilters.keyword.trim()
            vm.updateKeyword(keyword)
            vm.search(keyword, currentFilters.distance, latlong)
        } finally {
            isSearching = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        hasLocationPermission = granted
        if (granted && pendingSearchAfterPermission) {
            scope.launch { performSearch(filters) }
        } else if (!granted) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Location permission denied. Select \"Other Location\" instead."
                )
            }
            vm.updateUseCurrentLocation(false)
        }
        pendingSearchAfterPermission = false
    }

    LaunchedEffect(filters.useCurrentLocation) {
        if (filters.useCurrentLocation) locationError = null
    }

    @Suppress("UNUSED_PARAMETER")
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Custom header that extends to top edge
                Surface(
                    color = headerColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = headerTextColor
                            )
                        }

                        TextField(
                            value = keywordText,
                            onValueChange = { newText ->
                                keywordText = newText
                                if (showKeywordError) showKeywordError = false
                                suggestionJob?.cancel()
                                if (newText.isBlank()) {
                                    // Hide dropdown when field is empty
                                    showSuggestions = false
                                    vm.clearSuggestions()
                                } else if (newText.length < minSuggestLength) {
                                    showSuggestions = false
                                    vm.clearSuggestions()
                                } else {
                                    suggestionJob = scope.launch {
                                        delay(250)
                                        vm.suggest(newText)
                                        showSuggestions = true
                                    }
                                }
                            },
                            placeholder = { Text("Search events…") },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { focusState ->
                                    // Only show dropdown if field has text and user has searched before
                                    if (focusState.isFocused && hasSearchedInSession && keywordText.length >= minSuggestLength) {
                                        vm.showMatchingRecentSearches(keywordText)
                                        showSuggestions = true
                                        suggestionJob?.cancel()
                                        suggestionJob = scope.launch {
                                            delay(100)
                                            vm.suggest(keywordText)
                                        }
                                    }
                                },
                            singleLine = true,
                            isError = showKeywordError,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                                onSearch = {
                                    showSuggestions = false
                                    focusManager.clearFocus()
                                    val trimmed = keywordText.trim()
                                    if (trimmed.isBlank()) {
                                        showKeywordError = true
                                        return@KeyboardActions
                                    }
                                    vm.updateKeyword(trimmed)
                                    if (filters.useCurrentLocation && !hasLocationPermission) {
                                        pendingSearchAfterPermission = true
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    } else {
                                        scope.launch { performSearch(filters.copy(keyword = trimmed)) }
                                    }
                                }
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                errorContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                errorIndicatorColor = Color.Transparent,
                                focusedTextColor = headerTextColor,
                                unfocusedTextColor = headerTextColor,
                                errorTextColor = headerTextColor,
                                focusedPlaceholderColor = headerTextColor.copy(alpha = 0.6f),
                                unfocusedPlaceholderColor = headerTextColor.copy(alpha = 0.6f)
                            )
                        )

                        IconButton(
                            onClick = {
                                val trimmed = keywordText.trim()
                                if (trimmed.isBlank()) {
                                    showKeywordError = true
                                    return@IconButton
                                }
                                vm.updateKeyword(trimmed)
                                showSuggestions = false
                                vm.clearSuggestions()
                                if (filters.useCurrentLocation && !hasLocationPermission) {
                                    pendingSearchAfterPermission = true
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                    return@IconButton
                                }
                                scope.launch { performSearch(filters.copy(keyword = trimmed)) }
                            },
                            enabled = !isSearching
                        ) {
                            if (isSearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = headerTextColor
                                )
                            } else {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = headerTextColor
                                )
                            }
                        }
                    }
                }

        Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(color = headerColor) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Show keyword error message at the top of header if present
                    if (showKeywordError) {
                        Text(
                            text = "Keyword is required",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    }
                    
                    LocationSelector(
                        useCurrentLocation = filters.useCurrentLocation,
                        manualLocation = filters.manualLocation,
                        onModeChange = vm::updateUseCurrentLocation,
                        onManualLocationChange = {
                            vm.updateManualLocation(it)
                            locationError = null
                        },
                        distance = filters.distance,
                        onDistanceChange = { vm.updateDistance(it) },
                                locationError = locationError,
                                viewModel = vm,
                                onShowSuggestionsChange = { show -> showLocationSuggestions = show }
                    )

                    CategoryTabsRow(
                        selectedCategory = filters.selectedCategory,
                        onCategorySelected = vm::selectCategory
                    )
                }
            }

                    // Location suggestions dropdown (overlay)
                    val locationSuggestions by vm.locationSuggestions.collectAsState()
                    val locationSuggestLoading by vm.locationSuggestLoading.collectAsState()

                    if (showLocationSuggestions) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 72.dp, end = 16.dp)
                                .align(Alignment.TopStart),
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 8.dp,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                                    .heightIn(max = 300.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showLocationSuggestions = false
                                            vm.updateManualLocation("")
                                            vm.updateUseCurrentLocation(true)
                                            locationError = null
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                        Text(
                                        "Current Location",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                if (locationSuggestLoading) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                        )
                        Text(
                                            "Searching…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                locationSuggestions.forEach { suggestion ->
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                                            .clickable {
                                                vm.updateManualLocation(suggestion)
                                                showLocationSuggestions = false
                                                vm.clearLocationSuggestions()
                                                locationError = null
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (showSuggestions && (suggestions.isNotEmpty() || suggestLoading)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 8.dp, end = 16.dp)
                                .align(Alignment.TopStart),
                            shape = RoundedCornerShape(12.dp),
                            shadowElevation = 8.dp,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
                                    .heightIn(max = 300.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                if (suggestLoading) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                    Text(
                                            "Searching…",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                        } else {
                                    suggestions.forEach { suggestion ->
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    keywordText = suggestion
                                                    vm.updateKeyword(suggestion)
                                                    showSuggestions = false
                                                    vm.clearSuggestions()
                                                    focusManager.clearFocus()
                                                    scope.launch {
                                                        performSearch(filters.copy(keyword = suggestion))
                                                    }
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Search results section stays unchanged below header
                when (val state = uiState) {
                is SearchUiState.Idle -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.large
                        ) {
                            Text(
                                text = "No events found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        PoweredByTicketmaster(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
                is SearchUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                        CircularProgressIndicator()
                    }
                }
                is SearchUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.large
                    ) {
                        Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        PoweredByTicketmaster(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
                is SearchUiState.Success -> {
                    val filtered = state.events.filter { filters.selectedCategory.matches(it.segment) }
                    
                    if (filtered.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.large
                            ) {
                                Text(
                                    text = "No events found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            PoweredByTicketmaster(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    } else {
                        // Sort by category priority (known categories first, Unknown last), then by date
                        val sortedEvents = filtered.sortedWith(compareBy(
                            { event ->
                                val category = EventCategory.fromSegment(event.segment)
                                if (category == EventCategory.Unknown) 1 else 0
                            },
                            { event ->
                                try {
                                    val dateStr = event.date
                                    if (dateStr == "Date TBA" || dateStr == "Unknown Date" || dateStr.isBlank()) {
                                        Long.MAX_VALUE // Put events without dates at the end within their group
                                    } else {
                                        val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy")
                                        -LocalDate.parse(dateStr, formatter).toEpochDay() // Negative for descending
                                    }
                                } catch (_: Exception) {
                                    Long.MAX_VALUE // Put unparseable dates at the end
                                }
                            }
                        ))
                        
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(sortedEvents, key = { it.id }) { event ->
                                val isFavorite = favorites.any { it.eventId == event.id }
                                val category = EventCategory.fromSegment(event.segment)
                                
                                EventSummaryCard(
                                    event = event,
                                    category = category,
                                    isFavorite = isFavorite,
                                    onFavoriteClick = {
                                        scope.launch {
                                            if (isFavorite) {
                                                favoritesRepo.removeFavorite(event.id)
                                                snackbarHostState.showSnackbar("${event.name} removed from favorites")
                                            } else {
                                                val combinedDateTime = buildString {
                                                    append(if (event.date.isBlank()) "Date TBA" else event.date)
                                                    if (event.time.isNotBlank()) {
                                                        append(", ")
                                                        append(event.time)
                                                    }
                                                }
                                                val item = FavoriteItem(
                                                    eventId = event.id,
                                                    name = event.name,
                                                    date = combinedDateTime,
                                                    venue = event.venue,
                                                    image = event.imageUrl,
                                                    segment = event.segment,
                                                    addedAt = System.currentTimeMillis()
                                                )
                                                favoritesRepo.addFavorite(item)
                                            }
                                        }
                                    },
                                    onClick = {
                                        navController.navigate("details/${event.id}")
                                    }
                                )
                            }
                            
                            item {
            PoweredByTicketmaster(
                modifier = Modifier
                    .fillMaxWidth()
                                        .padding(vertical = 8.dp)
            )
                        }
                    }
                }
            }
        }
    }
        }
    }
    }
}
}
