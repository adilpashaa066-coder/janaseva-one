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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings
import com.example.data.SchemeItem
import com.example.data.SchemeStatus
import com.example.ui.theme.GlobalError
import com.example.ui.theme.StatusClosed
import com.example.ui.theme.StatusOpen
import com.example.ui.theme.StatusUpcoming
import com.example.ui.theme.StatusVerification

@Composable
fun SchemeStatusBadge(statusKey: String, modifier: Modifier = Modifier) {
    val status = SchemeStatus.fromKey(statusKey)
    val color = when (status) {
        SchemeStatus.OPEN -> StatusOpen
        SchemeStatus.UPCOMING -> StatusUpcoming
        SchemeStatus.VERIFICATION_PENDING -> StatusVerification
        SchemeStatus.CLOSED -> StatusClosed
    }
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = CircleShape,
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeDetailSheet(
    scheme: SchemeItem,
    palette: ZonePalette,
    language: AppLanguage,
    isSaved: Boolean,
    isAdminUser: Boolean = false,
    onAdminEdit: () -> Unit = {},
    onAdminDelete: () -> Unit = {},
    onToggleSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.onSurface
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SchemeStatusBadge(scheme.status)
                        Text(
                            text = scheme.subCategory.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent
                        )
                    }
                    Text(
                        text = scheme.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.onSurface
                    )
                    Text(
                        text = scheme.department,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_scheme_detail")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close details", tint = palette.muted)
                }
            }

            HorizontalDivider(color = palette.accent.copy(alpha = 0.2f))

            DetailSection(
                title = "Description",
                body = scheme.description,
                palette = palette
            )
            DetailSection(
                title = "Eligibility Criteria",
                body = scheme.eligibility,
                icon = Icons.Rounded.CheckCircleOutline,
                palette = palette
            )
            DetailSection(
                title = "Benefits",
                body = scheme.benefits,
                palette = palette
            )
            if (scheme.documents.isNotBlank()) {
                DetailSection(
                    title = "Required Documents",
                    body = scheme.documents,
                    icon = Icons.Rounded.Description,
                    palette = palette
                )
            }
            if (scheme.datesInfo.isNotBlank()) {
                DetailSection(
                    title = "Application Window / Dates",
                    body = scheme.datesInfo,
                    icon = Icons.Rounded.CalendarMonth,
                    palette = palette
                )
            }
            if (scheme.instructions.isNotBlank()) {
                DetailSection(
                    title = "How to Apply",
                    body = scheme.instructions,
                    palette = palette
                )
            }

            Surface(
                color = palette.bg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified source",
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Official Source: ${scheme.sourceDomain}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onSurface
                        )
                        Text(
                            text = "Last Verified: ${scheme.lastVerifiedDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.muted
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleSave,
                    shape = palette.buttonShape,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_scheme_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save scheme",
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = LocalizedStrings.saveScheme(language, isSaved),
                        color = palette.accent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = { openOfficialUrl(context, scheme.officialUrl) },
                    shape = palette.buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("official_apply_link_button")
                ) {
                    Text(
                        text = LocalizedStrings.officialApplyLink(language),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open official government link",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            if (isAdminUser) {
                HorizontalDivider(color = palette.accent.copy(alpha = 0.2f))
                Text(
                    text = "Admin Controls",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAdminEdit,
                        shape = palette.buttonShape,
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_inline_edit_scheme")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Scheme", color = palette.accent, style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onAdminDelete,
                        shape = palette.buttonShape,
                        border = BorderStroke(1.dp, GlobalError.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_inline_delete_scheme")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = GlobalError, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete", color = GlobalError, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    body: String,
    palette: ZonePalette,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent
            )
        }
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.onSurface
        )
    }
}
