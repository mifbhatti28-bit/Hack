package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LinuxSandbox
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors
import kotlinx.coroutines.launch

private data class TerminalLine(
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false
)

@Composable
fun LinuxTerminalScreen(
    onExplainWithAi: suspend (command: String, output: String) -> Result<String>
) {
    val cyber = LocalCyberColors.current
    val scope = rememberCoroutineScope()
    val sandbox = remember { LinuxSandbox() }
    val lines = remember {
        mutableStateListOf(
            TerminalLine("CYBER AI PRO — Sandboxed Linux Training Shell v1.0"),
            TerminalLine("Type 'help' for safe simulated commands. Host OS commands are isolated.")
        )
    }
    val history = remember { mutableStateListOf<String>() }
    var commandInput by remember { mutableStateOf("") }
    var lastCommand by remember { mutableStateOf("ls -la") }
    var lastOutput by remember { mutableStateOf("") }
    var aiExplanation by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }

    val cursorAnim = rememberInfiniteTransition(label = "cursor")
    val cursorAlpha by cursorAnim.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "cursor_blink"
    )

    fun runCommand(cmdRaw: String) {
        val cmd = cmdRaw.trim()
        if (cmd.isEmpty()) return
        val prompt = "operator@cyber-lab:${sandbox.getPromptPath()}$ $cmd"
        history.add(0, cmd)
        val (out, isErr) = sandbox.execute(cmd)
        if (out == "__CLEAR__") {
            lines.clear()
        } else {
            lines += TerminalLine(prompt, isCommand = true)
            if (out.isNotEmpty()) lines += TerminalLine(out, isError = isErr)
        }
        lastCommand = cmd
        lastOutput = out
        commandInput = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClassificationBadge("SIMULATED")
            Row {
                AssistChip(
                    onClick = {
                        scope.launch {
                            aiLoading = true
                            val res = onExplainWithAi(lastCommand, lastOutput)
                            aiExplanation = res.getOrElse { it.localizedMessage ?: "Failed to get AI explanation." }
                            aiLoading = false
                        }
                    },
                    label = { Text(if (aiLoading) "Explaining..." else "Explain with Gemini") },
                    leadingIcon = {
                        if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
                IconButton(onClick = { lines.clear() }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear terminal")
                }
            }
        }

        // Quick exercise commands
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("help", "pwd", "ls -la", "cat readme.txt", "cd /var/log", "cat auth.log", "uname -a", "find / -name *.conf").forEach { ex ->
                AssistChip(
                    onClick = { runCommand(ex) },
                    label = { Text(ex, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        if (aiExplanation != null) {
            CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = cyber.accentBlue.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Gemini Command Explanation ($lastCommand)", style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue)
                    Surface(onClick = { aiExplanation = null }, shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text("Dismiss", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(aiExplanation!!, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Terminal Console Surface (Obsidian Black + Neon Green Monospace)
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = cyber.terminalBackground,
            border = BorderStroke(1.dp, cyber.accentGreen.copy(alpha = 0.45f))
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(lines) { line ->
                    Text(
                        text = line.text,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            line.isError -> cyber.critical
                            line.isCommand -> cyber.accentBlue
                            else -> cyber.terminalText
                        }
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "operator@cyber-lab:${sandbox.getPromptPath()}$ ",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = cyber.accentBlue
                        )
                        Text(
                            text = "█",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = cyber.terminalText,
                            modifier = Modifier.alpha(cursorAlpha)
                        )
                    }
                }
            }
        }

        // Command Input + History recall
        if (history.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                history.distinct().take(6).forEach { prev ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        onClick = { commandInput = prev }
                    ) {
                        Text(prev, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = commandInput,
                onValueChange = { commandInput = it },
                placeholder = { Text("Enter Linux command (e.g. ls -la)", fontFamily = JetBrainsMonoFontFamily) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cyber.accentGreen,
                    focusedTextColor = cyber.terminalText
                ),
                modifier = Modifier
                    .weight(1f)
                    .background(cyber.terminalBackground, RoundedCornerShape(12.dp))
                    .testTag("terminal_input"),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = cyber.accentGreen,
                onClick = { runCommand(commandInput) },
                modifier = Modifier
                    .size(52.dp)
                    .testTag("terminal_run_button")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Execute command", tint = Color.Black)
                }
            }
        }
    }
}
