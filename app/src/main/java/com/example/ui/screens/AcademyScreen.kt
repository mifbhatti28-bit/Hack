package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AcademyCurriculum
import com.example.data.AcademyLesson
import com.example.data.AcademyLevelInfo
import com.example.data.LessonProgress
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCyberColors

@Composable
fun AcademyScreen(
    operatorName: String,
    lessonProgress: List<LessonProgress>,
    onSubmitQuiz: (lessonId: String, scorePercent: Int, totalQuestions: Int) -> Unit
) {
    val cyber = LocalCyberColors.current
    var selectedLevel by remember { mutableIntStateOf(1) }
    var activeLesson by remember { mutableStateOf<AcademyLesson?>(null) }
    var certificateLevel by remember { mutableStateOf<AcademyLevelInfo?>(null) }

    val progressMap = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }

    if (activeLesson != null) {
        BackHandler { activeLesson = null }
        LessonDetailView(
            lesson = activeLesson!!,
            existingProgress = progressMap[activeLesson!!.id],
            onBack = { activeLesson = null },
            onSubmitQuiz = { score, total ->
                onSubmitQuiz(activeLesson!!.id, score, total)
            },
            onNextLesson = {
                val next = AcademyCurriculum.nextLesson(activeLesson!!.id)
                activeLesson = next
                if (next != null) selectedLevel = next.levelNumber
            }
        )
        return
    }

    val levelLessons = remember(selectedLevel) { AcademyCurriculum.lessonsForLevel(selectedLevel) }
    val levelCompleted = levelLessons.count { progressMap[it.id]?.completed == true }
    val levelPct = if (levelLessons.isNotEmpty()) levelCompleted.toFloat() / levelLessons.size else 0f
    val levelInfo = AcademyCurriculum.levels.first { it.levelNumber == selectedLevel }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_academy_banner),
                    contentDescription = "Ethical Hacking Academy Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD05080F))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("ETHICAL HACKING ACADEMY", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    val totalDone = progressMap.values.count { it.completed }
                    Text(
                        "$totalDone / ${AcademyCurriculum.lessons.size} lessons completed across 4 skill levels",
                        style = MaterialTheme.typography.bodySmall,
                        color = cyber.accentGreen
                    )
                }
            }
        }

        // Level Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AcademyCurriculum.levels.forEach { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl.levelNumber,
                        onClick = { selectedLevel = lvl.levelNumber },
                        label = { Text("L${lvl.levelNumber}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Current Level Progress & Certificate Card
        item {
            CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(levelInfo.title, style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
                Text(levelInfo.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Path Progress: $levelCompleted / ${levelLessons.size}", style = MaterialTheme.typography.labelLarge)
                    Text("${(levelPct * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = cyber.accentBlue)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { levelPct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = cyber.accentGreen
                )
                if (levelCompleted == levelLessons.size && levelLessons.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { certificateLevel = levelInfo },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("View Educational Certificate")
                    }
                }
            }
        }

        items(levelLessons, key = { it.id }) { lesson ->
            val prog = progressMap[lesson.id]
            val done = prog?.completed == true
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = if (done) cyber.accentGreen.copy(alpha = 0.6f) else cyber.accentBlue.copy(alpha = 0.35f),
                onClick = { activeLesson = lesson }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = if (done) "Completed" else "Start lesson",
                        tint = if (done) cyber.accentGreen else cyber.accentBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${lesson.orderInLevel}. ${lesson.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${lesson.durationMinutes} min • ${lesson.quiz.size} quiz questions" +
                                (if (prog != null) " • Best Quiz: ${prog.quizScore}%" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (certificateLevel != null) {
        val info = certificateLevel!!
        AlertDialog(
            onDismissRequest = { certificateLevel = null },
            icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = cyber.accentGreen, modifier = Modifier.size(36.dp)) },
            title = { Text("Platform Educational Certificate") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Awarded to: $operatorName", fontWeight = FontWeight.Bold)
                    Text("Learning Path: ${info.certificateTitle}", color = cyber.accentBlue)
                    Text("Completed all ${AcademyCurriculum.lessonsForLevel(info.levelNumber).size} lessons and knowledge checks in ${info.title}.")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            "Disclosure: This is a platform-issued educational completion certificate from Cyber AI Pro, not an accredited professional certification.",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { certificateLevel = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun LessonDetailView(
    lesson: AcademyLesson,
    existingProgress: LessonProgress?,
    onBack: () -> Unit,
    onSubmitQuiz: (scorePercent: Int, totalQuestions: Int) -> Unit,
    onNextLesson: () -> Unit
) {
    val cyber = LocalCyberColors.current
    var showHint by remember(lesson.id) { mutableStateOf(false) }
    val selectedAnswers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
    var submittedScore by remember(lesson.id) { mutableStateOf<Int?>(null) }
    val hasNext = AcademyCurriculum.nextLesson(lesson.id) != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to lessons")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Level ${lesson.levelNumber} • Lesson ${lesson.orderInLevel}", style = MaterialTheme.typography.labelMedium, color = cyber.accentBlue)
                Text(lesson.title, style = MaterialTheme.typography.titleLarge)
            }
            if (existingProgress?.completed == true) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = cyber.accentGreen)
            }
        }

        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Concept Overview", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
            Spacer(Modifier.height(6.dp))
            Text(lesson.overview, style = MaterialTheme.typography.bodyMedium)
        }

        CyberGlassCard(modifier = Modifier.fillMaxWidth(), glowAccent = cyber.accentBlue.copy(alpha = 0.45f)) {
            Text("Practical Example", style = MaterialTheme.typography.titleMedium, color = cyber.accentBlue)
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = cyber.terminalBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    lesson.practicalExample,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = cyber.terminalText,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Interactive Exercise", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(lesson.interactiveExercisePrompt, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { showHint = !showHint }) {
                Text(if (showHint) "Hide Answer Key" else "Reveal Answer & Explanation")
            }
            if (showHint) {
                Spacer(Modifier.height(8.dp))
                Text(lesson.interactiveExerciseExpectedHint, style = MaterialTheme.typography.bodySmall, color = cyber.accentGreen)
            }
        }

        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text("Knowledge Quiz", style = MaterialTheme.typography.titleMedium, color = cyber.accentGreen)
            Spacer(Modifier.height(8.dp))
            lesson.quiz.forEachIndexed { qIdx, q ->
                Text("${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                q.options.forEachIndexed { oIdx, opt ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAnswers[qIdx] == oIdx,
                            onClick = { selectedAnswers[qIdx] = oIdx }
                        )
                        Text(opt, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (submittedScore != null) {
                    val correct = selectedAnswers[qIdx] == q.correctIndex
                    Text(
                        text = (if (correct) "Correct: " else "Review: ") + q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (correct) cyber.accentGreen else MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
            }

            Button(
                onClick = {
                    val correctCount = lesson.quiz.indices.count { i -> selectedAnswers[i] == lesson.quiz[i].correctIndex }
                    val scorePct = ((correctCount.toFloat() / lesson.quiz.size) * 100).toInt()
                    submittedScore = scorePct
                    onSubmitQuiz(scorePct, lesson.quiz.size)
                },
                enabled = selectedAnswers.size == lesson.quiz.size,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Quiz & Save Progress")
            }

            if (submittedScore != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Quiz Score: $submittedScore% (${if (submittedScore!! >= 50) "PASSED" else "RETRY RECOMMENDED"})",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (submittedScore!! >= 50) cyber.accentGreen else MaterialTheme.colorScheme.error
                )
            }
        }

        if (hasNext) {
            OutlinedButton(
                onClick = onNextLesson,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next Lesson")
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
