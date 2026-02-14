package com.tarun.eventfinder.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.tarun.eventfinder.domain.model.EventSummary
import com.tarun.eventfinder.ui.components.CategoryBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventSummaryCard(
    event: EventSummary,
    category: EventCategory,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    val isDarkMode = isSystemInDarkTheme()
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(event.imageUrl)
                            .placeholder(com.tarun.eventfinder.R.drawable.placeholder_rect)
                            .error(com.tarun.eventfinder.R.drawable.error_rect)
                            .memoryCacheKey(event.imageUrl)
                            .diskCacheKey(event.imageUrl)
                            .crossfade(200)
                            .build(),
                        contentScale = ContentScale.Crop
                    ),
                    contentDescription = event.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )

                CategoryBadge(
                    category = category,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    val dateLabel = if (event.date.isBlank()) "Date TBA" else event.date
                    val timeLabel = event.time.takeIf { it.isNotBlank() }
                    val dateTimeText = timeLabel?.let { "$dateLabel, $it" } ?: dateLabel
                    Text(
                        text = dateTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                color = if (isDarkMode) Color(0xFF2C2C2C) else Color(0xFFE8E8E8),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = event.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDarkMode) Color.White else Color.Black,
                            modifier = Modifier.basicMarquee()
                        )
                        Text(
                            text = event.venue,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDarkMode) Color(0xFFB0B0B0) else Color(0xFF666666),
                            modifier = Modifier.basicMarquee()
                        )
                    }
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isFavorite) "Remove Favorite" else "Add Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else (if (isDarkMode) Color.White else Color.Black)
                        )
                    }
                }
            }
        }
    }
}

