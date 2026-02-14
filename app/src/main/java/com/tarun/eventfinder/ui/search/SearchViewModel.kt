package com.tarun.eventfinder.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tarun.eventfinder.data.model.TmEvent
import com.tarun.eventfinder.data.repository.SearchRepository
import com.tarun.eventfinder.data.repository.LocationRepository
import com.tarun.eventfinder.domain.model.EventSummary
import com.tarun.eventfinder.domain.model.toEventSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: SearchRepository = SearchRepository(),
    private val locationRepository: LocationRepository = LocationRepository.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState
    
    private val _searchKeyword = MutableStateFlow("")
    val searchKeyword: StateFlow<String> = _searchKeyword

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions

    private val _suggestLoading = MutableStateFlow(false)
    val suggestLoading: StateFlow<Boolean> = _suggestLoading

    private val _locationSuggestions = MutableStateFlow<List<String>>(emptyList())
    val locationSuggestions: StateFlow<List<String>> = _locationSuggestions

    private val _locationSuggestLoading = MutableStateFlow(false)
    val locationSuggestLoading: StateFlow<Boolean> = _locationSuggestLoading

    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    private val _hasSearchedInSession = MutableStateFlow(false)
    val hasSearchedInSession: StateFlow<Boolean> = _hasSearchedInSession.asStateFlow()

    private var lastKeyword: String? = null
    private var lastRadius: String? = null
    private var lastLatlong: String? = null

    private val recentSearches = mutableListOf<String>()


    fun search(keyword: String, radiusMiles: Int, latlong: String) {
        val sanitizedDistance = radiusMiles.coerceAtLeast(1)
        _searchKeyword.value = keyword
        _uiState.value = SearchUiState.Loading
        lastKeyword = keyword
        lastRadius = sanitizedDistance.toString()
        lastLatlong = latlong
        
        recentSearches.remove(keyword)
        recentSearches.add(0, keyword)
        if (recentSearches.size > 10) {
            recentSearches.removeAt(recentSearches.size - 1)
        }

        _hasSearchedInSession.value = true

        _filters.update {
            it.copy(
                keyword = keyword,
                distance = sanitizedDistance
            )
        }

        viewModelScope.launch {
            try {
                val response = repository.searchEvents(
                    keyword = keyword,
                    radius = sanitizedDistance.toString(),
                    latlong = latlong
                )

                val events: List<TmEvent> = response.embedded?.events ?: emptyList()
                val summaries: List<EventSummary> = events.map { it.toEventSummary() }
                _uiState.value = SearchUiState.Success(summaries)
            } catch (e: Exception) {
                _uiState.value = SearchUiState.Error(
                    e.localizedMessage ?: "Unknown error"
                )
            }
        }
    }

    fun retry() {
        val k = lastKeyword
        val r = lastRadius
        val l = lastLatlong
        if (!k.isNullOrBlank() && !r.isNullOrBlank() && !l.isNullOrBlank()) {
            search(k, r.toIntOrNull() ?: SearchFilters.DEFAULT_DISTANCE, l)
        }
    }

    fun clearSuggestions() {
        _suggestions.value = emptyList()
        _suggestLoading.value = false
    }

    fun hasRecentSearches(): Boolean {
        return recentSearches.isNotEmpty()
    }

    fun showRecentSearches() {
        // Show recent searches when the field is focused but empty
        _suggestions.value = recentSearches.take(10)
        _suggestLoading.value = false
    }

    fun showMatchingRecentSearches(keyword: String) {
        // Show matching recent searches instantly (synchronous, no API call)
        val matching = recentSearches.filter {
            it.contains(keyword, ignoreCase = true)
        }.sortedWith(compareBy(
            { !it.startsWith(keyword, ignoreCase = true) },
            { !it.split(" ").any { word -> word.startsWith(keyword, ignoreCase = true) } },
            { it.length }
        )).take(10)

        _suggestions.value = if (matching.isEmpty() && recentSearches.isNotEmpty()) {
            recentSearches.take(10)
        } else {
            matching
        }
        _suggestLoading.value = false
    }

    fun suggest(keyword: String) {
        if (keyword.isBlank()) {
            clearSuggestions()
            return
        }
        viewModelScope.launch {
            try {
                _suggestLoading.value = true
                val res = repository.getAutoComplete(keyword)
                val names = buildList {
                    res.embedded?.events?.forEach { it.name?.let { n -> add(n) } }
                    res.embedded?.attractions?.forEach { it.name?.let { n -> add(n) } }
                    res.embedded?.venues?.forEach { it.name?.let { n -> add(n) } }
                }
                
                val matchingRecent = recentSearches.filter {
                    it.contains(keyword, ignoreCase = true) 
                }
                val apiSuggestions = names.distinct()
                
                val combined = (matchingRecent + apiSuggestions).distinct()
                
                val sorted = combined.sortedWith(compareBy(
                    { !it.startsWith(keyword, ignoreCase = true) },
                    { !it.split(" ").any { word -> word.startsWith(keyword, ignoreCase = true) } },
                    { it.length }
                ))
                
                _suggestions.value = sorted.take(10)
            } catch (_: Exception) {
                _suggestions.value = emptyList()
            } finally {
                _suggestLoading.value = false
            }
        }
    }

    fun updateKeyword(value: String) {
        _filters.update { it.copy(keyword = value) }
    }

    fun updateDistance(newDistance: Int) {
        _filters.update { it.copy(distance = newDistance.coerceAtLeast(1)) }
    }

    fun updateUseCurrentLocation(useCurrent: Boolean) {
        _filters.update { it.copy(useCurrentLocation = useCurrent) }
    }

    fun updateManualLocation(location: String) {
        _filters.update { it.copy(manualLocation = location) }
    }

    fun selectCategory(category: EventCategory) {
        _filters.update { it.copy(selectedCategory = category) }
    }

    /**
     * Load location suggestions from Google Places API
     * Falls back to simple suggestions if API fails
     */
    fun loadLocationSuggestions(query: String) {
        if (query.trim().length < 2) {
            _locationSuggestions.value = emptyList()
            return
        }

        viewModelScope.launch {
            try {
                _locationSuggestLoading.value = true
                val result = locationRepository.getLocationSuggestions(query)
                result.onSuccess { suggestions ->
                    _locationSuggestions.value = suggestions
                }.onFailure {
                    _locationSuggestions.value = emptyList()
                }
            } finally {
                _locationSuggestLoading.value = false
            }
        }
    }

    fun clearLocationSuggestions() {
        _locationSuggestions.value = emptyList()
        _locationSuggestLoading.value = false
    }
}
