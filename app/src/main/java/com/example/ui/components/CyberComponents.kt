package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.onGoogleSignInClicked
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors

@Composable
fun CyberGlassCard(
    modifier: Modifier = Modifier,
    glowAccent: Color = LocalCyberColors.current.glowingBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cyber = LocalCyberColors.current
    val shape = RoundedCornerShape(16.dp)
    val cardModifier = modifier
        .clip(shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = cyber.glassBackground,
        tonalElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(glowAccent, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun AnimatedStatusPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val cyber = LocalCyberColors.current
    val transition = rememberInfiniteTransition(label = "soc_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    val dotColor by transition.animateColor(
        initialValue = cyber.accentGreen,
        targetValue = cyber.accentBlue,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse),
        label = "pulse_color"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = cyber.accentGreen.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, cyber.accentGreen.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(pulseAlpha)
                    .background(dotColor, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = cyber.accentGreen
            )
        }
    }
}

@Composable
fun SeverityBadge(severity: String, modifier: Modifier = Modifier) {
    val cyber = LocalCyberColors.current
    val color = when (severity.lowercase()) {
        "critical" -> cyber.critical
        "high" -> cyber.high
        "medium" -> cyber.medium
        "low" -> cyber.low
        else -> cyber.info
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = severity.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ClassificationBadge(classification: String, modifier: Modifier = Modifier) {
    val cyber = LocalCyberColors.current
    val (label, color) = when (classification.uppercase()) {
        "SIMULATED" -> "SIMULATED TRAINING" to cyber.medium
        "VERIFIED" -> "VERIFIED CHECK" to cyber.accentGreen
        else -> "UNVERIFIED OBSERVATION" to cyber.accentBlue
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SeverityDistributionChart(
    critical: Int,
    high: Int,
    medium: Int,
    low: Int,
    info: Int,
    modifier: Modifier = Modifier
) {
    val cyber = LocalCyberColors.current
    val entries = listOf(
        Triple("CRIT", critical, cyber.critical),
        Triple("HIGH", high, cyber.high),
        Triple("MED", medium, cyber.medium),
        Triple("LOW", low, cyber.low),
        Triple("INFO", info, cyber.info)
    )
    val maxVal = (entries.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val slotWidth = size.width / entries.size
            val barWidth = slotWidth * 0.48f
            val maxBarHeight = size.height - 12f
            entries.forEachIndexed { idx, (_, count, color) ->
                val ratio = count.toFloat() / maxVal.toFloat()
                val h = (maxBarHeight * ratio).coerceAtLeast(if (count > 0) 10f else 4f)
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                val y = size.height - h
                drawRoundRect(
                    color = color.copy(alpha = 0.2f),
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            entries.forEach { (label, count, color) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(count.toString(), style = MaterialTheme.typography.labelLarge, color = color)
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun MarkdownMessageContent(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val segments = remember(markdown) { parseMarkdownSegments(markdown) }
    val clipboard = LocalClipboardManager.current
    val cyber = LocalCyberColors.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        segments.forEach { seg ->
            when (seg) {
                is MdSegment.CodeBlock -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cyber.terminalBackground,
                        border = BorderStroke(1.dp, cyber.accentBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(cyber.accentBlue.copy(alpha = 0.1f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = seg.language.ifBlank { "code" }.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cyber.accentBlue
                                )
                                IconButton(
                                    onClick = { clipboard.setText(AnnotatedString(seg.code)) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = "Copy code",
                                        tint = cyber.accentGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = seg.code,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = cyber.terminalText,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }
                    }
                }
                is MdSegment.Heading -> {
                    Text(
                        text = seg.text,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cyber.accentGreen
                    )
                }
                is MdSegment.Paragraph -> {
                    Text(
                        text = seg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private sealed interface MdSegment {
    data class Heading(val text: String) : MdSegment
    data class Paragraph(val text: String) : MdSegment
    data class CodeBlock(val language: String, val code: String) : MdSegment
}

private fun parseMarkdownSegments(input: String): List<MdSegment> {
    val result = mutableListOf<MdSegment>()
    val lines = input.lines()
    var inCode = false
    var codeLang = ""
    val codeBuf = StringBuilder()
    val textBuf = StringBuilder()

    fun flushText() {
        val txt = textBuf.toString().trim()
        if (txt.isNotEmpty()) {
            txt.lines().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ")) {
                    result += MdSegment.Heading(trimmed.trimStart('#', ' '))
                } else if (trimmed.isNotEmpty()) {
                    result += MdSegment.Paragraph(trimmed.replace("**", ""))
                }
            }
        }
        textBuf.clear()
    }

    for (line in lines) {
        if (line.trimStart().startsWith("```")) {
            if (!inCode) {
                flushText()
                inCode = true
                codeLang = line.trimStart().removePrefix("```").trim()
                codeBuf.clear()
            } else {
                result += MdSegment.CodeBlock(codeLang, codeBuf.toString().trimEnd())
                inCode = false
                codeLang = ""
            }
        } else if (inCode) {
            codeBuf.appendLine(line)
        } else {
            textBuf.appendLine(line)
        }
    }
    if (inCode && codeBuf.isNotEmpty()) {
        result += MdSegment.CodeBlock(codeLang, codeBuf.toString().trimEnd())
    }
    flushText()
    return result
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .testTag("google_sign_in_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(10.dp))
            Text("Authenticating...")
        } else {
            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("Sign in with Google", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}
