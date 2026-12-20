package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.CategoryTab
import com.example.data.LocalizedStrings
import com.example.ui.theme.BusinessAccent
import com.example.ui.theme.BusinessBg
import com.example.ui.theme.BusinessMuted
import com.example.ui.theme.BusinessSurface
import com.example.ui.theme.BusinessSurfaceHigh
import com.example.ui.theme.FarmerAccent
import com.example.ui.theme.FarmerBg
import com.example.ui.theme.FarmerMuted
import com.example.ui.theme.FarmerSurface
import com.example.ui.theme.FarmerSurfaceHigh
import com.example.ui.theme.LabourAccent
import com.example.ui.theme.LabourBg
import com.example.ui.theme.LabourMuted
import com.example.ui.theme.LabourSurface
import com.example.ui.theme.LabourSurfaceHigh
import com.example.ui.theme.OnBusinessAccent
import com.example.ui.theme.OnBusinessBg
import com.example.ui.theme.OnBusinessSurface
import com.example.ui.theme.OnFarmerAccent
import com.example.ui.theme.OnFarmerBg
import com.example.ui.theme.OnFarmerSurface
import com.example.ui.theme.OnLabourAccent
import com.example.ui.theme.OnLabourBg
import com.example.ui.theme.OnLabourSurface
import com.example.ui.theme.OnWomenAccent
import com.example.ui.theme.OnWomenBg
import com.example.ui.theme.OnWomenSurface
import com.example.ui.theme.WomenAccent
import com.example.ui.theme.WomenBg
import com.example.ui.theme.WomenMuted
import com.example.ui.theme.WomenSurface
import com.example.ui.theme.WomenSurfaceHigh

data class ZonePalette(
    val bg: Color,
    val onBg: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceHigh: Color,
    val accent: Color,
    val onAccent: Color,
    val muted: Color,
    val cardShape: Shape,
    val chipShape: Shape,
    val buttonShape: Shape,
    val navItemShape: Shape,
    val iconBoxShape: Shape
)

fun paletteFor(category: CategoryKey): ZonePalette = when (category) {
    CategoryKey.FARMER -> ZonePalette(
        bg = FarmerBg, onBg = OnFarmerBg,
        surface = FarmerSurface, onSurface = OnFarmerSurface,
        surfaceHigh = FarmerSurfaceHigh,
        accent = FarmerAccent, onAccent = OnFarmerAccent,
        muted = FarmerMuted,
        cardShape = RoundedCornerShape(16.dp),
        chipShape = CircleShape,
        buttonShape = RoundedCornerShape(12.dp),
        navItemShape = RoundedCornerShape(12.dp),
        iconBoxShape = RoundedCornerShape(12.dp)
    )
    CategoryKey.WOMEN -> ZonePalette(
        bg = WomenBg, onBg = OnWomenBg,
        surface = WomenSurface, onSurface = OnWomenSurface,
        surfaceHigh = WomenSurfaceHigh,
        accent = WomenAccent, onAccent = OnWomenAccent,
        muted = WomenMuted,
        cardShape = RoundedCornerShape(20.dp),
        chipShape = CircleShape,
        buttonShape = CircleShape,
        navItemShape = CircleShape,
        iconBoxShape = CircleShape
    )
    CategoryKey.BUSINESS -> ZonePalette(
        bg = BusinessBg, onBg = OnBusinessBg,
        surface = BusinessSurface, onSurface = OnBusinessSurface,
        surfaceHigh = BusinessSurfaceHigh,
        accent = BusinessAccent, onAccent = OnBusinessAccent,
        muted = BusinessMuted,
        cardShape = RoundedCornerShape(10.dp),
        chipShape = RoundedCornerShape(6.dp),
        buttonShape = RoundedCornerShape(8.dp),
        navItemShape = RoundedCornerShape(8.dp),
        iconBoxShape = RoundedCornerShape(6.dp)
    )
    CategoryKey.LABOUR -> ZonePalette(
        bg = LabourBg, onBg = OnLabourBg,
        surface = LabourSurface, onSurface = OnLabourSurface,
        surfaceHigh = LabourSurfaceHigh,
        accent = LabourAccent, onAccent = OnLabourAccent,
        muted = LabourMuted,
        cardShape = RoundedCornerShape(12.dp),
        chipShape = RoundedCornerShape(8.dp),
        buttonShape = RoundedCornerShape(10.dp),
        navItemShape = RoundedCornerShape(10.dp),
        iconBoxShape = RoundedCornerShape(10.dp)
    )
}

fun dialPhoneNumber(context: Context, rawPhone: String) {
    val sanitized = rawPhone.replace(Regex("[^0-9+]"), "")
    if (sanitized.isBlank()) return
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Phone dialer unavailable: $rawPhone", Toast.LENGTH_LONG).show()
    }
}

fun openOfficialUrl(context: Context, url: String) {
    val trimmed = url.trim()
    if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
        Toast.makeText(context, "Invalid official URL", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
    } catch (_: Exception) {
        Toast.makeText(context, "No browser available to open $trimmed", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun ZoneTopBar(
    zoneTitle: String,
    locationLabel: String,
    icon: ImageVector,
    palette: ZonePalette,
    language: AppLanguage,
    isAdminUser: Boolean = false,
    onAdminClick: () -> Unit = {},
    onSwitchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = palette.bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onProfileClick)
                        .padding(end = 8.dp)
                        .testTag("zone_profile_trigger"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(palette.iconBoxShape)
                            .background(palette.surfaceHigh)
                            .padding(1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = palette.surfaceHigh,
                            shape = palette.iconBoxShape,
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = zoneTitle,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = zoneTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = locationLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAdminUser) {
                        Surface(
                            onClick = onAdminClick,
                            shape = palette.chipShape,
                            color = palette.accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("zone_admin_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Open Admin Centre",
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = onSwitchClick,
                        shape = palette.chipShape,
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("zone_switch_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Switch category",
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = LocalizedStrings.switchZone(language),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accent
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.accent.copy(alpha = 0.22f))
            )
        }
    }
}

@Composable
fun ZoneBottomNavBar(
    category: CategoryKey,
    selectedTab: CategoryTab,
    language: AppLanguage,
    onSelectTab: (CategoryTab) -> Unit
) {
    val palette = paletteFor(category)
    val items = listOf(
        Triple(CategoryTab.HOME, LocalizedStrings.navHome(language), Pair(Icons.Filled.Home, Icons.Outlined.Home)),
        Triple(CategoryTab.SCHEMES, LocalizedStrings.navSchemes(language), Pair(Icons.Filled.Description, Icons.Outlined.Description)),
        Triple(CategoryTab.CHATBOT, LocalizedStrings.navChatbot(language), Pair(Icons.Filled.SmartToy, Icons.Outlined.SmartToy)),
        Triple(CategoryTab.EXPERT_HELP, LocalizedStrings.navExpertHelp(language), Pair(Icons.Filled.Call, Icons.Outlined.Call))
    )

    Surface(
        color = palette.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.accent.copy(alpha = 0.30f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items.forEach { (tab, label, icons) ->
                    val active = tab == selectedTab
                    val border = if (active && (category == CategoryKey.BUSINESS || category == CategoryKey.LABOUR)) {
                        BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f))
                    } else null

                    Surface(
                        onClick = { onSelectTab(tab) },
                        color = if (active) palette.surfaceHigh else Color.Transparent,
                        shape = palette.navItemShape,
                        border = border,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("nav_${category.key}_${tab.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (active) icons.first else icons.second,
                                contentDescription = label,
                                tint = if (active) palette.accent else palette.muted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) palette.accent else palette.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
