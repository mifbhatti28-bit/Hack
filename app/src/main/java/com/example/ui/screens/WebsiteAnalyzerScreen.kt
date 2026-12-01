package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SecurityReport
import com.example.data.SecurityToolsEngine
import com.example.data.WebsiteAuditResult
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors
import kotlinx.coroutines.launch

@Composable
fun WebsiteAnalyzerScreen(
    onSaveReport: (SecurityReport) -> Unit,
    onLogHistory: (tool: String, target: String, summary: String, severity: String, simulated: Boolean) -> Unit
) {
    val cyber = LocalCyberColors.current
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("https://example.com") }
    var authorized by remember { mutableStateOf(false) }
    var isScanning by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var auditResult by remember { mutableStateOf<WebsiteAuditResult?>(null) }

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
                    Icon(Icons.Default.Security, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Passive Website Security Analyzer", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Performs passive HTTPS, TLS certificate, HTTP security header, and cookie attribute checks on public domains you own or have explicit permission to assess. Localhost and private IP ranges are blocked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Authorized Public Website URL") },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("website_url_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = authorized,
                        onCheckedChange = { authorized = it },
                        modifier = Modifier.testTag("website_auth_checkbox")
                    )
                    Text(
                        "I confirm I own this domain or hold written authorization for passive HTTP/TLS inspection.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        scope.launch {
                            isScanning = true
                            errorMessage = null
                            try {
                                val res = SecurityToolsEngine.analyzeWebsitePassively(urlInput)
                                auditResult = res
                                val topSeverity = res.findings.firstOrNull()?.severity ?: "Informational"
                                onLogHistory(
                                    "Website Analyzer",
                                    res.host,
                                    "HTTP ${res.httpStatusCode ?: "N/A"} | TLS: ${res.tlsProtocol} | ${res.findings.size} note(s)",
                                    topSeverity,
                                    false
                                )
                            } catch (e: Exception) {
                                errorMessage = e.localizedMessage ?: "Passive check failed."
                            } finally {
                                isScanning = false
                            }
                        }
                    },
                    enabled = authorized && !isScanning && urlInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("website_analyze_button")
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Inspecting TLS & Headers...")
                    } else {
                        Text("Run Passive Security Audit")
                    }
                }
                if (isScanning) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = cyber.accentGreen)
                }
            }
        }

        if (errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        val res = auditResult
        if (res != null) {
            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Overall Assessment", style = MaterialTheme.typography.titleMedium)
                        ClassificationBadge("VERIFIED")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(res.overallAssessment, style = MaterialTheme.typography.bodyMedium, color = cyber.accentGreen)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "URL: ${res.normalizedUrl}\nResolved IP: ${res.resolvedIp} | Status: ${res.httpStatusCode ?: "Not tested"}\nHTTPS: ${res.httpsAvailable}\nChecked: ${res.checkedAt}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val findingsMaps = res.findings.map { f ->
                                mapOf(
                                    "title" to f.title,
                                    "severity" to f.severity,
                                    "evidence" to f.evidence,
                                    "recommendation" to f.recommendation
                                )
                            }
                            onSaveReport(
                                SecurityReport(
                                    projectName = "Website Audit: ${res.host}",
                                    scope = "${res.normalizedUrl} (Passive TLS & HTTP Header Audit)",
                                    authorizationConfirmed = authorized,
                                    summary = res.overallAssessment,
                                    resultType = "VERIFIED",
                                    findings = findingsMaps,
                                    remediationChecklist = res.checklist,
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
                        Text("Save Verified Security Report")
                    }
                }
            }

            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = cyber.accentBlue.copy(alpha = 0.45f)) {
                    Text("TLS & Certificate Telemetry", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                    Spacer(Modifier.height(6.dp))
                    Text("TLS Protocol: ${res.tlsProtocol}", style = MaterialTheme.typography.bodySmall)
                    Text("Cipher Suite: ${res.tlsCipher}", style = MaterialTheme.typography.bodySmall)
                    Text("Subject: ${res.certSubject}", style = MaterialTheme.typography.bodySmall)
                    Text("Issuer: ${res.certIssuer}", style = MaterialTheme.typography.bodySmall)
                    Text("Expiration: ${res.certExpiry}", style = MaterialTheme.typography.bodySmall, color = cyber.accentGreen)
                    Spacer(Modifier.height(6.dp))
                    Text("Public Tech Banner: ${res.serverTechInfo}", style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("HTTP Security Headers", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    res.headerStatuses.forEach { hdr ->
                        val present = hdr.status == "Present"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (present) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = hdr.status,
                                tint = if (present) cyber.accentGreen else cyber.medium,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${hdr.name}: ${hdr.status}", style = MaterialTheme.typography.titleSmall)
                                Text(hdr.value, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Cookie Security Attributes", style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue)
                    res.cookieNotes.forEach { note ->
                        Text("• $note", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Text("Findings & Remediation (${res.findings.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(res.findings) { f ->
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(f.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        SeverityBadge(f.severity)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Evidence: ${f.evidence}", style = MaterialTheme.typography.bodySmall, color = cyber.accentBlue)
                    Spacer(Modifier.height(4.dp))
                    Text(f.explanation, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text("Recommended Fix: ${f.recommendation}", style = MaterialTheme.typography.bodySmall, color = cyber.accentGreen)
                }
            }

            item {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Remediation Checklist", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    res.checklist.forEach { item ->
                        Text("[ ] $item", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
