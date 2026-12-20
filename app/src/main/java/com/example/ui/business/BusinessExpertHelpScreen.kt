package com.example.ui.business

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategoryKey
import com.example.data.ExpertItem
import com.example.data.LocalizedStrings
import com.example.ui.components.dialPhoneNumber
import com.example.ui.components.paletteFor

/** Screen 15 — Business Expert Help (MSME & Biz HUD — Direct Calling Only) */
@Composable
fun BusinessExpertHelpScreen(
    language: AppLanguage,
    experts: List<ExpertItem>
) {
    val palette = paletteFor(CategoryKey.BUSINESS)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .testTag("business_expert_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.surfaceHigh,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = palette.accent, modifier = Modifier.size(30.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("MSME Support Desks", style = MaterialTheme.typography.headlineMedium, color = palette.onBg)
                        Text(
                            "Toll-free official ministry & DPIIT helplines. Direct calling only — zero booking fees.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.muted
                        )
                    }
                }
            }
        }

        items(experts, key = { it.docId.ifBlank { it.phone } }) { expert ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.34f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(expert.name, style = MaterialTheme.typography.titleMedium, color = palette.onSurface)
                            Text(expert.designation.uppercase(), style = MaterialTheme.typography.labelSmall, color = palette.accent)
                        }
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified desk", tint = palette.accent, modifier = Modifier.size(20.dp))
                    }
                    Text("Department: ${expert.department}", style = MaterialTheme.typography.bodyMedium, color = palette.muted)
                    Text("Expertise: ${expert.expertise}", style = MaterialTheme.typography.bodyMedium, color = palette.onSurface)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Coverage: ${expert.serviceArea}", style = MaterialTheme.typography.labelSmall, color = palette.muted)
                        if (expert.verifiedSource.isNotBlank()) {
                            Text(expert.verifiedSource, style = MaterialTheme.typography.labelSmall, color = palette.accent)
                        }
                    }
                    HorizontalDivider(color = palette.accent.copy(alpha = 0.18f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(expert.phone, style = MaterialTheme.typography.headlineMedium, color = palette.accent)
                        Button(
                            onClick = { dialPhoneNumber(context, expert.phone) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("call_business_${expert.phone}")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(LocalizedStrings.callNow(language), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
