package com.example.ui.farmer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WaterDrop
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
import com.example.ui.theme.FarmerBg
import com.example.ui.theme.FarmerSurfaceHigh

/** Screen 4 — Farmer Home (Green Zone) */
@Composable
fun FarmerHomeScreen(
    profile: UserProfile?,
    language: AppLanguage,
    schemes: List<SchemeItem>,
    notifications: List<NotificationItem>,
    onExploreSchemes: () -> Unit,
    onOpenScheme: (SchemeItem) -> Unit
) {
    val palette = paletteFor(CategoryKey.FARMER)
    val farmerName = profile?.fullName?.ifBlank { "Farmer" } ?: "Farmer"
    val districtLine = listOfNotNull(
        profile?.district?.takeIf { it.isNotBlank() },
        profile?.state?.takeIf { it.isNotBlank() }
    ).joinToString(", ").ifBlank { "India" }
    val featured = schemes.firstOrNull { it.seedId == "pmkisan" } ?: schemes.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("farmer_home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Hero Card with green horizon gradient
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(FarmerSurfaceHigh, palette.accent.copy(alpha = 0.20f), palette.surface)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = LocalizedStrings.welcomeBack(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent
                                )
                                Text(
                                    text = farmerName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.onSurface
                                )
                                Text(
                                    text = districtLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = FarmerBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "Active Profile",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.accent.copy(alpha = 0.16f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Matched Schemes",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.muted
                            )
                            Text(
                                text = "${schemes.size} Verified",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.onSurface
                            )
                        }
                        Button(
                            onClick = onExploreSchemes,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("farmer_explore_schemes_cta")
                        ) {
                            Text("Explore Schemes", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Crop Subsidy Highlights
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Crop Subsidy Highlights",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onBg
                    )
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        modifier = Modifier
                            .clickable(onClick = onExploreSchemes)
                            .padding(4.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = {
                            schemes.firstOrNull { it.subCategory == "Irrigation" }?.let(onOpenScheme)
                                ?: onExploreSchemes()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = "Drip Irrigation",
                                tint = palette.accent,
                                modifier = Modifier.size(26.dp)
                            )
                            Text("Drip Irrigation", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("PMKSY Per Drop More Crop", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                        }
                    }

                    Surface(
                        onClick = {
                            schemes.firstOrNull { it.subCategory == "Insurance" }?.let(onOpenScheme)
                                ?: onExploreSchemes()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Crop Insurance",
                                tint = palette.accent,
                                modifier = Modifier.size(26.dp)
                            )
                            Text("Crop Insurance", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("PM Fasal Bima Yojana", style = MaterialTheme.typography.labelMedium, color = palette.muted)
                        }
                    }
                }
            }
        }

        // Recommended Agriculture Scheme
        if (featured != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Recommended For You",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onBg
                    )
                    Surface(
                        onClick = { onOpenScheme(featured) },
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.34f)),
                        modifier = Modifier.fillMaxWidth().testTag("farmer_featured_scheme_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(featured.title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                                    Text(featured.department, style = MaterialTheme.typography.labelMedium, color = palette.muted)
                                }
                                SchemeStatusBadge(featured.status)
                            }
                            Text(featured.description, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                            HorizontalDivider(color = palette.accent.copy(alpha = 0.16f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(featured.sourceDomain, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                                Text("Check Details →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                            }
                        }
                    }
                }
            }
        }

        // Latest Farming Updates & Recently Added
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Latest Farming Updates",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.onBg
                )
                notifications.forEachIndexed { idx, notif ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (idx == 0) Icons.Rounded.Campaign else Icons.Rounded.NewReleases,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                            }
                        }
                    }
                }
            }
        }

        // Recently Added row
        item {
            val recent = schemes.lastOrNull()
            if (recent != null) {
                Surface(
                    onClick = { onOpenScheme(recent) },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceHigh,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Agriculture, contentDescription = null, tint = palette.accent, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Recently Verified • ${recent.subCategory}", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                            Text(recent.title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                        }
                        Text("Open →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
