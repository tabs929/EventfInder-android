package com.tarun.eventfinder.ui.search

import com.tarun.eventfinder.domain.model.EventSummary

sealed class SearchUiState {
    data object Idle : SearchUiState()
    data object Loading : SearchUiState()
    data class Success(val events: List<EventSummary>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}
