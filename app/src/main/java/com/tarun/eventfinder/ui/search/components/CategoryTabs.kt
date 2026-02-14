package com.tarun.eventfinder.ui.search.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tarun.eventfinder.ui.search.EventCategory

@Composable
fun CategoryTabsRow(
    selectedCategory: EventCategory,
    onCategorySelected: (EventCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = EventCategory.tabs
    val selectedIndex = tabs.indexOf(selectedCategory).coerceAtLeast(0)
    val containerColor = MaterialTheme.colorScheme.primaryContainer

    val selectedTabColor = MaterialTheme.colorScheme.onPrimaryContainer
    val unselectedTabColor = MaterialTheme.colorScheme.onSurfaceVariant
    
    ScrollableTabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = selectedTabColor,
        edgePadding = 12.dp,
        divider = {} // Remove the divider line
    ) {
        tabs.forEachIndexed { index, category ->
            Tab(
                selected = index == selectedIndex,
                onClick = { onCategorySelected(category) },
                selectedContentColor = selectedTabColor,
                unselectedContentColor = unselectedTabColor,
                text = { Text(category.label) }
            )
        }
    }
}
