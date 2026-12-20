package com.example.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.CategoryKey
import com.example.data.ExpertItem
import com.example.data.NotificationItem
import com.example.data.SchemeItem
import com.example.data.SchemeStatus
import com.example.ui.theme.GlobalError
import com.example.ui.theme.GlobalOnPrimaryContainer
import com.example.ui.theme.GlobalPrimaryContainer
import com.example.ui.theme.GlobalSurface

@Composable
fun SchemeEditorDialog(
    initial: SchemeItem?,
    onSave: (SchemeItem) -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(CategoryKey.fromKey(initial?.category) ?: CategoryKey.FARMER) }
    var subCategory by remember { mutableStateOf(initial?.subCategory.orEmpty()) }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var department by remember { mutableStateOf(initial?.department.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var eligibility by remember { mutableStateOf(initial?.eligibility.orEmpty()) }
    var benefits by remember { mutableStateOf(initial?.benefits.orEmpty()) }
    var documents by remember { mutableStateOf(initial?.documents.orEmpty()) }
    var datesInfo by remember { mutableStateOf(initial?.datesInfo.orEmpty()) }
    var instructions by remember { mutableStateOf(initial?.instructions.orEmpty()) }
    var officialUrl by remember { mutableStateOf(initial?.officialUrl ?: "https://") }
    var status by remember { mutableStateOf(SchemeStatus.fromKey(initial?.status ?: "open")) }

    val canSave = title.isNotBlank() && officialUrl.startsWith("https://") && department.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlobalSurface,
        title = { Text(if (initial == null) "Add Verified Scheme" else "Edit Verified Scheme") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryKey.entries.take(2).forEach { key ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(key.key.uppercase(), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryKey.entries.drop(2).forEach { key ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(key.key.uppercase(), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Scheme Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subCategory, onValueChange = { subCategory = it }, label = { Text("Sub-Category (e.g. Irrigation)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Ministry / Department *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Summary Description") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = eligibility, onValueChange = { eligibility = it }, label = { Text("Eligibility") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Benefits") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = documents, onValueChange = { documents = it }, label = { Text("Required Documents") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = datesInfo, onValueChange = { datesInfo = it }, label = { Text("Application Window / Dates") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instructions, onValueChange = { instructions = it }, label = { Text("How to Apply Instructions") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = officialUrl, onValueChange = { officialUrl = it }, label = { Text("Official HTTPS Portal URL *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Status", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(SchemeStatus.OPEN, SchemeStatus.UPCOMING).forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(SchemeStatus.VERIFICATION_PENDING, SchemeStatus.CLOSED).forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanUrl = officialUrl.trim()
                    val domain = cleanUrl.removePrefix("https://").removePrefix("http://").substringBefore("/").removePrefix("www.")
                    onSave(
                        (initial ?: SchemeItem()).copy(
                            category = category.key,
                            subCategory = subCategory.trim().ifBlank { "General" },
                            title = title.trim(),
                            department = department.trim(),
                            description = description.trim(),
                            eligibility = eligibility.trim(),
                            benefits = benefits.trim(),
                            documents = documents.trim(),
                            datesInfo = datesInfo.trim(),
                            instructions = instructions.trim(),
                            officialUrl = cleanUrl,
                            sourceDomain = domain,
                            status = status.key,
                            seedId = initial?.seedId?.ifBlank { domain.replace(".", "_") } ?: title.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").take(24)
                        )
                    )
                },
                enabled = canSave,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer)
            ) { Text("Save & Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ExpertEditorDialog(
    initial: ExpertItem?,
    onSave: (ExpertItem) -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(CategoryKey.fromKey(initial?.category) ?: CategoryKey.FARMER) }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var designation by remember { mutableStateOf(initial?.designation.orEmpty()) }
    var department by remember { mutableStateOf(initial?.department.orEmpty()) }
    var expertise by remember { mutableStateOf(initial?.expertise.orEmpty()) }
    var serviceArea by remember { mutableStateOf(initial?.serviceArea.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var verifiedSource by remember { mutableStateOf(initial?.verifiedSource.orEmpty()) }

    val canSave = name.isNotBlank() && phone.isNotBlank() && department.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlobalSurface,
        title = { Text(if (initial == null) "Add Verified Helpline" else "Edit Verified Helpline") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryKey.entries.take(2).forEach { key ->
                        FilterChip(selected = category == key, onClick = { category = key }, label = { Text(key.key.uppercase(), style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryKey.entries.drop(2).forEach { key ->
                        FilterChip(selected = category == key, onClick = { category = key }, label = { Text(key.key.uppercase(), style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Desk / Expert Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("Designation") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Department *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expertise, onValueChange = { expertise = it }, label = { Text("Expertise") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = serviceArea, onValueChange = { serviceArea = it }, label = { Text("District / Service Area") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Verified Phone Number *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = verifiedSource, onValueChange = { verifiedSource = it }, label = { Text("Official Source Domain") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (initial ?: ExpertItem()).copy(
                            category = category.key,
                            name = name.trim(),
                            designation = designation.trim().ifBlank { "Authorised Support Desk" },
                            department = department.trim(),
                            expertise = expertise.trim(),
                            serviceArea = serviceArea.trim().ifBlank { "All Districts" },
                            phone = phone.trim(),
                            verifiedSource = verifiedSource.trim()
                        )
                    )
                },
                enabled = canSave,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer)
            ) { Text("Save Desk") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PublishNotificationDialog(
    initial: NotificationItem? = null,
    onPublish: (category: String, title: String, body: String) -> Unit,
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(initial?.category ?: "all") }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var body by remember { mutableStateOf(initial?.body.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlobalSurface,
        title = { Text(if (initial == null) "Publish Official Bulletin" else "Edit Official Bulletin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Target Zone", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("all", "farmer", "women").forEach { key ->
                        FilterChip(selected = category == key, onClick = { category = key }, label = { Text(key.uppercase(), style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("business", "labour").forEach { key ->
                        FilterChip(selected = category == key, onClick = { category = key }, label = { Text(key.uppercase(), style = MaterialTheme.typography.labelSmall) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Bulletin Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message *") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(category, title.trim(), body.trim()) },
                enabled = title.isNotBlank() && body.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlobalPrimaryContainer, contentColor = GlobalOnPrimaryContainer)
            ) { Text(if (initial == null) "Publish" else "Save Changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlobalSurface,
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlobalError)
            ) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
