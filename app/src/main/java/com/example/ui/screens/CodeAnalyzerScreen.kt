package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CodeAnalysisResult
import com.example.data.SecurityReport
import com.example.data.UiState
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors

private val supportedLanguages = listOf(
    "JavaScript", "TypeScript", "Python", "PHP", "Java", "C", "C++", "SQL", "HTML", "CSS"
)

private val sampleVulnerableSnippet = """
// Sample insecure Express/Node snippet for educational review
const express = require('express');
const app = express();
const DB_PASS = "prod_secret_12345";

app.get('/user', (req, res) => {
  const sql = "SELECT * FROM users WHERE id = '" + req.query.id + "'";
  db.query(sql, (err, rows) => {
    res.send("<h1>User: " + req.query.name + "</h1>");
  });
});
""".trimIndent()

@Composable
fun CodeSecurityAnalyzerScreen(
    analysisState: UiState<CodeAnalysisResult>?,
    onAnalyzeCode: (code: String, language: String) -> Unit,
    onSaveReport: (SecurityReport) -> Unit
) {
    val cyber = LocalCyberColors.current
    val context = LocalContext.current
    var selectedLanguage by remember { mutableStateOf("JavaScript") }
    var codeInput by remember { mutableStateOf(sampleVulnerableSnippet) }
    var fileLoadError by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                fileLoadError = null
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!text.isNullOrBlank()) {
                    codeInput = text.take(20_000)
                }
            } catch (e: Exception) {
                fileLoadError = e.localizedMessage ?: "Unable to read selected file."
            }
        }
    }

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
                    Icon(Icons.Default.Code, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Gemini AI Code Security Analyzer", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Paste or open a source file to inspect for hardcoded secrets, injection flaws, auth gaps, and weak crypto. AI review assists static review and does not guarantee 100% coverage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    supportedLanguages.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it },
                    label = { Text("$selectedLanguage Source Code") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("code_analyzer_input")
                )

                if (fileLoadError != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(fileLoadError!!, style = MaterialTheme.typography.bodySmall, color = cyber.critical)
                }

                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { filePicker.launch(arrayOf("text/*", "application/json", "application/javascript")) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Load File")
                    }
                    Button(
                        onClick = { onAnalyzeCode(codeInput, selectedLanguage) },
                        enabled = analysisState !is UiState.Loading && codeInput.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("code_analyze_button")
                    ) {
                        if (analysisState is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text("Analyzing...")
                        } else {
                            Text("Analyze Code")
                        }
                    }
                }
            }
        }

        when (analysisState) {
            is UiState.Error -> {
                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                        Text(analysisState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            is UiState.Success -> {
                val res = analysisState.data
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Review Summary", style = MaterialTheme.typography.titleMedium)
                            SeverityBadge(res.overallRisk)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(res.summary, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(res.disclaimer, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                val findingMaps = res.findings.map { f ->
                                    mapOf(
                                        "title" to f.title,
                                        "severity" to f.severity,
                                        "evidence" to f.vulnerableSnippet.take(240),
                                        "recommendation" to f.recommendedFix.take(240)
                                    )
                                }
                                onSaveReport(
                                    SecurityReport(
                                        projectName = "$selectedLanguage Code Security Review",
                                        scope = "Gemini AI Static Code Review ($selectedLanguage)",
                                        authorizationConfirmed = true,
                                        summary = res.summary,
                                        resultType = "UNVERIFIED",
                                        findings = findingMaps,
                                        remediationChecklist = res.findings.map { it.recommendedFix }.distinct().take(20),
                                        criticalCount = res.findings.count { it.severity == "Critical" }.toLong(),
                                        highCount = res.findings.count { it.severity == "High" }.toLong(),
                                        mediumCount = res.findings.count { it.severity == "Medium" }.toLong(),
                                        lowCount = res.findings.count { it.severity == "Low" }.toLong(),
                                        infoCount = res.findings.count { it.severity == "Informational" }.toLong()
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Code Review Report")
                        }
                    }
                }

                items(res.findings) { f ->
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(f.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            SeverityBadge(f.severity)
                        }
                        if (f.vulnerableSnippet.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(8.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    f.vulnerableSnippet,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cyber.critical,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(f.explanation, style = MaterialTheme.typography.bodySmall)
                        if (f.securityImpact.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text("Impact: ${f.securityImpact}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Recommended Fix: ${f.recommendedFix}", style = MaterialTheme.typography.bodySmall, color = cyber.accentGreen)
                        if (f.secureCodeExample.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Surface(shape = RoundedCornerShape(8.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    f.secureCodeExample,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cyber.terminalText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
            else -> {}
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
