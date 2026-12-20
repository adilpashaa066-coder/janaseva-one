package com.example.ui.starting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.LocalizedStrings
import com.example.ui.theme.BusinessAccent
import com.example.ui.theme.BusinessMuted
import com.example.ui.theme.BusinessSurface
import com.example.ui.theme.FarmerAccent
import com.example.ui.theme.FarmerMuted
import com.example.ui.theme.FarmerSurface
import com.example.ui.theme.GlobalBackground
import com.example.ui.theme.GlobalOnSurfaceVariant
import com.example.ui.theme.GlobalOutlineVariant
import com.example.ui.theme.GlobalPrimary
import com.example.ui.theme.GlobalSurface
import com.example.ui.theme.GlobalSurfaceContainer
import com.example.ui.theme.LabourAccent
import com.example.ui.theme.LabourMuted
import com.example.ui.theme.LabourSurface
import com.example.ui.theme.OnBusinessSurface
import com.example.ui.theme.OnFarmerSurface
import com.example.ui.theme.OnLabourSurface
import com.example.ui.theme.OnWomenSurface
import com.example.ui.theme.WomenAccent
import com.example.ui.theme.WomenMuted
import com.example.ui.theme.WomenSurface

/**
 * Screen 3 — Category Selection
 * Displays four distinctly themed category cards matching JANASEVA ONE Stitch design.
 */
@Composable
fun CategorySelectionScreen(
    language: AppLanguage,
    isAdminUser: Boolean,
    onEditProfile: () -> Unit,
    onSelectCategory: (CategoryKey) -> Unit,
    onOpenAdminCentre: () -> Unit
) {
    BackHandler { onEditProfile() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .background(GlobalSurface)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onEditProfile,
                    shape = RoundedCornerShape(12.dp),
                    color = GlobalSurfaceContainer,
                    border = BorderStroke(1.dp, GlobalOutlineVariant),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Edit profile",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(GlobalPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(GlobalPrimary)
                    )
                }

                Text(
                    text = "STEP 2/2",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlobalPrimary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = LocalizedStrings.selectZoneTitle(language),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Each category unlocks a dedicated workspace, AI assistant, and verified helpline. You can switch anytime from your profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlobalOnSurfaceVariant
                )
            }

            ZoneCard(
                zoneLabel = "GREEN ZONE",
                title = "Farmers & Agriculture",
                subtitle = "Crop subsidies, seeds, irrigation & livestock",
                icon = Icons.Rounded.Agriculture,
                surfaceColor = FarmerSurface,
                accentColor = FarmerAccent,
                titleColor = OnFarmerSurface,
                subtitleColor = FarmerMuted,
                tag = "select_category_farmer",
                onClick = { onSelectCategory(CategoryKey.FARMER) }
            )

            ZoneCard(
                zoneLabel = "MAGENTA ZONE",
                title = "Women Empowerment",
                subtitle = "Self-help groups, skills & entrepreneurship",
                icon = Icons.Rounded.Diversity3,
                surfaceColor = WomenSurface,
                accentColor = WomenAccent,
                titleColor = OnWomenSurface,
                subtitleColor = WomenMuted,
                tag = "select_category_women",
                onClick = { onSelectCategory(CategoryKey.WOMEN) }
            )

            ZoneCard(
                zoneLabel = "ELECTRIC BLUE",
                title = "Small Business & MSME",
                subtitle = "Machinery, credit support & startup grants",
                icon = Icons.Rounded.Storefront,
                surfaceColor = BusinessSurface,
                accentColor = BusinessAccent,
                titleColor = OnBusinessSurface,
                subtitleColor = BusinessMuted,
                tag = "select_category_business",
                onClick = { onSelectCategory(CategoryKey.BUSINESS) }
            )

            ZoneCard(
                zoneLabel = "OBSIDIAN ZONE",
                title = "Labour & Workers Welfare",
                subtitle = "Insurance, pensions & construction welfare",
                icon = Icons.Rounded.Engineering,
                surfaceColor = LabourSurface,
                accentColor = LabourAccent,
                titleColor = OnLabourSurface,
                subtitleColor = LabourMuted,
                tag = "select_category_labour",
                onClick = { onSelectCategory(CategoryKey.LABOUR) }
            )

            if (isAdminUser) {
                Spacer(Modifier.height(6.dp))
                Surface(
                    onClick = onOpenAdminCentre,
                    shape = RoundedCornerShape(16.dp),
                    color = GlobalPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.2.dp, GlobalPrimary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_screen_admin_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Centre",
                            tint = GlobalPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ADMIN MODE ENABLED",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlobalPrimary
                            )
                            Text(
                                text = "Open Admin Centre to edit or delete anything",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = "Open",
                            tint = GlobalPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneCard(
    zoneLabel: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    surfaceColor: Color,
    accentColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = surfaceColor,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = zoneLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = subtitleColor
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = "Open $title",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
