package com.example.ui.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.AuditLogItem
import com.example.data.CategoryKey
import com.example.data.CitizenInquiry
import com.example.data.ExpertItem
import com.example.data.NotificationItem
import com.example.data.SchemeItem
import com.example.data.SchemeUpdateProposal
import com.example.data.UserProfile
import com.example.ui.components.SchemeStatusBadge
import com.example.ui.theme.GlobalBackground
import com.example.ui.theme.GlobalError
import com.example.ui.theme.GlobalOnPrimaryContainer
import com.example.ui.theme.GlobalOnSurfaceVariant
import com.example.ui.theme.GlobalOutlineVariant
import com.example.ui.theme.GlobalPrimary
import com.example.ui.theme.GlobalPrimaryContainer
import com.example.ui.theme.GlobalSurface
import com.example.ui.theme.GlobalSurfaceContainer
import com.example.ui.theme.StatusVerification

private enum class AdminSection(val label: String) {
    OVERVIEW("Dashboard"),
    SCHEMES("Schemes"),
    EXPERTS("Experts"),
    AI_QUEUE("AI Review"),
    INQUIRIES("Inquiries"),
    USERS("Users"),
    ALERTS("Alerts"),
    AUDIT("Audit Log")
}

/**
 * Separate Admin Centre for managing verified schemes, helplines, users,
 * AI update proposals (approval required), citizen inquiries (AI draft + admin approval),
 * official bulletins, and immutable audit logs. Zero payment or booking UI.
 */
@Composable
fun AdminCentreScreen(
    isAdminUser: Boolean,
    adminBusy: Boolean,
    adminMessage: String?,
    schemes: List<SchemeItem>,
    experts: List<ExpertItem>,
    users: List<UserProfile>,
    proposals: List<SchemeUpdateProposal>,
    inquiries: List<CitizenInquiry>,
    notifications: List<NotificationItem>,
    auditLogs: List<AuditLogItem>,
    onBack: () -> Unit,
    onDismissMessage: () -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveScheme: (SchemeItem) -> Unit,
    onDeleteScheme: (SchemeItem) -> Unit,
    onSaveExpert: (ExpertItem) -> Unit,
    onDeleteExpert: (ExpertItem) -> Unit,
    onRunAiMonitor: (CategoryKey) -> Unit,
    onReviewProposal: (String, Boolean) -> Unit,
    onDeleteProposal: (String) -> Unit,
    onDraftInquiryReply: (CitizenInquiry) -> Unit,
    onApproveInquiryReply: (String, String) -> Unit,
    onDeleteInquiry: (String) -> Unit,
    onPublishNotification: (String, String, String) -> Unit,
    onUpdateNotification: (String, String, String, String) -> Unit,
    onDeleteNotification: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    if (!isAdminUser) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GlobalBackground)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = GlobalSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GlobalError.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Access Restricted", style = MaterialTheme.typography.headlineMedium, color = GlobalError)
                    Text(
                        "The Admin Centre is restricted to verified JANASEVA ONE administrators.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GlobalOnSurfaceVariant
                    )
                    Button(onClick = onBack) { Text("Return to App") }
                }
            }
        }
        return
    }

    var section by remember { mutableStateOf(AdminSection.OVERVIEW) }
    var editingScheme by remember { mutableStateOf<SchemeItem?>(null) }
    var showNewSchemeDialog by remember { mutableStateOf(false) }
    var editingExpert by remember { mutableStateOf<ExpertItem?>(null) }
    var showNewExpertDialog by remember { mutableStateOf(false) }
    var editingNotification by remember { mutableStateOf<NotificationItem?>(null) }
    var showAlertDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Triple<String, String, () -> Unit>?>(null) }
    var replyEdits by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val pendingProposals = proposals.count { it.status == "pending" }
    val openInquiries = inquiries.count { it.status != "replied" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("admin_centre_screen")
    ) {
        // Header Bar
        Surface(color = GlobalSurface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                        }
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = GlobalPrimary, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Admin Centre", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text("Verification & Governance Console", style = MaterialTheme.typography.labelSmall, color = GlobalPrimary)
                        }
                    }
                    if (adminBusy) {
                        CircularProgressIndicator(Modifier.size(22.dp).padding(end = 4.dp), color = GlobalPrimary, strokeWidth = 2.dp)
                    }
                }

                // Section Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminSection.entries) { item ->
                        val active = section == item
                        val badge = when (item) {
                            AdminSection.AI_QUEUE -> if (pendingProposals > 0) " ($pendingProposals)" else ""
                            AdminSection.INQUIRIES -> if (openInquiries > 0) " ($openInquiries)" else ""
                            else -> ""
                        }
                        Surface(
                            onClick = { section = item },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) GlobalPrimaryContainer else GlobalSurfaceContainer,
                            border = BorderStroke(1.dp, if (active) GlobalPrimary else GlobalOutlineVariant),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_tab_${item.name.lowercase()}")
                        ) {
                            Text(
                                text = "${item.label}$badge",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) GlobalOnPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = GlobalOutlineVariant)
            }
        }

        // Status Feedback Banner
        adminMessage?.let { msg ->
            Surface(
                color = GlobalPrimary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GlobalPrimary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(msg, style = MaterialTheme.typography.bodyMedium, color = GlobalPrimary, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismissMessage) {
                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss message", tint = GlobalPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Body Content
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                AdminSection.OVERVIEW -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard("Verified Schemes", schemes.size.toString(), Modifier.weight(1f))
                            AdminKpiCard("Helpline Desks", experts.size.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AdminKpiCard("Registered Users", users.size.toString(), Modifier.weight(1f))
                            AdminKpiCard("Pending AI Review", pendingProposals.toString(), Modifier.weight(1f))
                        }
                    }
                    item {
                        AdminKpiCard("Open Citizen Inquiries", openInquiries.toString(), Modifier.fillMaxWidth())
                    }
                    item {
                        Surface(
                            color = GlobalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlobalOutlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Quick Governance Actions", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "All AI scheme update proposals and inquiry drafts stay pending until explicitly approved by an admin.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GlobalOnSurfaceVariant
                                )
                                Button(
                                    onClick = onSeedCatalog,
                                    enabled = !adminBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_sync_catalog_btn")
                                ) {
                                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sync Verified Catalog to Firestore")
                                }
                                OutlinedButton(
                                    onClick = { showNewSchemeDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Verified Scheme")
                                }
                                OutlinedButton(
                                    onClick = { showAlertDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Publish Official Bulletin")
                                }
                            }
                        }
                    }
                }

                AdminSection.SCHEMES -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showNewSchemeDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New Scheme")
                            }
                            OutlinedButton(onClick = onSeedCatalog, enabled = !adminBusy, modifier = Modifier.weight(1f)) {
                                Text("Sync Verified")
                            }
                        }
                    }
                    items(schemes, key = { it.stableId }) { s ->
                        Surface(
                            color = GlobalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlobalOutlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(s.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = GlobalPrimary)
                                        SchemeStatusBadge(s.status)
                                    }
                                    Text(s.title, style = MaterialTheme.typography.titleMedium)
                                    Text(s.sourceDomain, style = MaterialTheme.typography.labelSmall, color = GlobalOnSurfaceVariant)
                                }
                                Row {
                                    IconButton(onClick = { editingScheme = s }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit scheme", tint = GlobalPrimary)
                                    }
                                    IconButton(onClick = {
                                        pendingDelete = Triple(
                                            "Delete Scheme?",
                                            "Remove \"${s.title}\" from the verified catalog?",
                                            { onDeleteScheme(s) }
                                        )
                                    }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete scheme", tint = GlobalError)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.EXPERTS -> {
                    item {
                        Button(
                            onClick = { showNewExpertDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Verified Helpline Desk")
                        }
                    }
                    items(experts, key = { it.docId.ifBlank { it.phone } }) { e ->
                        Surface(
                            color = GlobalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlobalOutlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("${e.category.uppercase()} • ${e.phone}", style = MaterialTheme.typography.labelSmall, color = GlobalPrimary)
                                    Text(e.name, style = MaterialTheme.typography.titleMedium)
                                    Text(e.department, style = MaterialTheme.typography.labelSmall, color = GlobalOnSurfaceVariant)
                                }
                                Row {
                                    IconButton(onClick = { editingExpert = e }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit expert", tint = GlobalPrimary)
                                    }
                                    IconButton(onClick = {
                                        pendingDelete = Triple(
                                            "Delete Helpline Desk?",
                                            "Remove \"${e.name}\" (${e.phone}) from the directory?",
                                            { onDeleteExpert(e) }
                                        )
                                    }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete expert", tint = GlobalError)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.AI_QUEUE -> {
                    item {
                        Surface(
                            color = GlobalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlobalPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GlobalPrimary)
                                    Text("Run AI Verification Check", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    "AI drafts a review summary for pending admin approval. Nothing publishes automatically.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GlobalOnSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(CategoryKey.entries) { cat ->
                                        OutlinedButton(
                                            onClick = { onRunAiMonitor(cat) },
                                            enabled = !adminBusy,
                                            modifier = Modifier.testTag("admin_ai_monitor_${cat.key}")
                                        ) { Text("Review ${cat.key.uppercase()}") }
                                    }
                                }
                            }
                        }
                    }
                    if (proposals.isEmpty()) {
                        item { EmptyAdminCard("No AI scheme review proposals queued yet.") }
                    } else {
                        items(proposals, key = { it.docId }) { p ->
                            Surface(
                                color = GlobalSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (p.status == "pending") StatusVerification.copy(alpha = 0.6f) else GlobalOutlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${p.category.uppercase()} • ${p.schemeTitle}", style = MaterialTheme.typography.labelLarge, color = GlobalPrimary, modifier = Modifier.weight(1f))
                                        Text(p.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (p.status == "pending") StatusVerification else GlobalOnSurfaceVariant)
                                        IconButton(onClick = {
                                            pendingDelete = Triple(
                                                "Delete AI Proposal?",
                                                "Remove this review summary for \"${p.schemeTitle}\"?",
                                                { onDeleteProposal(p.docId) }
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete proposal", tint = GlobalError, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Text(p.summary, style = MaterialTheme.typography.bodyMedium)
                                    if (p.status == "pending") {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { onReviewProposal(p.docId, true) },
                                                enabled = !adminBusy,
                                                colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Approve")
                                            }
                                            OutlinedButton(
                                                onClick = { onReviewProposal(p.docId, false) },
                                                enabled = !adminBusy,
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Reject", color = GlobalError) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.INQUIRIES -> {
                    if (inquiries.isEmpty()) {
                        item { EmptyAdminCard("No citizen inquiries submitted yet.") }
                    } else {
                        items(inquiries, key = { it.docId }) { inq ->
                            val editVal = replyEdits[inq.docId] ?: inq.approvedReply.ifBlank { inq.draftReply }
                            Surface(
                                color = GlobalSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlobalOutlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${inq.userName} • ${inq.category.uppercase()}", style = MaterialTheme.typography.labelLarge, color = GlobalPrimary, modifier = Modifier.weight(1f))
                                        Text(inq.status.uppercase(), style = MaterialTheme.typography.labelSmall, color = GlobalOnSurfaceVariant)
                                        IconButton(onClick = {
                                            pendingDelete = Triple(
                                                "Delete Citizen Inquiry?",
                                                "Remove this inquiry from ${inq.userName}?",
                                                { onDeleteInquiry(inq.docId) }
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete inquiry", tint = GlobalError, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Text(inq.question, style = MaterialTheme.typography.bodyMedium)
                                    OutlinedTextField(
                                        value = editVal,
                                        onValueChange = { updated -> replyEdits = replyEdits + (inq.docId to updated) },
                                        label = { Text("Reply (requires admin approval)") },
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onDraftInquiryReply(inq) },
                                            enabled = !adminBusy,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("AI Draft")
                                        }
                                        Button(
                                            onClick = { onApproveInquiryReply(inq.docId, editVal.trim()) },
                                            enabled = !adminBusy && editVal.trim().length >= 3,
                                            colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Approve & Send") }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.USERS -> {
                    if (users.isEmpty()) {
                        item { EmptyAdminCard("No registered citizen profiles loaded yet.") }
                    } else {
                        items(users, key = { it.userId.ifBlank { it.email } }) { u ->
                            Surface(
                                color = GlobalSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GlobalOutlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(u.fullName.ifBlank { u.email }, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${u.occupation.replaceFirstChar { it.uppercase() }} • ${u.district}, ${u.state}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GlobalOnSurfaceVariant
                                    )
                                    Text(
                                        "Zone: ${u.selectedCategory.ifBlank { "unselected" }} • Lang: ${u.preferredLanguage.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlobalPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                AdminSection.ALERTS -> {
                    item {
                        Button(
                            onClick = { showAlertDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Publish New Bulletin")
                        }
                    }
                    items(notifications, key = { it.docId.ifBlank { it.title } }) { n ->
                        Surface(
                            color = GlobalSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GlobalOutlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(n.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = GlobalPrimary)
                                    Text(n.title, style = MaterialTheme.typography.titleMedium)
                                    Text(n.body, style = MaterialTheme.typography.bodyMedium, color = GlobalOnSurfaceVariant)
                                }
                                if (n.docId.isNotBlank()) {
                                    Row {
                                        IconButton(onClick = { editingNotification = n }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit bulletin", tint = GlobalPrimary)
                                        }
                                        IconButton(onClick = {
                                            pendingDelete = Triple(
                                                "Delete Bulletin?",
                                                "Remove \"${n.title}\" from official bulletins?",
                                                { onDeleteNotification(n.docId) }
                                            )
                                        }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete bulletin", tint = GlobalError)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AdminSection.AUDIT -> {
                    if (auditLogs.isEmpty()) {
                        item { EmptyAdminCard("No audit log entries recorded yet.") }
                    } else {
                        items(auditLogs, key = { it.docId.ifBlank { "${it.action}_${it.target}" } }) { log ->
                            Surface(
                                color = GlobalSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GlobalOutlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(log.action, style = MaterialTheme.typography.labelLarge, color = GlobalPrimary)
                                    Text("Target: ${log.target}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Actor: ${log.actorEmail}", style = MaterialTheme.typography.labelSmall, color = GlobalOnSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSchemeDialog || editingScheme != null) {
        SchemeEditorDialog(
            initial = editingScheme,
            onSave = {
                onSaveScheme(it)
                showNewSchemeDialog = false
                editingScheme = null
            },
            onDismiss = {
                showNewSchemeDialog = false
                editingScheme = null
            }
        )
    }

    if (showNewExpertDialog || editingExpert != null) {
        ExpertEditorDialog(
            initial = editingExpert,
            onSave = {
                onSaveExpert(it)
                showNewExpertDialog = false
                editingExpert = null
            },
            onDismiss = {
                showNewExpertDialog = false
                editingExpert = null
            }
        )
    }

    if (showAlertDialog || editingNotification != null) {
        val current = editingNotification
        PublishNotificationDialog(
            initial = current,
            onPublish = { cat, title, body ->
                if (current == null) {
                    onPublishNotification(cat, title, body)
                } else {
                    onUpdateNotification(current.docId, cat, title, body)
                }
                showAlertDialog = false
                editingNotification = null
            },
            onDismiss = {
                showAlertDialog = false
                editingNotification = null
            }
        )
    }

    pendingDelete?.let { (title, message, onConfirm) ->
        ConfirmDeleteDialog(
            title = title,
            message = message,
            onConfirm = {
                onConfirm()
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun AdminKpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = GlobalSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GlobalOutlineVariant),
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = GlobalOnSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineLarge, color = GlobalPrimary)
        }
    }
}

@Composable
private fun EmptyAdminCard(text: String) {
    Surface(
        color = GlobalSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GlobalOutlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = GlobalOnSurfaceVariant, modifier = Modifier.padding(18.dp))
    }
}
