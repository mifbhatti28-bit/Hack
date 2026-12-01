package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ReportExporter
import com.example.data.AiResponseMode
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.UiState
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.MarkdownMessageContent
import com.example.ui.theme.LocalCyberColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    sessionsState: UiState<List<ChatSession>>,
    activeSessionId: String?,
    messages: List<ChatMessage>,
    streamingText: String?,
    isBusy: Boolean,
    errorText: String?,
    defaultLanguage: String,
    preferredModel: String,
    onSelectSession: (String?) -> Unit,
    onNewSession: (AiResponseMode, String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onSendMessage: (String, AiResponseMode, String) -> Unit
) {
    val cyber = LocalCyberColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedMode by remember { mutableStateOf(AiResponseMode.DEFENSIVE) }
    var language by remember(defaultLanguage) { mutableStateOf(defaultLanguage) }
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + (if (streamingText != null) 1 else 0)
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // Top Toolbar: New Chat, History, Language, Download Report
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = cyber.accentGreen)
                Spacer(Modifier.width(6.dp))
                Column {
                    Text("Gemini AI Assistant", style = MaterialTheme.typography.titleMedium)
                    Text(preferredModel, style = MaterialTheme.typography.labelSmall, color = cyber.accentBlue)
                }
            }
            Row {
                IconButton(onClick = { showHistorySheet = true }) {
                    Icon(Icons.Default.History, contentDescription = "Conversation history")
                }
                IconButton(onClick = { onNewSession(selectedMode, language) }) {
                    Icon(Icons.Default.AddComment, contentDescription = "New conversation")
                }
                if (activeSessionId != null) {
                    IconButton(onClick = { onDeleteSession(activeSessionId) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear conversation")
                    }
                }
                if (messages.isNotEmpty()) {
                    IconButton(onClick = {
                        val md = buildString {
                            appendLine("# CYBER AI PRO — AI Assistant Report")
                            appendLine("Model: $preferredModel | Mode: ${selectedMode.label} | Language: $language")
                            appendLine()
                            messages.forEach { m ->
                                appendLine("## ${if (m.role == "model") "Cyber AI Pro" else "Operator"}")
                                appendLine(m.content)
                                appendLine()
                            }
                        }
                        ReportExporter.shareTextFile(
                            context,
                            "cyber_ai_chat_${System.currentTimeMillis()}.md",
                            md,
                            "text/markdown",
                            "Export AI Assistant Report"
                        )
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Download chat report")
                    }
                }
            }
        }

        // Mode & Language Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = language == "en",
                onClick = { language = "en" },
                label = { Text("English") }
            )
            FilterChip(
                selected = language == "ur",
                onClick = { language = "ur" },
                label = { Text("اردو (Urdu)") }
            )
            AiResponseMode.entries.forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode },
                    label = { Text(mode.label.removeSuffix(" Mode")) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Messages Area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && streamingText == null) {
                item {
                    CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Authorized Ethical Cybersecurity Assistant", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Ask me to explain networking protocols, Linux commands, OWASP Top 10 defenses, TLS hardening, or generate security checklists in English or Urdu.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        val starters = listOf(
                            "Explain how TLS 1.3 handshake prevents downgrade attacks",
                            "Create a defensive OWASP API security checklist",
                            "Explain Linux chmod 600 vs 755 and least privilege",
                            "What is the difference between SQLi and XSS?"
                        )
                        starters.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                onClick = { onSendMessage(prompt, selectedMode, language) }
                            ) {
                                Text(
                                    prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cyber.accentBlue,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.role}_${it.content.hashCode()}" } }) { msg ->
                val isModel = msg.role == "model"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isModel) cyber.glassBackground else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (isModel) cyber.accentBlue.copy(alpha = 0.35f) else cyber.accentGreen.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isModel) "CYBER AI PRO • ${msg.mode}" else "OPERATOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isModel) cyber.accentBlue else cyber.accentGreen,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { clipboard.setText(AnnotatedString(msg.content)) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy message", modifier = Modifier.size(15.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        if (isModel) {
                            MarkdownMessageContent(msg.content)
                        } else {
                            Text(msg.content, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            if (streamingText != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cyber.glassBackground,
                        border = BorderStroke(1.dp, cyber.accentGreen.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("STREAMING RESPONSE...", style = MaterialTheme.typography.labelSmall, color = cyber.accentGreen)
                            }
                            Spacer(Modifier.height(6.dp))
                            MarkdownMessageContent(streamingText.ifEmpty { "Thinking..." })
                        }
                    }
                }
            }
        }

        if (errorText != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(if (language == "ur") "سیکیورٹی سوال لکھیں..." else "Ask ethical hacking or defense question...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                maxLines = 4,
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isBusy || inputText.isBlank()) MaterialTheme.colorScheme.surfaceVariant else cyber.accentGreen,
                onClick = {
                    if (!isBusy && inputText.isNotBlank()) {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend, selectedMode, language)
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .testTag("ai_chat_send_button")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send prompt",
                            tint = if (inputText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Conversation History", style = MaterialTheme.typography.titleLarge)
                val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
                if (sessions.isEmpty()) {
                    Text("No saved sessions yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    sessions.forEach { s ->
                        CyberGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onSelectSession(s.id)
                                showHistorySheet = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${s.mode} • ${s.messageCount} msgs", style = MaterialTheme.typography.labelSmall, color = cyber.accentBlue)
                                }
                                IconButton(onClick = { onDeleteSession(s.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete session")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
