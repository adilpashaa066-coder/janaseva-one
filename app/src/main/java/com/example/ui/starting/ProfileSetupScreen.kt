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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.UserProfile
import com.example.data.VerifiedSeedData
import com.example.ui.theme.GlobalBackground
import com.example.ui.theme.GlobalOnPrimaryContainer
import com.example.ui.theme.GlobalOnSurfaceVariant
import com.example.ui.theme.GlobalOutlineVariant
import com.example.ui.theme.GlobalPrimary
import com.example.ui.theme.GlobalPrimaryContainer
import com.example.ui.theme.GlobalSurface
import com.example.ui.theme.GlobalSurfaceContainer

/**
 * Screen 2 — Citizen Profile Setup (and Edit Profile)
 * Matches JANASEVA ONE Stitch design with STEP 1/2 indicator and Firestore persistence.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    existingProfile: UserProfile?,
    defaultName: String,
    selectedLanguage: AppLanguage,
    isSaving: Boolean,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSave: (
        fullName: String,
        age: Long,
        gender: String,
        occupation: String,
        state: String,
        district: String,
        language: AppLanguage
    ) -> Unit
) {
    if (canGoBack) {
        BackHandler { onBack() }
    }

    var fullName by remember(existingProfile) {
        mutableStateOf(existingProfile?.fullName?.ifBlank { defaultName } ?: defaultName)
    }
    var ageText by remember(existingProfile) {
        mutableStateOf(existingProfile?.age?.toString() ?: "")
    }
    var gender by remember(existingProfile) {
        mutableStateOf(existingProfile?.gender ?: "prefer_not")
    }
    var occupation by remember(existingProfile) {
        mutableStateOf(existingProfile?.occupation ?: "farmer")
    }
    var state by remember(existingProfile) {
        mutableStateOf(existingProfile?.state?.ifBlank { "Karnataka" } ?: "Karnataka")
    }
    var district by remember(existingProfile) {
        mutableStateOf(existingProfile?.district ?: "")
    }
    var formError by remember { mutableStateOf<String?>(null) }

    val genderOptions = listOf(
        "prefer_not" to "Prefer not to say",
        "male" to "Male",
        "female" to "Female",
        "other" to "Other"
    )
    val occupationOptions = listOf(
        "farmer" to "Farmer / Cultivator",
        "women_shg" to "Self-Help Group / Homemaker",
        "msme" to "Small Business / Shop Owner",
        "labour" to "Construction / Daily Wage Worker"
    )

    var genderExpanded by remember { mutableStateOf(false) }
    var occupationExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = GlobalSurfaceContainer,
        unfocusedContainerColor = GlobalSurfaceContainer,
        focusedBorderColor = GlobalPrimary,
        unfocusedBorderColor = GlobalOutlineVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = GlobalPrimary,
        unfocusedLabelColor = GlobalOnSurfaceVariant
    )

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
            // Onboarding Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    enabled = canGoBack,
                    shape = RoundedCornerShape(12.dp),
                    color = GlobalSurfaceContainer,
                    border = BorderStroke(1.dp, GlobalOutlineVariant),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = if (canGoBack) MaterialTheme.colorScheme.onSurface else GlobalOnSurfaceVariant.copy(alpha = 0.4f),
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
                            .background(GlobalOutlineVariant)
                    )
                }

                Text(
                    text = "STEP 1/2",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlobalPrimary
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = LocalizedStrings.profileTitle(selectedLanguage),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tell us where you live and your preferred language so we can match relevant verified schemes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlobalOnSurfaceVariant
                )
            }

            // Preferred Language
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Preferred Language",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = lang == selectedLanguage
                        Surface(
                            onClick = { onLanguageSelected(lang) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) GlobalPrimaryContainer else GlobalSurfaceContainer,
                            border = BorderStroke(1.dp, if (active) GlobalPrimary else GlobalOutlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("profile_lang_${lang.code}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) GlobalOnPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; formError = null },
                label = { Text("Full Name") },
                placeholder = { Text("Enter your full name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_full_name_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3); formError = null },
                    label = { Text("Age") },
                    placeholder = { Text("Years") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("profile_age_input")
                )

                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = it },
                    modifier = Modifier.weight(1.3f)
                ) {
                    OutlinedTextField(
                        value = genderOptions.firstOrNull { it.first == gender }?.second ?: "Prefer not to say",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender (Optional)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        genderOptions.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = { gender = key; genderExpanded = false }
                            )
                        }
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = occupationExpanded,
                onExpandedChange = { occupationExpanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = occupationOptions.firstOrNull { it.first == occupation }?.second ?: "Farmer / Cultivator",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Primary Occupation") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = occupationExpanded) },
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = occupationExpanded,
                    onDismissRequest = { occupationExpanded = false }
                ) {
                    occupationOptions.forEach { (key, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = { occupation = key; occupationExpanded = false }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = stateExpanded,
                    onExpandedChange = { stateExpanded = it },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = state,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = stateExpanded,
                        onDismissRequest = { stateExpanded = false }
                    ) {
                        VerifiedSeedData.indianStates.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = { state = st; stateExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it; formError = null },
                    label = { Text("District") },
                    placeholder = { Text("e.g. Mandya") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_district_input")
                )
            }

            formError?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    val cleanName = fullName.trim()
                    val age = ageText.toLongOrNull() ?: 0L
                    val cleanDistrict = district.trim()
                    when {
                        cleanName.isEmpty() -> formError = "Please enter your full name."
                        age !in 14L..120L -> formError = "Please enter a valid age (14–120)."
                        cleanDistrict.isEmpty() -> formError = "Please enter your district."
                        else -> onSave(cleanName, age, gender, occupation, state, cleanDistrict, selectedLanguage)
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GlobalPrimaryContainer,
                    contentColor = GlobalOnPrimaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("profile_save_continue_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = GlobalOnPrimaryContainer,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = if (existingProfile?.profileComplete == true) "Save Profile Changes" else "Continue to Categories",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
