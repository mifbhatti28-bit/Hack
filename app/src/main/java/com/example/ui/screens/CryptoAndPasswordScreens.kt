package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.SecurityToolsEngine
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors
import kotlin.math.roundToInt

@Composable
fun PasswordSecurityScreen() {
    val cyber = LocalCyberColors.current
    val clipboard = LocalClipboardManager.current
    // Ephemeral state only — never logged, never stored, never transmitted
    var passwordInput by remember { mutableStateOf("") }
    var revealInput by remember { mutableStateOf(false) }
    val analysis = remember(passwordInput) { SecurityToolsEngine.analyzePasswordLocally(passwordInput) }

    var genLength by remember { mutableIntStateOf(18) }
    var includeSymbols by remember { mutableStateOf(true) }
    var includeDigits by remember { mutableStateOf(true) }
    var generatedPassword by remember {
        mutableStateOf(SecurityToolsEngine.generateSecurePassword(18, includeSymbols = true, includeDigits = true))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = cyber.accentGreen.copy(alpha = 0.55f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("100% Local Privacy Guarantee", style = MaterialTheme.typography.titleSmall, color = cyber.accentGreen)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Password analysis runs strictly in local device memory. Inputs are NEVER sent to Gemini, never logged, and never persisted to Firestore or local storage.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Password, contentDescription = null, tint = cyber.accentBlue)
                    Spacer(Modifier.width(8.dp))
                    Text("Password Strength Meter", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text("Enter password to test locally") },
                    visualTransformation = if (revealInput) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { revealInput = !revealInput }) {
                            Icon(
                                if (revealInput) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_checker_input")
                )
                Spacer(Modifier.height(10.dp))

                val barColor = when {
                    analysis.scoreOutOf100 < 35 -> cyber.critical
                    analysis.scoreOutOf100 < 60 -> cyber.medium
                    analysis.scoreOutOf100 < 82 -> cyber.accentBlue
                    else -> cyber.accentGreen
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Strength: ${analysis.label}", style = MaterialTheme.typography.titleSmall, color = barColor, fontWeight = FontWeight.Bold)
                    Text("${analysis.scoreOutOf100}/100 • ~${analysis.estimatedEntropyBits} bits", style = MaterialTheme.typography.labelLarge, color = barColor)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { analysis.scoreOutOf100 / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = barColor
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    "Length: ${analysis.length} | Lower: ${analysis.hasLower} | Upper: ${analysis.hasUpper} | Digits: ${analysis.hasDigit} | Symbols: ${analysis.hasSymbol}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                analysis.warningMessage?.let { warn ->
                    Spacer(Modifier.height(6.dp))
                    Text("Warning: $warn", style = MaterialTheme.typography.bodySmall, color = cyber.critical)
                }

                Spacer(Modifier.height(8.dp))
                Text("Recommendations:", style = MaterialTheme.typography.titleSmall)
                analysis.recommendations.forEach { rec ->
                    Text("• $rec", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Cryptographic Password Generator (SecureRandom)", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                Spacer(Modifier.height(8.dp))
                Text("Length: $genLength characters", style = MaterialTheme.typography.titleSmall)
                Slider(value = genLength.toFloat(), onValueChange = { genLength = it.roundToInt() }, valueRange = 12f..32f)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Include Digits (0-9)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = includeDigits, onCheckedChange = { includeDigits = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Include Symbols (!@#...)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = includeSymbols, onCheckedChange = { includeSymbols = it })
                }

                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            generatedPassword,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cyber.terminalText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { clipboard.setText(AnnotatedString(generatedPassword)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy generated password", tint = cyber.accentBlue)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        generatedPassword = SecurityToolsEngine.generateSecurePassword(genLength, includeSymbols, includeDigits)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate New Password")
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private enum class CryptoOp(val label: String) {
    SHA256("SHA-256"),
    SHA512("SHA-512"),
    B64_ENC("Base64 Enc"),
    B64_DEC("Base64 Dec"),
    URL_ENC("URL Enc"),
    URL_DEC("URL Dec"),
    HEX_ENC("To Hex"),
    HEX_DEC("From Hex")
}

@Composable
fun CryptographyToolsScreen() {
    val cyber = LocalCyberColors.current
    val clipboard = LocalClipboardManager.current
    var inputText by remember { mutableStateOf("Cyber AI Pro Security Lab") }
    var selectedOp by remember { mutableStateOf(CryptoOp.SHA256) }
    var outputText by remember { mutableStateOf(SecurityToolsEngine.sha256("Cyber AI Pro Security Lab")) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var randomToken by remember { mutableStateOf(SecurityToolsEngine.generateSecureToken(24)) }

    fun executeOp(op: CryptoOp, txt: String) {
        try {
            errorText = null
            outputText = when (op) {
                CryptoOp.SHA256 -> SecurityToolsEngine.sha256(txt)
                CryptoOp.SHA512 -> SecurityToolsEngine.sha512(txt)
                CryptoOp.B64_ENC -> SecurityToolsEngine.base64Encode(txt)
                CryptoOp.B64_DEC -> SecurityToolsEngine.base64Decode(txt)
                CryptoOp.URL_ENC -> SecurityToolsEngine.urlEncode(txt)
                CryptoOp.URL_DEC -> SecurityToolsEngine.urlDecode(txt)
                CryptoOp.HEX_ENC -> SecurityToolsEngine.toHex(txt)
                CryptoOp.HEX_DEC -> SecurityToolsEngine.fromHex(txt)
            }
        } catch (e: Exception) {
            errorText = e.localizedMessage ?: "Conversion error."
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
                    Icon(Icons.Default.EnhancedEncryption, contentDescription = null, tint = cyber.accentGreen)
                    Spacer(Modifier.width(8.dp))
                    Text("Local Cryptography & Encoding Toolkit", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        executeOp(selectedOp, it)
                    },
                    label = { Text("Input Text") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CryptoOp.entries.forEach { op ->
                        FilterChip(
                            selected = selectedOp == op,
                            onClick = {
                                selectedOp = op
                                executeOp(op, inputText)
                            },
                            label = { Text(op.label) }
                        )
                    }
                }
                if (selectedOp == CryptoOp.B64_ENC || selectedOp == CryptoOp.B64_DEC) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Note: Base64 is a data encoding format for safe text transport — it is NOT encryption and provides zero secrecy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cyber.medium
                    )
                }
                if (errorText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = cyber.critical)
                }
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            outputText,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = cyber.terminalText,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { clipboard.setText(AnnotatedString(outputText)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy output", tint = cyber.accentBlue)
                        }
                    }
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("CSPRNG Secure Token Generator (192-bit)", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = cyber.terminalBackground, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(randomToken, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.bodySmall, color = cyber.terminalText, modifier = Modifier.weight(1f))
                        IconButton(onClick = { clipboard.setText(AnnotatedString(randomToken)) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy token", tint = cyber.accentGreen)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { randomToken = SecurityToolsEngine.generateSecureToken(24) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate New Random Token")
                }
            }
        }

        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Encoding vs Hashing vs Encryption & Digital Signatures", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                Spacer(Modifier.height(6.dp))
                Text(
                    "• Encoding (Base64, URL, Hex): Transforms format for compatibility. Trivially reversible without a key — NEVER security.\n" +
                        "• Hashing (SHA-256, SHA-512): One-way fixed-length digest verifying file/data integrity.\n" +
                        "• Encryption (AES-GCM, RSA): Reversible ONLY with secret/private keys to guarantee confidentiality.\n" +
                        "• Digital Signatures (ECDSA, Ed25519): Private key signs a hash; public key proves authenticity and non-repudiation.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
