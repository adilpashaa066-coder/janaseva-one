package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.CitizenInquiry
import com.example.data.SavedScheme
import com.example.data.UserProfile
import com.example.ui.theme.GlobalError
import com.example.ui.theme.GlobalOutlineVariant
import com.example.ui.theme.GlobalPrimary
import com.example.ui.theme.GlobalSurface
import com.example.ui.theme.GlobalSurfaceContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    profile: UserProfile?,
    currentCategory: CategoryKey?,
    language: AppLanguage,
    savedSchemes: List<SavedScheme>,
    myInquiries: List<CitizenInquiry>,
    isAdminUser: Boolean,
    onEditProfile: () -> Unit,
    onSwitchCategory: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSubmitInquiry: (CategoryKey, String) -> Unit,
    onOpenAdminCentre: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inquiryText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlobalSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.fullName?.ifBlank { "Citizen Profile" } ?: "Citizen Profile",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = listOfNotNull(
                            profile?.district?.takeIf { it.isNotBlank() },
                            profile?.state?.takeIf { it.isNotBlank() }
                        ).joinToString(", ").ifBlank { profile?.email.orEmpty() },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close profile sheet")
                }
            }

            // Language switcher
            Text("Preferred Language", style = MaterialTheme.typography.labelLarge, color = GlobalPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == language
                    Surface(
                        onClick = { onLanguageChange(lang) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) GlobalPrimary else GlobalSurfaceContainer,
                        border = BorderStroke(1.dp, if (selected) GlobalPrimary else GlobalOutlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = lang.nativeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onDismiss(); onEditProfile() },
                    modifier = Modifier.weight(1f).testTag("edit_profile_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Profile")
                }
                OutlinedButton(
                    onClick = { onDismiss(); onSwitchCategory() },
                    modifier = Modifier.weight(1f).testTag("profile_switch_category_button")
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Change Zone")
                }
            }

            if (isAdminUser) {
                Button(
                    onClick = { onDismiss(); onOpenAdminCentre() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlobalPrimary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("open_admin_centre_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Admin Centre")
                }
            }

            HorizontalDivider(color = GlobalOutlineVariant)

            // Saved Schemes summary
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GlobalPrimary, modifier = Modifier.size(18.dp))
                Text("Saved Schemes (${savedSchemes.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (savedSchemes.isEmpty()) {
                Text(
                    "Bookmark any scheme to keep its official portal link handy here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                savedSchemes.take(5).forEach { saved ->
                    Surface(
                        color = GlobalSurfaceContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(saved.title, style = MaterialTheme.typography.labelLarge)
                            Text(
                                saved.officialUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = GlobalPrimary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = GlobalOutlineVariant)

            // Submit Citizen Inquiry (reviewed by Admin)
            val activeCat = currentCategory ?: CategoryKey.FARMER
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = GlobalPrimary, modifier = Modifier.size(18.dp))
                Text("Ask Support Desk (Admin Reviewed)", style = MaterialTheme.typography.titleMedium)
            }
            OutlinedTextField(
                value = inquiryText,
                onValueChange = { inquiryText = it },
                placeholder = { Text("Write a question about a verified scheme...") },
                modifier = Modifier.fillMaxWidth().testTag("citizen_inquiry_input"),
                maxLines = 3
            )
            Button(
                onClick = {
                    if (inquiryText.trim().length >= 3) {
                        onSubmitInquiry(activeCat, inquiryText.trim())
                        inquiryText = ""
                    }
                },
                enabled = inquiryText.trim().length >= 3,
                modifier = Modifier.fillMaxWidth().testTag("submit_inquiry_button")
            ) {
                Text("Submit Citizen Inquiry")
            }

            if (myInquiries.isNotEmpty()) {
                myInquiries.take(3).forEach { inq ->
                    Surface(
                        color = GlobalSurfaceContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(inq.question, style = MaterialTheme.typography.bodyMedium)
                            val statusText = when (inq.status) {
                                "replied" -> "Admin Reply: ${inq.approvedReply}"
                                else -> "Status: Pending admin verification"
                            }
                            Text(
                                statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (inq.status == "replied") GlobalPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            OutlinedButton(
                onClick = { onDismiss(); onSignOut() },
                border = BorderStroke(1.dp, GlobalError.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = GlobalError, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = GlobalError)
            }
        }
    }
}
