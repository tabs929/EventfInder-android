package com.tarun.eventfinder.ui.search

/**
 * Captures the Search form configuration so Search and Results screens stay in sync.
 */
data class SearchFilters(
    val keyword: String = "",
    val distance: Int = DEFAULT_DISTANCE,
    val useCurrentLocation: Boolean = true,
    val manualLocation: String = "",
    val selectedCategory: EventCategory = EventCategory.All
) {
    companion object {
        const val DEFAULT_DISTANCE = 10
    }
}
