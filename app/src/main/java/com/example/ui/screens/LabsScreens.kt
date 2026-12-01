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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Http
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InjectionLabsEngine
import com.example.data.SqlSimulationOutcome
import com.example.data.WifiAcademyData
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors

@Composable
fun SqlInjectionLabScreen() {
    val cyber = LocalCyberColors.current
    var username by remember { mutableStateOf("' OR '1'='1") }
    var password by remember { mutableStateOf("anything") }
    var useParameterized by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<SqlSimulationOutcome?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = cyber.accentGreen)
                        Spacer(Modifier.width(8.dp))
                        Text("SQL Injection Interactive Lab", style = MaterialTheme.typography.titleMedium)
                    }
                    ClassificationBadge("SIMULATED")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Isolated local training simulator comparing unsafe SQL string concatenation against parameterized PreparedStatements. No external database is touched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (useParameterized) "Defense Mode: Parameterized Query" else "Training Mode: Vulnerable Concatenation",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (useParameterized) cyber.accentGreen else cyber.critical
                    )
                    Switch(checked = useParameterized, onCheckedChange = { useParameterized = it })
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Simulated Login Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Simulated Password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            username = "' OR '1'='1"
                            password = "x"
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Load Test Payload") }
                    Button(
                        onClick = { outcome = InjectionLabsEngine.simulateSqlLogin(username, password, useParameterized) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Run Simulation") }
                }
            }
        }

        outcome?.let { res ->
            item {
                CyberGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowAccent = if (useParameterized) cyber.accentGreen.copy(alpha = 0.6f) else cyber.critical.copy(alpha = 0.6f)
                ) {
                    Text(
                        if (res.authenticated) "SIMULATED RESULT: LOGIN BYPASSED / GRANTED" else "SIMULATED RESULT: ACCESS DENIED",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (!res.authenticated && useParameterized) cyber.accentGreen else if (res.authenticated && !useParameterized) cyber.critical else cyber.accentBlue
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            res.queryExecuted,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = cyber.terminalText,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(res.explanation, style = MaterialTheme.typography.bodySmall)
                    if (res.returnedRows.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Simulated Rows Returned:", style = MaterialTheme.typography.labelLarge, color = cyber.accentBlue)
                        res.returnedRows.forEach { row ->
                            Text("• $row", fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Secure Implementation Comparison", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        """
                        // ❌ VULNERABLE:
                        val sql = "SELECT * FROM users WHERE name = '" + userInput + "'"

                        // ✅ SECURE PARAMETERIZED QUERY:
                        val ps = conn.prepareStatement("SELECT * FROM users WHERE name = ?")
                        ps.setString(1, userInput)
                        """.trimIndent(),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = cyber.terminalText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun XssSecurityLabScreen() {
    val cyber = LocalCyberColors.current
    var userInput by remember { mutableStateOf("<img src=x onerror=alert('XSS')>") }
    var safeEncoding by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf(InjectionLabsEngine.simulateXssRender("<img src=x onerror=alert('XSS')>", false)) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Http, contentDescription = null, tint = cyber.accentBlue)
                        Spacer(Modifier.width(8.dp))
                        Text("Cross-Site Scripting (XSS) Lab", style = MaterialTheme.typography.titleMedium)
                    }
                    ClassificationBadge("SIMULATED")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Demonstrates safely in Kotlin why raw HTML sinks allow script injection and how contextual output encoding + CSP neutralize it. No script is ever executed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (safeEncoding) "Safe Output Encoding + CSP ON" else "Vulnerable innerHTML Sink ON",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (safeEncoding) cyber.accentGreen else cyber.critical
                    )
                    Switch(
                        checked = safeEncoding,
                        onCheckedChange = {
                            safeEncoding = it
                            outcome = InjectionLabsEngine.simulateXssRender(userInput, it)
                        }
                    )
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = userInput,
                    onValueChange = { userInput = it },
                    label = { Text("Simulated Untrusted Input") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { outcome = InjectionLabsEngine.simulateXssRender(userInput, safeEncoding) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Simulate Output Handling")
                }
            }
        }

        item {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = if (outcome.scriptDetected) cyber.critical.copy(alpha = 0.6f) else cyber.accentGreen.copy(alpha = 0.6f)
            ) {
                Text("Simulated DOM Output", style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue)
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        outcome.rawHtmlOrEscaped,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = cyber.terminalText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Rendered Result: ${outcome.renderedPreview}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(outcome.explanation, style = MaterialTheme.typography.bodySmall)
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Defense-in-Depth: Output Encoding & CSP", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                Spacer(Modifier.height(6.dp))
                Text(
                    "1. Use safe framework bindings (React JSX {}, Compose Text(), DOM textContent) instead of innerHTML or dangerouslySetInnerHTML.\n" +
                        "2. Validate URLs in href/src to allow only https:// or http:// (block javascript: and data:).\n" +
                        "3. Enforce Content-Security-Policy: default-src 'self'; script-src 'self'; object-src 'none'.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun WifiSecurityAcademyScreen() {
    val cyber = LocalCyberColors.current
    val checklistState = remember { mutableStateMapOf<Int, Boolean>() }
    val quizAnswers = remember { mutableStateMapOf<Int, Int>() }
    var quizScore by remember { mutableStateOf<Int?>(null) }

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
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Wi-Fi Security Academy", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Defensive wireless architecture, WPA3 encryption, router hardening, and guest segmentation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(WifiAcademyData.topics) { (title, desc) ->
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(desc, style = MaterialTheme.typography.bodySmall)
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                val checkedCount = WifiAcademyData.checklistItems.indices.count { checklistState[it] == true }
                Text("Router Security Hardening Checklist ($checkedCount/${WifiAcademyData.checklistItems.size})", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                Spacer(Modifier.height(6.dp))
                WifiAcademyData.checklistItems.forEachIndexed { idx, item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = checklistState[idx] == true, onCheckedChange = { checklistState[idx] = it })
                        Text(item, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Wi-Fi Security Quiz", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                Spacer(Modifier.height(8.dp))
                WifiAcademyData.quiz.forEachIndexed { qIdx, q ->
                    Text("${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                    q.options.forEachIndexed { oIdx, opt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = quizAnswers[qIdx] == oIdx, onClick = { quizAnswers[qIdx] = oIdx })
                            Text(opt, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (quizScore != null) {
                        val ok = quizAnswers[qIdx] == q.correctIndex
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = if (ok) cyber.accentGreen else MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val correct = WifiAcademyData.quiz.indices.count { quizAnswers[it] == WifiAcademyData.quiz[it].correctIndex }
                        quizScore = ((correct.toFloat() / WifiAcademyData.quiz.size) * 100).toInt()
                    },
                    enabled = quizAnswers.size == WifiAcademyData.quiz.size,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Check Wi-Fi Quiz")
                }
                if (quizScore != null) {
                    Spacer(Modifier.height(6.dp))
                    Text("Score: $quizScore%", style = MaterialTheme.typography.titleSmall, color = cyber.accentGreen)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
