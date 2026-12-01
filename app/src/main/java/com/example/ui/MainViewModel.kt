package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyCurriculum
import com.example.data.AiRepository
import com.example.data.AiResponseMode
import com.example.data.AnalysisHistory
import com.example.data.ChatMessage
import com.example.data.ChatSession
import com.example.data.CodeAnalysisResult
import com.example.data.CyberRepository
import com.example.data.LessonProgress
import com.example.data.QuizResult
import com.example.data.SecurityReport
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.UserSettings
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"
private const val STOP_TIMEOUT_MS = 5000L

data class NotificationEntry(
    val id: String,
    val title: String,
    val message: String,
    val category: String
)

class MainViewModel(
    private val repository: CyberRepository,
    private val aiRepository: AiRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val userSettings: StateFlow<UserSettings> =
        repository.observeUserSettings(currentUserId)
            .catch { err ->
                unwrapAndCheckCancellation(err)
                emit(UserSettings(userId = currentUserId))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UserSettings(userId = currentUserId))

    val chatSessions: StateFlow<UiState<List<ChatSession>>> =
        repository.observeChatSessions(currentUserId).asUiState("chat_sessions")

    val lessonProgress: StateFlow<List<LessonProgress>> =
        repository.observeLessonProgress(currentUserId)
            .catch { err ->
                unwrapAndCheckCancellation(err)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val quizResults: StateFlow<List<QuizResult>> =
        repository.observeQuizResults(currentUserId)
            .catch { err ->
                unwrapAndCheckCancellation(err)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val securityReports: StateFlow<UiState<List<SecurityReport>>> =
        repository.observeSecurityReports(currentUserId).asUiState("security_reports")

    val analysisHistory: StateFlow<List<AnalysisHistory>> =
        repository.observeAnalysisHistory(currentUserId)
            .catch { err ->
                unwrapAndCheckCancellation(err)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<ChatMessage>> = _activeSessionId
        .flatMapLatest { sid ->
            if (sid.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChatMessages(currentUserId, sid)
                .catch { err ->
                    unwrapAndCheckCancellation(err)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiBusy = MutableStateFlow(false)
    val aiBusy: StateFlow<Boolean> = _aiBusy.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _codeAnalysisState = MutableStateFlow<UiState<CodeAnalysisResult>?>(null)
    val codeAnalysisState: StateFlow<UiState<CodeAnalysisResult>?> = _codeAnalysisState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val notifications: StateFlow<List<NotificationEntry>> = analysisHistory
        .map { history ->
            buildList {
                add(
                    NotificationEntry(
                        "tip_1",
                        "Zero-Trust Tip",
                        "Always bind parameterized SQL queries and enforce owner-scoped database rules.",
                        "ADVISORY"
                    )
                )
                history.take(6).forEach { h ->
                    add(
                        NotificationEntry(
                            h.id.ifBlank { h.targetLabel },
                            "${h.toolType}: ${h.targetLabel}",
                            h.summary,
                            if (h.simulated) "SIMULATED" else h.severity.uppercase()
                        )
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureBootstrapData(initialDisplayName, initialEmail)
        }
    }

    fun selectSession(sessionId: String?) {
        _activeSessionId.value = sessionId
        _aiError.value = null
    }

    fun startNewSession(mode: AiResponseMode, language: String) {
        viewModelScope.launch {
            val res = repository.createChatSession("New Security Session", mode.label, language)
            res.onSuccess { id ->
                _activeSessionId.value = id
                _aiError.value = null
            }.onFailure { err ->
                _aiError.value = err.localizedMessage ?: "Failed to create chat session."
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteChatSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
            }
        }
    }

    fun sendChatMessage(prompt: String, mode: AiResponseMode, language: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || _aiBusy.value) return
        viewModelScope.launch {
            _aiBusy.value = true
            _aiError.value = null
            _aiStreamingText.value = ""
            try {
                var sid = _activeSessionId.value
                if (sid.isNullOrBlank()) {
                    sid = repository.createChatSession(trimmed.take(48), mode.label, language).getOrThrow()
                    _activeSessionId.value = sid
                }
                val historySnapshot = activeMessages.value
                repository.addChatMessage(sid, "user", trimmed, mode.label, language).getOrThrow()

                val modelName = userSettings.value.preferredModel
                var finalReply = ""
                aiRepository.streamAssistantReply(
                    history = historySnapshot,
                    userPrompt = trimmed,
                    mode = mode,
                    language = language,
                    modelName = modelName
                ).collect { partial ->
                    finalReply = partial
                    _aiStreamingText.value = partial
                }
                if (finalReply.isNotBlank()) {
                    repository.addChatMessage(sid, "model", finalReply, mode.label, language)
                }
                _aiStreamingText.value = null
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _aiError.value = "Gemini request timed out after 60 seconds. Please retry."
                _aiStreamingText.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                _aiError.value = e.localizedMessage ?: "AI Assistant request failed."
                _aiStreamingText.value = null
            } finally {
                _aiBusy.value = false
            }
        }
    }

    suspend fun explainTerminalCommand(command: String, output: String): Result<String> = try {
        val settings = userSettings.value
        val text = aiRepository.explainLinuxCommand(command, output, settings.preferredModel, settings.language)
        Result.success(text)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun analyzeCodeWithAi(code: String, language: String) {
        if (code.isBlank()) {
            _codeAnalysisState.value = UiState.Error("Please paste or load source code to analyze.")
            return
        }
        viewModelScope.launch {
            _codeAnalysisState.value = UiState.Loading
            try {
                val modelName = userSettings.value.preferredModel
                val result = aiRepository.analyzeCodeSecurity(code, language, modelName)
                _codeAnalysisState.value = UiState.Success(result)
                repository.logAnalysisHistory(
                    toolType = "Code Analyzer",
                    targetLabel = "$language snippet (${code.lines().size} lines)",
                    summary = result.summary.take(180),
                    severity = result.overallRisk,
                    simulated = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _codeAnalysisState.value = UiState.Error(e.localizedMessage ?: "Code analysis failed.")
            }
        }
    }

    fun completeLessonQuiz(lessonId: String, scorePercent: Int, totalQuestions: Int) {
        val lesson = AcademyCurriculum.findLesson(lessonId) ?: return
        val passed = scorePercent >= 50
        viewModelScope.launch {
            val res = repository.saveLessonCompletion(
                lessonId = lessonId,
                levelNumber = lesson.levelNumber,
                quizScore = scorePercent,
                totalQuestions = totalQuestions,
                lessonTitle = lesson.title,
                passed = passed
            )
            if (res.isSuccess) {
                repository.logAnalysisHistory(
                    toolType = "Academy Quiz",
                    targetLabel = lesson.title,
                    summary = "Scored $scorePercent% (${if (passed) "Completed" else "Needs Review"})",
                    severity = "Informational",
                    simulated = false
                )
                _statusBanner.value = if (passed) "Lesson completed! +XP awarded." else "Quiz recorded. Review hints and retry for completion."
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save progress."
            }
        }
    }

    fun saveReport(report: SecurityReport) {
        viewModelScope.launch {
            val res = repository.saveSecurityReport(report)
            if (res.isSuccess) {
                repository.logAnalysisHistory(
                    toolType = "Security Report",
                    targetLabel = report.projectName,
                    summary = "${report.resultType}: ${report.findings.size} finding(s) documented",
                    severity = when {
                        report.criticalCount > 0 -> "Critical"
                        report.highCount > 0 -> "High"
                        report.mediumCount > 0 -> "Medium"
                        else -> "Informational"
                    },
                    simulated = report.resultType == "SIMULATED"
                )
                _statusBanner.value = "Security report saved to cloud profile."
            } else {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save report."
            }
        }
    }

    fun deleteReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteSecurityReport(reportId)
        }
    }

    fun logToolRun(toolType: String, target: String, summary: String, severity: String, simulated: Boolean) {
        viewModelScope.launch {
            repository.logAnalysisHistory(toolType, target, summary, severity, simulated)
        }
    }

    fun updateSettings(newSettings: UserSettings) {
        viewModelScope.launch {
            val res = repository.updateUserSettings(newSettings)
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save settings."
            }
        }
    }

    suspend fun exportUserDataJson(): Result<String> = repository.exportAllUserDataJson()

    suspend fun deleteAccountData(): Result<Unit> = repository.deleteAllUserData()

    fun clearBanner() {
        _statusBanner.value = null
    }

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapAndCheckCancellation(error)
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to observe $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private fun unwrapAndCheckCancellation(error: Throwable): FirebaseFirestoreException? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError
    }
}
