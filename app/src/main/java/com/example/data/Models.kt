package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val xp: Long = 0L,
    val securityLevel: String = "Level 1 • Cyber Recruit",
    val completedLessonsCount: Long = 0L,
    val assessmentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.take(80).ifBlank { "Cyber Operator" },
        "email" to email.take(150),
        "xp" to xp.coerceIn(0L, 1_000_000L),
        "securityLevel" to securityLevel.take(60).ifBlank { "Level 1 • Cyber Recruit" },
        "completedLessonsCount" to completedLessonsCount.coerceIn(0L, 500L),
        "assessmentsCount" to assessmentsCount.coerceIn(0L, 10_000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val language: String = "en",
    val darkTheme: Boolean = true,
    val preferredModel: String = "gemini-3.8-flash",
    val defaultAiMode: String = "Defensive Security Mode",
    val notificationsEnabled: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "language" to if (language in listOf("en", "ur")) language else "en",
        "darkTheme" to darkTheme,
        "preferredModel" to if (preferredModel in SUPPORTED_GEMINI_MODELS) preferredModel else "gemini-3.8-flash",
        "defaultAiMode" to defaultAiMode.take(50).ifBlank { "Defensive Security Mode" },
        "notificationsEnabled" to notificationsEnabled,
        "saveHistoryEnabled" to saveHistoryEnabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        val SUPPORTED_GEMINI_MODELS = listOf(
            "gemini-3.8-flash",
            "gemini-3.5-flash-lite",
            "gemini-4-argon"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class ChatSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Security Session",
    val mode: String = "Defensive Security Mode",
    val language: String = "en",
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.take(120).ifBlank { "New Security Session" },
        "mode" to mode.take(50).ifBlank { "Defensive Security Mode" },
        "language" to if (language in listOf("en", "ur")) language else "en",
        "lastMessagePreview" to lastMessagePreview.take(300),
        "messageCount" to messageCount.coerceIn(0L, 10_000L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionId: String = "",
    val role: String = "user",
    val content: String = "",
    val mode: String = "Defensive Security Mode",
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "sessionId" to sessionId,
        "role" to if (role in listOf("user", "model")) role else "user",
        "content" to content.take(40_000).ifBlank { " " },
        "mode" to mode.take(50).ifBlank { "Defensive Security Mode" },
        "language" to if (language in listOf("en", "ur")) language else "en",
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val levelNumber: Long = 1L,
    val completed: Boolean = false,
    val quizScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "lessonId" to lessonId.take(64),
        "levelNumber" to levelNumber.coerceIn(1L, 4L),
        "completed" to completed,
        "quizScore" to quizScore.coerceIn(0L, 100L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class QuizResult(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val title: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val passed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "quizId" to quizId.take(64).ifBlank { "quiz" },
        "title" to title.take(120).ifBlank { "Security Quiz" },
        "score" to score.coerceIn(0L, 100L),
        "totalQuestions" to totalQuestions.coerceIn(1L, 50L),
        "passed" to passed,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class SecurityReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val projectName: String = "",
    val scope: String = "",
    val authorizationConfirmed: Boolean = false,
    val summary: String = "",
    val resultType: String = "VERIFIED",
    val findings: List<Map<String, String>> = emptyList(),
    val remediationChecklist: List<String> = emptyList(),
    val criticalCount: Long = 0L,
    val highCount: Long = 0L,
    val mediumCount: Long = 0L,
    val lowCount: Long = 0L,
    val infoCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "projectName" to projectName.take(120).ifBlank { "Security Assessment" },
        "scope" to scope.take(300).ifBlank { "Authorized Scope" },
        "authorizationConfirmed" to authorizationConfirmed,
        "summary" to summary.take(2000).ifBlank { "Assessment summary" },
        "resultType" to if (resultType in listOf("VERIFIED", "SIMULATED", "UNVERIFIED")) resultType else "UNVERIFIED",
        "findings" to findings.take(50),
        "remediationChecklist" to remediationChecklist.take(30),
        "criticalCount" to criticalCount.coerceIn(0L, 500L),
        "highCount" to highCount.coerceIn(0L, 500L),
        "mediumCount" to mediumCount.coerceIn(0L, 500L),
        "lowCount" to lowCount.coerceIn(0L, 500L),
        "infoCount" to infoCount.coerceIn(0L, 500L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class AnalysisHistory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val toolType: String = "",
    val targetLabel: String = "",
    val summary: String = "",
    val severity: String = "Informational",
    val simulated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "toolType" to toolType.take(60).ifBlank { "Security Tool" },
        "targetLabel" to targetLabel.take(200).ifBlank { "Target" },
        "summary" to summary.take(1000).ifBlank { "Completed" },
        "severity" to if (severity in listOf("Critical", "High", "Medium", "Low", "Informational")) severity else "Informational",
        "simulated" to simulated,
        "createdAt" to FieldValue.serverTimestamp()
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
