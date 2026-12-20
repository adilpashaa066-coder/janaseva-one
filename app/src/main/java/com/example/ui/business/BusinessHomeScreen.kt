package com.example.ui.business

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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.RocketLaunch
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
import com.example.ui.theme.BusinessBg
import com.example.ui.theme.BusinessSurfaceHigh

/** Screen 12 — Business Home (MSME & Biz HUD — Electric Blue Theme) */
@Composable
fun BusinessHomeScreen(
    profile: UserProfile?,
    language: AppLanguage,
    schemes: List<SchemeItem>,
    notifications: List<NotificationItem>,
    onExploreSchemes: () -> Unit,
    onOpenScheme: (SchemeItem) -> Unit
) {
    val palette = paletteFor(CategoryKey.BUSINESS)
    val ownerName = profile?.fullName?.ifBlank { "Entrepreneur" } ?: "Entrepreneur"
    val regionLine = listOfNotNull(
        profile?.district?.takeIf { it.isNotBlank() },
        profile?.state?.takeIf { it.isNotBlank() }
    ).joinToString(", ").ifBlank { "Pan-India MSME Desk" }
    val udyamScheme = schemes.firstOrNull { it.seedId == "udyam" } ?: schemes.firstOrNull()
    val mudraScheme = schemes.firstOrNull { it.seedId == "mudra" }
    val pmegpScheme = schemes.firstOrNull { it.seedId == "pmegp" }
    val startupScheme = schemes.firstOrNull { it.seedId == "startup_seed" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("business_home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // HUD Telemetry Header Card
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.48f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(BusinessSurfaceHigh, palette.accent.copy(alpha = 0.14f), palette.surface)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BusinessBg,
                                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "UDYAM READY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "MSME PORTAL • VERIFIED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = LocalizedStrings.welcomeBack(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent
                                )
                                Text(
                                    text = ownerName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = regionLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.muted
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.accent.copy(alpha = 0.24f))

                    // 2-Column KPI / CTA Grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CREDIT & GRANTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.muted
                            )
                            Text(
                                text = "${schemes.size} Portals",
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.onSurface
                            )
                        }
                        Button(
                            onClick = onExploreSchemes,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("business_explore_schemes_cta")
                        ) {
                            Text("Browse Portals", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.size(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Priority Enterprise Tracks (PM MUDRA & PMEGP)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PRIORITY CREDIT TRACKS",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { mudraScheme?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f).testTag("business_highlight_mudra")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BusinessSurfaceHigh,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalance,
                                        contentDescription = "PM MUDRA",
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text("PM MUDRA", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("Micro-enterprise institutional credit", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }

                    Surface(
                        onClick = { pmegpScheme?.let(onOpenScheme) ?: onExploreSchemes() },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f).testTag("business_highlight_pmegp")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BusinessSurfaceHigh,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PrecisionManufacturing,
                                        contentDescription = "PMEGP Subsidy",
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text("PMEGP", style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("Credit-linked new unit subsidy", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                    }
                }
            }
        }

        // Featured: Udyam Registration & CGTMSE Readiness
        if (udyamScheme != null) {
            item {
                Surface(
                    onClick = { onOpenScheme(udyamScheme) },
                    shape = RoundedCornerShape(10.dp),
                    color = BusinessSurfaceHigh,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("business_featured_udyam_card")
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Badge, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                                Text("REGISTRATION & CGTMSE", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                            }
                            SchemeStatusBadge(udyamScheme.status)
                        }
                        Text(udyamScheme.title, style = MaterialTheme.typography.titleLarge, color = palette.onSurface)
                        Text(udyamScheme.description, style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                        HorizontalDivider(color = palette.accent.copy(alpha = 0.22f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(udyamScheme.sourceDomain, style = MaterialTheme.typography.labelSmall, color = palette.muted)
                            Text("OPEN GUIDE →", style = MaterialTheme.typography.labelMedium, color = palette.accent)
                        }
                    }
                }
            }
        }

        // Startup Announcement Strip
        if (startupScheme != null) {
            item {
                Surface(
                    onClick = { onOpenScheme(startupScheme) },
                    shape = RoundedCornerShape(10.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = palette.accent, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("STARTUP ANNOUNCEMENT", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                            Text(startupScheme.title, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text("DPIIT-recognised incubator cycles", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open", tint = palette.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // MSME Policy & Portal Updates
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MSME ADVISORY FEED",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.muted
                )
                notifications.forEach { notif ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(notif.title, style = MaterialTheme.typography.labelLarge, color = palette.onSurface)
                                Text(notif.body, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Zero-Fee Warning Strip
        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = BusinessBg,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.BusinessCenter, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Official government portals charge zero fee for Udyam registration. Verify URLs ending in .gov.in or .org.in.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted
                    )
                }
            }
        }
    }
}
