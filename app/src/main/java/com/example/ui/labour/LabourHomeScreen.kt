package com.example.ui.labour

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Announcement
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.LocalizedStrings
import com.example.data.NotificationItem
import com.example.data.SchemeItem
import com.example.data.UserProfile
import com.example.ui.components.SchemeStatusBadge
import com.example.ui.components.paletteFor
import com.example.ui.theme.LabourBg
import com.example.ui.theme.LabourSurfaceHigh

/** Screen 16 — Labour Home (Shramik Shield — Matte Black & Silver Theme) */
@Composable
fun LabourHomeScreen(
    profile: UserProfile?,
    language: AppLanguage,
    schemes: List<SchemeItem>,
    notifications: List<NotificationItem>,
    onExploreSchemes: () -> Unit,
    onOpenScheme: (SchemeItem) -> Unit
) {
    val palette = paletteFor(CategoryKey.LABOUR)
    val workerName = profile?.fullName?.ifBlank { "Worker" } ?: "Worker"
    val districtLine = listOfNotNull(
        profile?.district?.takeIf { it.isNotBlank() },
        profile?.state?.takeIf { it.isNotBlank() }
    ).joinToString(", ").ifBlank { "India" }

    val eshramScheme = schemes.firstOrNull { it.seedId == "eshram" } ?: schemes.firstOrNull()
    val pmsymScheme = schemes.firstOrNull { it.seedId == "pmsym" }
    val esicScheme = schemes.firstOrNull { it.seedId == "esic" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("labour_home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // High-Contrast Shramik Shield Identity Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Shramik Shield",
                                tint = palette.accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LabourBg,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "e-SHRAM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "${schemes.size} ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = LocalizedStrings.welcomeBack(language),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.muted
                        )
                        Text(
                            text = workerName,
                            style = MaterialTheme.typography.headlineLarge,
                            color = palette.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = districtLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.muted
                        )
                    }

                    HorizontalDivider(color = palette.accent.copy(alpha = 0.18f))

                    Button(
                        onClick = onExploreSchemes,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("labour_explore_schemes_cta")
                    ) {
                        Text("View All Welfare Schemes", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.size(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Featured: e-SHRAM National Portal
        if (eshramScheme != null) {
            item {
                Surface(
                    onClick = { onOpenScheme(eshramScheme) },
                    shape = RoundedCornerShape(12.dp),
                    color = LabourSurfaceHigh,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().testTag("labour_featured_eshram_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Text("FEATURED PORTAL", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                            }
                            SchemeStatusBadge(eshramScheme.status)
                        }
                        Text(eshramScheme.title, style = MaterialTheme.typography.titleLarge, color = palette.onSurface)
                        Text(eshramScheme.description, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                        HorizontalDivider(color = palette.accent.copy(alpha = 0.16f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(eshramScheme.sourceDomain, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                            Text("Check Eligibility →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                        }
                    }
                }
            }
        }

        // Dual Industrial Welfare Tracks: Worker Insurance & PM-SYM Pension
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WELFARE & PROTECTION TRACKS",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.muted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { esicScheme?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f).testTag("labour_track_insurance")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(LabourSurfaceHigh, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.HealthAndSafety, contentDescription = "Worker Insurance", tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Text("Worker Insurance", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("ESIC cashless health cover", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }

                    Surface(
                        onClick = { pmsymScheme?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f).testTag("labour_track_pension")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(LabourSurfaceHigh, RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Savings, contentDescription = "PM-SYM Pension", tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Text("PM-SYM Pension", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("Old-age security after age 60", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }
                }
            }
        }

        // Labour Alerts & Notices
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "OFFICIAL WORKER BULLETINS",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.muted
                )
                notifications.forEach { notif ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.18f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.Announcement, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
