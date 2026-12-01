package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class CyberRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.GET, path) }
        )
    }

    fun observeUserSettings(uid: String): Flow<UserSettings> = flow {
        val path = "users/$uid/settings/preferences"
        emitAll(
            userDoc(uid).collection("settings").document("preferences").snapshots()
                .map { snap ->
                    snap.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: UserSettings(userId = uid)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.GET, path) }
        )
    }

    fun observeChatSessions(uid: String): Flow<List<ChatSession>> = flow {
        val path = "users/$uid/chat_sessions"
        emitAll(
            userDoc(uid).collection("chat_sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeChatMessages(uid: String, sessionId: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$uid/chat_sessions/$sessionId/messages"
        emitAll(
            userDoc(uid).collection("chat_sessions").document(sessionId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeLessonProgress(uid: String): Flow<List<LessonProgress>> = flow {
        val path = "users/$uid/lesson_progress"
        emitAll(
            userDoc(uid).collection("lesson_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LessonProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeQuizResults(uid: String): Flow<List<QuizResult>> = flow {
        val path = "users/$uid/quiz_results"
        emitAll(
            userDoc(uid).collection("quiz_results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeSecurityReports(uid: String): Flow<List<SecurityReport>> = flow {
        val path = "users/$uid/security_reports"
        emitAll(
            userDoc(uid).collection("security_reports")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SecurityReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    fun observeAnalysisHistory(uid: String): Flow<List<AnalysisHistory>> = flow {
        val path = "users/$uid/analysis_history"
        emitAll(
            userDoc(uid).collection("analysis_history")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AnalysisHistory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> logAndRethrowIfNeeded(error, uid, OperationType.LIST, path) }
        )
    }

    suspend fun ensureBootstrapData(displayName: String, email: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val profileRef = userDoc(uid)
        return try {
            val profileSnap = profileRef.get().await()
            if (!profileSnap.exists()) {
                val initialProfile = UserProfile(
                    userId = uid,
                    displayName = displayName.ifBlank { "Cyber Operator" },
                    email = email,
                    xp = 0L,
                    securityLevel = "Level 1 • Cyber Recruit",
                    completedLessonsCount = 0L,
                    assessmentsCount = 0L
                )
                profileRef.set(initialProfile.toCreateMap(uid)).await()

                val prefsRef = profileRef.collection("settings").document("preferences")
                prefsRef.set(UserSettings(userId = uid).toCreateMap(uid)).await()

                val sampleReport = SecurityReport(
                    userId = uid,
                    projectName = "Training Lab Baseline Audit",
                    scope = "training-web-01.lab (Simulated Onboarding Sample)",
                    authorizationConfirmed = true,
                    summary = "Sample simulated training report illustrating verified vs. simulated findings structure. Run a passive website audit or code review to generate live reports.",
                    resultType = "SIMULATED",
                    findings = listOf(
                        mapOf(
                            "title" to "Missing Strict-Transport-Security Header (Simulated)",
                            "severity" to "Medium",
                            "evidence" to "Simulated training host omitted HSTS header",
                            "recommendation" to "Set Strict-Transport-Security: max-age=31536000; includeSubDomains"
                        )
                    ),
                    remediationChecklist = listOf(
                        "Enable HSTS with minimum 1-year max-age",
                        "Enforce Content-Security-Policy script-src restrictions"
                    ),
                    criticalCount = 0L,
                    highCount = 0L,
                    mediumCount = 1L,
                    lowCount = 0L,
                    infoCount = 0L
                )
                profileRef.collection("security_reports").document("sample_baseline_report")
                    .set(sampleReport.toCreateMap(uid)).await()
            } else {
                val prefsRef = profileRef.collection("settings").document("preferences")
                if (!prefsRef.get().await().exists()) {
                    prefsRef.set(UserSettings(userId = uid).toCreateMap(uid)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateUserSettings(settings: UserSettings): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/settings/preferences"
        return try {
            val validUid = requireUserId()
            val ref = userDoc(validUid).collection("settings").document("preferences")
            if (!ref.get().await().exists()) {
                ref.set(settings.toCreateMap(validUid)).await()
            } else {
                ref.update(
                    mapOf(
                        "language" to if (settings.language in listOf("en", "ur")) settings.language else "en",
                        "darkTheme" to settings.darkTheme,
                        "preferredModel" to if (settings.preferredModel in UserSettings.SUPPORTED_GEMINI_MODELS) settings.preferredModel else "gemini-3.8-flash",
                        "defaultAiMode" to settings.defaultAiMode.take(50).ifBlank { "Defensive Security Mode" },
                        "notificationsEnabled" to settings.notificationsEnabled,
                        "saveHistoryEnabled" to settings.saveHistoryEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createChatSession(title: String, mode: String, language: String): Result<String> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/chat_sessions"
        return try {
            val validUid = requireUserId()
            val docRef = userDoc(validUid).collection("chat_sessions").document()
            val session = ChatSession(
                userId = validUid,
                title = title,
                mode = mode,
                language = language,
                lastMessagePreview = "",
                messageCount = 0L
            )
            docRef.set(session.toCreateMap(validUid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addChatMessage(
        sessionId: String,
        role: String,
        content: String,
        mode: String,
        language: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/chat_sessions/$sessionId/messages"
        return try {
            val validUid = requireUserId()
            require(sessionId.isNotBlank())
            val sessionRef = userDoc(validUid).collection("chat_sessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document()
            val message = ChatMessage(
                userId = validUid,
                sessionId = sessionId,
                role = role,
                content = content,
                mode = mode,
                language = language
            )
            msgRef.set(message.toCreateMap(validUid)).await()

            val updatePayload = mutableMapOf<String, Any>(
                "mode" to mode.take(50),
                "language" to if (language in listOf("en", "ur")) language else "en",
                "lastMessagePreview" to content.replace("\n", " ").take(280),
                "messageCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (role == "user") {
                val sessionSnap = sessionRef.get().await()
                val existingTitle = sessionSnap.getString("title").orEmpty()
                if (existingTitle == "New Security Session" || existingTitle.isBlank()) {
                    updatePayload["title"] = content.replace("\n", " ").take(56).ifBlank { "Security Session" }
                }
            }
            sessionRef.update(updatePayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChatSession(sessionId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/chat_sessions/$sessionId"
        return try {
            val validUid = requireUserId()
            val sessionRef = userDoc(validUid).collection("chat_sessions").document(sessionId)
            val msgs = sessionRef.collection("messages").get().await()
            for (doc in msgs.documents) {
                doc.reference.delete().await()
            }
            sessionRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLessonCompletion(
        lessonId: String,
        levelNumber: Int,
        quizScore: Int,
        totalQuestions: Int,
        lessonTitle: String,
        passed: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/lesson_progress/$lessonId"
        return try {
            val validUid = requireUserId()
            require(lessonId.isNotBlank())
            val progressRef = userDoc(validUid).collection("lesson_progress").document(lessonId)
            val existing = progressRef.get().await()
            val alreadyCompleted = existing.getBoolean("completed") == true
            val bestScore = maxOf(
                (existing.getLong("quizScore") ?: 0L).toInt(),
                quizScore.coerceIn(0, 100)
            )
            val nowCompleted = alreadyCompleted || passed

            if (!existing.exists()) {
                val model = LessonProgress(
                    userId = validUid,
                    lessonId = lessonId,
                    levelNumber = levelNumber.toLong(),
                    completed = nowCompleted,
                    quizScore = bestScore.toLong()
                )
                progressRef.set(model.toCreateMap(validUid)).await()
            } else {
                progressRef.update(
                    mapOf(
                        "levelNumber" to levelNumber.toLong().coerceIn(1L, 4L),
                        "completed" to nowCompleted,
                        "quizScore" to bestScore.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Record quiz attempt
            val quizRef = userDoc(validUid).collection("quiz_results").document()
            quizRef.set(
                QuizResult(
                    userId = validUid,
                    quizId = lessonId,
                    title = lessonTitle,
                    score = quizScore.toLong(),
                    totalQuestions = totalQuestions.toLong(),
                    passed = passed
                ).toCreateMap(validUid)
            ).await()

            // Update profile XP and completedLessonsCount
            val allProgress = userDoc(validUid).collection("lesson_progress").get().await()
            val completedCount = allProgress.documents.count { it.getBoolean("completed") == true }.toLong()
            val xpGain = if (!alreadyCompleted && passed) 150L else 25L
            val currentProfile = userDoc(validUid).get().await()
            val currentXp = currentProfile.getLong("xp") ?: 0L
            val newXp = currentXp + xpGain
            val newLevel = computeSecurityLevel(completedCount, newXp)
            userDoc(validUid).update(
                mapOf(
                    "xp" to newXp.coerceIn(0L, 1_000_000L),
                    "completedLessonsCount" to completedCount.coerceIn(0L, 500L),
                    "securityLevel" to newLevel,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSecurityReport(report: SecurityReport): Result<String> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/security_reports"
        return try {
            val validUid = requireUserId()
            val docRef = userDoc(validUid).collection("security_reports").document()
            docRef.set(report.toCreateMap(validUid)).await()
            userDoc(validUid).update(
                mapOf(
                    "assessmentsCount" to FieldValue.increment(1L),
                    "xp" to FieldValue.increment(50L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSecurityReport(reportId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/security_reports/$reportId"
        return try {
            val validUid = requireUserId()
            userDoc(validUid).collection("security_reports").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logAnalysisHistory(
        toolType: String,
        targetLabel: String,
        summary: String,
        severity: String,
        simulated: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}/analysis_history"
        return try {
            val validUid = requireUserId()
            val entry = AnalysisHistory(
                userId = validUid,
                toolType = toolType,
                targetLabel = targetLabel,
                summary = summary,
                severity = severity,
                simulated = simulated
            )
            userDoc(validUid).collection("analysis_history").document().set(entry.toCreateMap(validUid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun exportAllUserDataJson(): Result<String> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}"
        return try {
            val validUid = requireUserId()
            val profile = userDoc(validUid).get().await().data ?: emptyMap<String, Any>()
            val settings = userDoc(validUid).collection("settings").document("preferences").get().await().data ?: emptyMap<String, Any>()
            val progress = userDoc(validUid).collection("lesson_progress").get().await().documents.map { it.data }
            val reports = userDoc(validUid).collection("security_reports").get().await().documents.map { it.data }
            val history = userDoc(validUid).collection("analysis_history").get().await().documents.map { it.data }

            val root = JSONObject().apply {
                put("app", "Cyber AI Pro")
                put("userId", validUid)
                put("profile", JSONObject(profile.mapValues { it.value.toString() }))
                put("settings", JSONObject(settings.mapValues { it.value.toString() }))
                put("lessonProgressCount", progress.size)
                put("reportsCount", reports.size)
                put("historyCount", history.size)
                put("reports", JSONArray(reports.map { map -> JSONObject(map?.mapValues { it.value.toString() } ?: emptyMap<String, String>()) }))
            }
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauth"}"
        return try {
            val validUid = requireUserId()
            val root = userDoc(validUid)
            val sessions = root.collection("chat_sessions").get().await()
            for (s in sessions.documents) {
                val msgs = s.reference.collection("messages").get().await()
                msgs.documents.forEach { it.reference.delete().await() }
                s.reference.delete().await()
            }
            listOf("settings", "lesson_progress", "quiz_results", "security_reports", "analysis_history").forEach { col ->
                val docs = root.collection(col).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            root.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun computeSecurityLevel(completedLessons: Long, xp: Long): String = when {
        completedLessons >= 24 || xp >= 3500 -> "Level 4 • Security Architect"
        completedLessons >= 15 || xp >= 2000 -> "Level 3 • Cyber Defender"
        completedLessons >= 7 || xp >= 900 -> "Level 2 • Junior Analyst"
        else -> "Level 1 • Cyber Recruit"
    }

    private suspend fun logAndRethrowIfNeeded(
        error: Throwable,
        uid: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }
}
