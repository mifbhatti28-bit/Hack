package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalizedStrings
import com.example.data.AcademyCurriculum
import com.example.data.AnalysisHistory
import com.example.data.LessonProgress
import com.example.data.SecurityReport
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.AnimatedStatusPill
import com.example.ui.components.ClassificationBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.SeverityBadge
import com.example.ui.components.SeverityDistributionChart
import com.example.ui.navigation.AppDestination
import com.example.ui.theme.LocalCyberColors

private data class DashboardModuleCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val destination: AppDestination,
    val accentBlue: Boolean = false
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    strings: LocalizedStrings,
    profileState: UiState<UserProfile?>,
    lessonProgress: List<LessonProgress>,
    reportsState: UiState<List<SecurityReport>>,
    history: List<AnalysisHistory>,
    onNavigate: (AppDestination) -> Unit
) {
    val cyber = LocalCyberColors.current
    val profile = (profileState as? UiState.Success)?.data
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val completedCount = lessonProgress.count { it.completed }
    val totalLessons = AcademyCurriculum.lessons.size
    val progressRatio = if (totalLessons > 0) completedCount.toFloat() / totalLessons else 0f

    val moduleCards = listOf(
        DashboardModuleCardData("AI Security Assistant", "Gemini streaming tutor & SOC advisor", Icons.Default.SmartToy, AppDestination.AI_ASSISTANT),
        DashboardModuleCardData("Website Security Analysis", "Passive HTTPS, TLS & header checks", Icons.Default.Security, AppDestination.WEBSITE_ANALYZER, true),
        DashboardModuleCardData("Network Security Learning", "OSI model, topology & subnet calc", Icons.Default.Hub, AppDestination.NETWORK_CENTER),
        DashboardModuleCardData("Vulnerability Assessment", "NVD CVE lookup & training labs", Icons.Default.BugReport, AppDestination.VULNERABILITY_SCANNER, true),
        DashboardModuleCardData("Linux Practice Terminal", "Sandboxed shell & AI explanation", Icons.Default.Terminal, AppDestination.LINUX_TERMINAL),
        DashboardModuleCardData("Password Security", "Local entropy & CSPRNG generator", Icons.Default.Password, AppDestination.PASSWORD_CHECKER, true),
        DashboardModuleCardData("Cybersecurity Academy", "29 lessons, quizzes & certificates", Icons.Default.School, AppDestination.ACADEMY),
        DashboardModuleCardData("Code Security Analysis", "Gemini static weakness detector", Icons.Default.Code, AppDestination.CODE_ANALYZER, true)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_soc),
                    contentDescription = "Security Operations Center Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE605080F), Color(0x9905080F))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    AnimatedStatusPill("SOC ACTIVE • APP CHECK VERIFIED")
                    Column {
                        Text(
                            text = "${strings.welcomeBack}, ${profile?.displayName ?: "Analyst"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${profile?.securityLevel ?: "Level 1 • Cyber Recruit"}  •  ${profile?.xp ?: 0} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = cyber.accentGreen
                        )
                    }
                }
            }
        }

        // Key Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = strings.completedLessons,
                    value = "$completedCount / $totalLessons",
                    accent = cyber.accentGreen,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = strings.assessments,
                    value = "${reports.size}",
                    accent = cyber.accentBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Learning XP",
                    value = "${profile?.xp ?: 0}",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Academy Progress Card
        item {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onNavigate(AppDestination.ACADEMY) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Learning Progress", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${(progressRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = cyber.accentGreen
                    )
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = cyber.accentGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Complete lessons and quizzes across Levels 1–4 to unlock platform-issued certificates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Daily Security Awareness Tip
        item {
            CyberGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowAccent = cyber.accentBlue.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = cyber.accentBlue)
                    Spacer(Modifier.width(10.dp))
                    Text(strings.dailyTipTitle, style = MaterialTheme.typography.titleSmall, color = cyber.accentBlue)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Never trust client-supplied URLs without blocking loopback, RFC 1918 private networks, and 169.254.169.254 metadata endpoints (SSRF defense-in-depth).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 8 Core Dashboard Module Cards
        item {
            Text(strings.quickTools, style = MaterialTheme.typography.titleLarge)
        }
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                moduleCards.forEach { card ->
                    val accent = if (card.accentBlue) cyber.accentBlue else cyber.accentGreen
                    CyberGlassCard(
                        modifier = Modifier
                            .fillMaxWidth(0.48f)
                            .testTag("dashboard_card_${card.destination.route}"),
                        glowAccent = accent.copy(alpha = 0.4f),
                        onClick = { onNavigate(card.destination) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(card.icon, contentDescription = card.title, tint = accent, modifier = Modifier.size(26.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            card.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Interactive Severity Statistics from Reports
        if (reports.isNotEmpty()) {
            item {
                val crit = reports.sumOf { it.criticalCount.toInt() }
                val high = reports.sumOf { it.highCount.toInt() }
                val med = reports.sumOf { it.mediumCount.toInt() }
                val low = reports.sumOf { it.lowCount.toInt() }
                val info = reports.sumOf { it.infoCount.toInt() }

                CyberGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate(AppDestination.REPORTS) }
                ) {
                    Text("Assessment Findings Overview", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    SeverityDistributionChart(crit, high, med, low, info)
                }
            }
        }

        // Recent Reports
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Reports", style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    onClick = { onNavigate(AppDestination.REPORTS) }
                ) {
                    Text(
                        "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = cyber.accentGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
        item {
            if (reports.isEmpty()) {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No saved reports yet. Run Website Security Analyzer or Code Analyzer to generate one.", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reports.take(3).forEach { rep ->
                        CyberGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(AppDestination.REPORTS) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rep.projectName, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                ClassificationBadge(rep.resultType)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(rep.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                    }
                }
            }
        }

        // Recent Activity Log
        item {
            Text(strings.recentActivity, style = MaterialTheme.typography.titleMedium)
        }
        item {
            if (history.isEmpty()) {
                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Your completed labs, passive scans, and code reviews will appear here in real time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    history.take(5).forEach { entry ->
                        CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${entry.toolType} • ${entry.targetLabel}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                SeverityBadge(entry.severity)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = (if (entry.simulated) "[SIMULATED] " else "") + entry.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    CyberGlassCard(modifier = modifier, glowAccent = accent.copy(alpha = 0.4f)) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
