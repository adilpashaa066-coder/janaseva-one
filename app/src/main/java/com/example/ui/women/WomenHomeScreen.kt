package com.example.ui.women

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.LocalizedStrings
import com.example.data.NotificationItem
import com.example.data.SchemeItem
import com.example.data.UserProfile
import com.example.ui.components.SchemeStatusBadge
import com.example.ui.components.paletteFor
import com.example.ui.theme.WomenSurfaceHigh

/** Screen 8 — Women Home (Shakti Magenta Zone) */
@Composable
fun WomenHomeScreen(
    profile: UserProfile?,
    language: AppLanguage,
    schemes: List<SchemeItem>,
    notifications: List<NotificationItem>,
    onExploreSchemes: () -> Unit,
    onOpenScheme: (SchemeItem) -> Unit
) {
    val palette = paletteFor(CategoryKey.WOMEN)
    val userName = profile?.fullName?.ifBlank { "Member" } ?: "Member"
    val featured = schemes.firstOrNull { it.seedId == "nrlm" } ?: schemes.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("women_home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Personal Welcome Hero
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(WomenSurfaceHigh, palette.accent.copy(alpha = 0.24f), palette.surface)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(LocalizedStrings.welcomeBack(language), style = MaterialTheme.typography.labelMedium, color = palette.accent)
                                Text(userName, style = MaterialTheme.typography.headlineMedium, color = palette.onSurface)
                            }
                            Surface(shape = CircleShape, color = palette.accent) {
                                Text(
                                    text = "SHG Member",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.onAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.accent.copy(alpha = 0.2f))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Women & SHG Schemes", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                            Text("${schemes.size} Verified", style = MaterialTheme.typography.headlineMedium, color = palette.onSurface)
                        }
                        Button(
                            onClick = onExploreSchemes,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                            modifier = Modifier.testTag("women_explore_benefits_cta")
                        ) {
                            Text("Explore Benefits", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Empowerment Tracks
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Empowerment Tracks", style = MaterialTheme.typography.titleMedium, color = palette.onBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        onClick = { schemes.firstOrNull { it.subCategory == "SHG" }?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(palette.surfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = "SHG Support", tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Text("SHG Support", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("DAY-NRLM & Lakhpati Didi", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                        }
                    }

                    Surface(
                        onClick = { schemes.firstOrNull { it.subCategory == "Skills" }?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.30f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(palette.surfaceHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = "Skill & Startup", tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Text("Skill & Startup", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("Stand-Up India & Mahila Coir", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                        }
                    }
                }
            }
        }

        // Recommended Benefit
        if (featured != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recommended Benefit", style = MaterialTheme.typography.titleMedium, color = palette.onBg)
                    Surface(
                        onClick = { onOpenScheme(featured) },
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.36f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(featured.title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                                    Text(featured.department, style = MaterialTheme.typography.labelMedium, color = palette.muted)
                                }
                                SchemeStatusBadge(featured.status)
                            }
                            Text(featured.description, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                            HorizontalDivider(color = palette.accent.copy(alpha = 0.2f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(featured.sourceDomain, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                                Text("View Scheme →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                            }
                        }
                    }
                }
            }
        }

        // SHG & Entrepreneurship Announcements
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("SHG & Skill Updates", style = MaterialTheme.typography.titleMedium, color = palette.onBg)
                notifications.forEach { notif ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Campaign, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                            }
                        }
                    }
                }
            }
        }
    }
}
