package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "AiRepository"

enum class AiResponseMode(val label: String, val directive: String) {
    BEGINNER(
        "Beginner Mode",
        "Use clear, approachable analogies, avoid unexplained jargon, and walk step-by-step from fundamentals."
    ),
    PROFESSIONAL(
        "Professional Mode",
        "Write concise, industry-standard security engineering guidance referencing OWASP, NIST, and production remediation patterns."
    ),
    RESEARCH(
        "Advanced Security Research Mode",
        "Provide deep technical protocol, architecture, threat-modeling, and root-cause defensive analysis suitable for security researchers."
    ),
    DEFENSIVE(
        "Defensive Security Mode",
        "Prioritize hardening checklists, secure coding fixes, detection rules, least-privilege controls, and blue-team mitigation."
    ),
    TUTOR(
        "Learning Tutor Mode",
        "Teach interactively: explain the core concept, give a safe defensive example, and end with a quick check-your-understanding question."
    )
}

data class CodeFinding(
    val title: String,
    val severity: String,
    val vulnerableSnippet: String,
    val explanation: String,
    val securityImpact: String,
    val recommendedFix: String,
    val secureCodeExample: String
)

data class CodeAnalysisResult(
    val overallRisk: String,
    val summary: String,
    val findings: List<CodeFinding>,
    val disclaimer: String
)

class AiRepository {
    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()

    private fun getChatModel(modelName: String, mode: AiResponseMode, language: String): GenerativeModel {
        val safeModel = if (modelName in UserSettings.SUPPORTED_GEMINI_MODELS) modelName else "gemini-3.8-flash"
        val langInstruction = if (language == "ur") {
            "Respond in clear, natural Urdu (with standard technical cybersecurity terms and code blocks in English/monospace where appropriate)."
        } else {
            "Respond in clear English."
        }
        val sysPrompt = """
            You are CYBER AI PRO, an ethical cybersecurity educator and defensive security advisor.
            Mode: ${mode.label}. ${mode.directive}
            Language: $langInstruction
            Safety Rules (Mandatory):
            - Strictly distinguish authorized security testing from unauthorized access.
            - NEVER provide operational instructions, exploit payloads, or tools for credential theft, malware, ransomware, phishing, unauthorized exploitation, stealth/persistence, or attacking third-party systems.
            - When asked about offensive topics, provide high-level conceptual explanations, safe isolated lab demonstrations, and defensive mitigations.
            - Use clean Markdown headings, bullet points, and fenced code blocks with language tags.
        """.trimIndent()
        val key = "$safeModel|${mode.name}|$language"
        return modelCache.getOrPut(key) {
            Firebase.ai.generativeModel(
                modelName = safeModel,
                systemInstruction = content { text(sysPrompt) }
            )
        }
    }

    private val codeAnalysisSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "overallRisk" to Schema.enumeration(
                    values = listOf("Critical", "High", "Medium", "Low", "Informational"),
                    description = "Highest severity found or Informational if clean"
                ),
                "summary" to Schema.string(description = "Concise executive summary of the code security review"),
                "findings" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Short finding title"),
                            "severity" to Schema.enumeration(
                                values = listOf("Critical", "High", "Medium", "Low", "Informational")
                            ),
                            "vulnerableSnippet" to Schema.string(description = "Relevant snippet or line from the analyzed code"),
                            "explanation" to Schema.string(description = "Why this pattern is risky"),
                            "securityImpact" to Schema.string(description = "Potential impact if exploited"),
                            "recommendedFix" to Schema.string(description = "Actionable remediation guidance"),
                            "secureCodeExample" to Schema.string(description = "Corrected secure code snippet")
                        )
                    ),
                    description = "List of identified security weaknesses"
                )
            )
        )
    }

    fun streamAssistantReply(
        history: List<ChatMessage>,
        userPrompt: String,
        mode: AiResponseMode,
        language: String,
        modelName: String
    ): Flow<String> = flow {
        val model = getChatModel(modelName, mode, language)
        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            content(role = if (msg.role == "model") "model" else "user") {
                text(msg.content)
            }
        }
        val chat = model.startChat(history = chatHistory)
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
    }

    suspend fun explainLinuxCommand(
        command: String,
        output: String,
        modelName: String,
        language: String
    ): String {
        val safeModel = if (modelName in UserSettings.SUPPORTED_GEMINI_MODELS) modelName else "gemini-3.8-flash"
        val model = Firebase.ai.generativeModel(safeModel)
        val langNote = if (language == "ur") "Explain in Urdu with English command flags." else "Explain in English."
        val prompt = """
            You are a Linux cybersecurity tutor. $langNote
            Explain the safe simulated Linux command below, its flags, security relevance, and practical defensive tips in 4-6 concise lines:
            Command: `$command`
            Simulated Output:
            ```
            ${output.take(600)}
            ```
        """.trimIndent()

        return try {
            val response = withTimeout(45_000L) { model.generateContent(prompt) }
            response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Empty explanation received.")
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Linux command explanation timed out", e)
            throw IllegalStateException("Request timed out after 45 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to explain command", e)
            throw e
        }
    }

    suspend fun analyzeCodeSecurity(
        code: String,
        language: String,
        modelName: String
    ): CodeAnalysisResult {
        val safeModel = if (modelName in UserSettings.SUPPORTED_GEMINI_MODELS) modelName else "gemini-3.8-flash"
        val model = Firebase.ai.generativeModel(
            modelName = safeModel,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = codeAnalysisSchema
            }
        )
        val prompt = """
            Perform a defensive static security review of the following $language source code.
            Check for hardcoded secrets, unsafe input handling, SQL/command injection, XSS, authentication/authorization flaws, weak cryptography, missing validation, and insecure configuration.
            Provide accurate, actionable defensive findings and secure code examples. Do not fabricate vulnerabilities if the code is already secure (return an Informational note instead).

            Code ($language):
            $code
        """.trimIndent()

        return try {
            val response = withTimeout(60_000L) { model.generateContent(prompt) }
            val rawJson = response.text ?: throw IllegalStateException("Model returned empty JSON response.")
            val root = JSONObject(rawJson)
            val overallRisk = root.optString("overallRisk", "Informational")
            val summary = root.optString("summary", "Analysis complete.")
            val arr = root.optJSONArray("findings")
            val findings = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            CodeFinding(
                                title = obj.optString("title", "Security Observation"),
                                severity = obj.optString("severity", "Informational"),
                                vulnerableSnippet = obj.optString("vulnerableSnippet", ""),
                                explanation = obj.optString("explanation", ""),
                                securityImpact = obj.optString("securityImpact", ""),
                                recommendedFix = obj.optString("recommendedFix", ""),
                                secureCodeExample = obj.optString("secureCodeExample", "")
                            )
                        )
                    }
                }
            }
            CodeAnalysisResult(
                overallRisk = overallRisk,
                summary = summary,
                findings = findings,
                disclaimer = "AI-assisted security review highlights common weaknesses for educational and defensive remediation. It does not guarantee exhaustive detection."
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Code analysis timed out", e)
            throw IllegalStateException("Code security analysis timed out after 60 seconds.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Code analysis failed", e)
            throw e
        }
    }
}
