package com.example.ui.women

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CategoryKey
import com.example.data.SavedScheme
import com.example.data.SchemeItem
import com.example.ui.components.SchemeStatusBadge
import com.example.ui.components.paletteFor

/** Screen 9 — Women Schemes (Shakti Magenta Zone) */
@Composable
fun WomenSchemesScreen(
    schemes: List<SchemeItem>,
    savedSchemes: List<SavedScheme>,
    onOpenScheme: (SchemeItem) -> Unit,
    onToggleSave: (SchemeItem) -> Unit
) {
    val palette = paletteFor(CategoryKey.WOMEN)
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "SHG", "Entrepreneurship", "Skills", "Livelihood")

    val filtered = remember(schemes, query, selectedFilter) {
        schemes.filter { s ->
            val matchCat = selectedFilter == "All" || s.subCategory.equals(selectedFilter, ignoreCase = true)
            val q = query.trim()
            val matchText = q.isEmpty() || s.title.contains(q, true) || s.description.contains(q, true) || s.department.contains(q, true)
            matchCat && matchText
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("women_schemes_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Women & SHG Schemes", style = MaterialTheme.typography.headlineLarge, color = palette.onBg)
                Text("Self-help group assistance, entrepreneurship credit, skill training & livelihoods.", style = MaterialTheme.typography.bodyMedium, color = palette.muted)
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search NRLM, Stand-Up India, coir...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = palette.accent) },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.accent.copy(alpha = 0.3f),
                    focusedTextColor = palette.onSurface,
                    unfocusedTextColor = palette.onSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("women_schemes_search")
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    val active = f == selectedFilter
                    Surface(
                        onClick = { selectedFilter = f },
                        shape = CircleShape,
                        color = if (active) palette.accent else palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = if (active) 1f else 0.32f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(f, style = MaterialTheme.typography.labelMedium, color = if (active) palette.onAccent else palette.onSurface, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = palette.surface, modifier = Modifier.fillMaxWidth()) {
                    Text("No matching schemes found.", style = MaterialTheme.typography.bodyMedium, color = palette.muted, modifier = Modifier.padding(20.dp))
                }
            }
        } else {
            items(filtered, key = { it.stableId }) { scheme ->
                val isSaved = savedSchemes.any { it.schemeId == scheme.stableId }
                Surface(
                    onClick = { onOpenScheme(scheme) },
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(scheme.subCategory.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
                                SchemeStatusBadge(scheme.status)
                            }
                            IconButton(onClick = { onToggleSave(scheme) }) {
                                Icon(if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = "Save scheme", tint = palette.accent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(scheme.title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                        Text(scheme.description, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                        HorizontalDivider(color = palette.accent.copy(alpha = 0.16f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(scheme.sourceDomain, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                            Text("View Details →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                        }
                    }
                }
            }
        }
    }
}
