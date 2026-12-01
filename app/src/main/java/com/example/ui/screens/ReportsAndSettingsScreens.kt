package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ReportExporter
import com.example.data.AiResponseMode
import com.example.data.SecurityReport
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserSettings
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.SeverityDistributionChart
import com.example.ui.theme.LocalCyberColors
import kotlinx.coroutines.launch

@Composable
fun SecurityReportsScreen(
    reportsState: UiState<List<SecurityReport>>,
    onSaveReport: (SecurityReport) -> Unit,
    onDeleteReport: (String) -> Unit
) {
    val cyber = LocalCyberColors.current
    val context = LocalContext.current
    var showCreator by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("") }
    var scopeText by remember { mutableStateOf("") }
    var summaryText by remember { mutableStateOf("") }
    var resultType by remember { mutableStateOf("UNVERIFIED") }
    var authConfirmed by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Security Report Generator", style = MaterialTheme.typography.titleMedium)
                    Text("Export PDF, JSON, or printable assessment reports.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { showCreator = !showCreator }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCreator) "Close" else "New")
                }
            }
        }

        if (showCreator) {
            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Create Custom Report", style = MaterialTheme.typography.titleSmall, color = cyber.accentGreen)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = scopeText, onValueChange = { scopeText = it }, label = { Text("Assessment Scope") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = summaryText, onValueChange = { summaryText = it }, label = { Text("Executive Summary") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VERIFIED", "UNVERIFIED", "SIMULATED").forEach { type ->
                            FilterChip(selected = resultType == type, onClick = { resultType = type }, label = { Text(type) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = authConfirmed, onCheckedChange = { authConfirmed = it })
                        Text("Authorization declaration confirmed", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            onSaveReport(
                                SecurityReport(
                                    projectName = projectName,
                                    scope = scopeText,
                                    authorizationConfirmed = authConfirmed,
                                    summary = summaryText,
                                    resultType = resultType,
                                    findings = emptyList(),
                                    remediationChecklist = listOf("Verify findings with primary evidence", "Document remediation owners")
                                )
                            )
                            projectName = ""
                            scopeText = ""
                            summaryText = ""
                            showCreator = false
                        },
                        enabled = projectName.isNotBlank() && scopeText.isNotBlank() && summaryText.isNotBlank() && authConfirmed,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Report")
                    }
                }
            }
        }

        when (reportsState) {
            is UiState.Loading -> item { Text("Loading saved reports...", style = MaterialTheme.typography.bodySmall) }
            is UiState.Error -> item { Text(reportsState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                val reports = reportsState.data
                if (reports.isEmpty()) {
                    item {
                        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No reports saved yet.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    items(reports, key = { it.id.ifBlank { it.projectName } }) { rep ->
                        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rep.projectName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                ClassificationBadge(rep.resultType)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("Scope: ${rep.scope}", style = MaterialTheme.typography.labelSmall, color = cyber.accentBlue)
                            Spacer(Modifier.height(6.dp))
                            Text(rep.summary, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(10.dp))

                            SeverityDistributionChart(
                                critical = rep.criticalCount.toInt(),
                                high = rep.highCount.toInt(),
                                medium = rep.mediumCount.toInt(),
                                low = rep.lowCount.toInt(),
                                info = rep.infoCount.toInt()
                            )

                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val pdf = ReportExporter.createPdfFile(context, rep)
                                        ReportExporter.shareFile(context, pdf, "application/pdf", "Export Security Report PDF")
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val json = ReportExporter.buildReportJson(rep)
                                        ReportExporter.shareTextFile(context, "report_${rep.id.ifBlank { "export" }}.json", json, "application/json", "Export Security Report JSON")
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Code, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("JSON")
                                }
                                IconButton(onClick = { ReportExporter.printReport(context, rep) }) {
                                    Icon(Icons.Default.Print, contentDescription = "Print report")
                                }
                                if (rep.id.isNotBlank()) {
                                    IconButton(onClick = { onDeleteReport(rep.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete report", tint = cyber.critical)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun SettingsScreen(
    profileState: UiState<UserProfile?>,
    settings: UserSettings,
    onUpdateSettings: (UserSettings) -> Unit,
    onExportData: suspend () -> Result<String>,
    onDeleteAccountData: suspend () -> Result<Unit>,
    onSignOut: () -> Unit
) {
    val cyber = LocalCyberColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile = (profileState as? UiState.Success)?.data
    var showDeleteDialog by remember { mutableStateOf(false) }
    var actionFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(profile?.displayName ?: "Cyber Operator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(profile?.email?.ifBlank { "Google Authenticated Account" } ?: "Google Authenticated Account", style = MaterialTheme.typography.bodySmall, color = cyber.accentBlue)
                        Text("${profile?.securityLevel ?: "Level 1"} • ${profile?.xp ?: 0} XP", style = MaterialTheme.typography.labelSmall, color = cyber.accentGreen)
                    }
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Appearance & Language", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cyber Dark Theme", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = settings.darkTheme,
                        onCheckedChange = { onUpdateSettings(settings.copy(darkTheme = it)) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Interface & AI Default Language", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.language == "en",
                        onClick = { onUpdateSettings(settings.copy(language = "en")) },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = settings.language == "ur",
                        onClick = { onUpdateSettings(settings.copy(language = "ur")) },
                        label = { Text("اردو (Urdu)") }
                    )
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Gemini AI Configuration", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                Spacer(Modifier.height(6.dp))
                Text("Select supported Gemini model:", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UserSettings.SUPPORTED_GEMINI_MODELS.forEach { modelId ->
                        FilterChip(
                            selected = settings.preferredModel == modelId,
                            onClick = { onUpdateSettings(settings.copy(preferredModel = modelId)) },
                            label = { Text(modelId.removePrefix("gemini-")) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Default AI Mode: ${settings.defaultAiMode}", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(AiResponseMode.DEFENSIVE, AiResponseMode.BEGINNER, AiResponseMode.TUTOR).forEach { m ->
                        FilterChip(
                            selected = settings.defaultAiMode == m.label,
                            onClick = { onUpdateSettings(settings.copy(defaultAiMode = m.label)) },
                            label = { Text(m.label.removeSuffix(" Mode")) }
                        )
                    }
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Notifications & Privacy", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Security Awareness Tips", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = settings.notificationsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(notificationsEnabled = it)) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Save Analysis History in Cloud", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = settings.saveHistoryEnabled, onCheckedChange = { onUpdateSettings(settings.copy(saveHistoryEnabled = it)) })
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Account & Data Controls", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val res = onExportData()
                            res.onSuccess { json ->
                                ReportExporter.shareTextFile(context, "cyber_ai_pro_export.json", json, "application/json", "Export My Cyber AI Pro Data")
                            }.onFailure { err ->
                                actionFeedback = err.localizedMessage
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export All User Data (JSON)")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = cyber.critical),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Cloud Data & Sign Out")
                }
                if (actionFeedback != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(actionFeedback!!, style = MaterialTheme.typography.bodySmall, color = cyber.critical)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account Data?") },
            text = { Text("This permanently deletes your Cyber AI Pro profile, chat history, academy progress, and security reports from Firestore, then signs you out.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    scope.launch {
                        val res = onDeleteAccountData()
                        if (res.isSuccess) onSignOut()
                        else actionFeedback = res.exceptionOrNull()?.localizedMessage ?: "Deletion failed."
                    }
                }) {
                    Text("Delete & Sign Out", color = cyber.critical)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }
}
