package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.AppStrings
import com.example.data.AiRepository
import com.example.data.CyberRepository
import com.example.data.UiState
import com.example.ui.components.AnimatedStatusPill
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.SeverityBadge
import com.example.ui.navigation.AppDestination
import com.example.ui.navigation.NavGroup
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CodeSecurityAnalyzerScreen
import com.example.ui.screens.CryptographyToolsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.IpDnsInfoScreen
import com.example.ui.screens.LinuxTerminalScreen
import com.example.ui.screens.NetworkSecurityCenterScreen
import com.example.ui.screens.PasswordSecurityScreen
import com.example.ui.screens.PortServiceLabScreen
import com.example.ui.screens.SecurityReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SqlInjectionLabScreen
import com.example.ui.screens.VulnerabilityAssessmentScreen
import com.example.ui.screens.WebsiteAnalyzerScreen
import com.example.ui.screens.WifiSecurityAcademyScreen
import com.example.ui.screens.XssSecurityLabScreen
import com.example.ui.theme.CyberAiProTheme
import com.example.ui.theme.LocalCyberColors
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberAiProApp(
    currentUser: FirebaseUser,
    onSignOut: () -> Unit,
    onThemeChanged: (Boolean) -> Unit = {}
) {
    val vm: MainViewModel = viewModel(
        key = currentUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainViewModel(
                    repository = CyberRepository(db),
                    aiRepository = AiRepository(),
                    currentUserId = currentUser.uid,
                    initialDisplayName = currentUser.displayName ?: "Cyber Operator",
                    initialEmail = currentUser.email ?: ""
                )
            }
        }
    )

    val settings by vm.userSettings.collectAsStateWithLifecycle()
    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val chatSessions by vm.chatSessions.collectAsStateWithLifecycle()
    val activeSessionId by vm.activeSessionId.collectAsStateWithLifecycle()
    val activeMessages by vm.activeMessages.collectAsStateWithLifecycle()
    val aiStreamingText by vm.aiStreamingText.collectAsStateWithLifecycle()
    val aiBusy by vm.aiBusy.collectAsStateWithLifecycle()
    val aiError by vm.aiError.collectAsStateWithLifecycle()
    val lessonProgress by vm.lessonProgress.collectAsStateWithLifecycle()
    val securityReports by vm.securityReports.collectAsStateWithLifecycle()
    val analysisHistory by vm.analysisHistory.collectAsStateWithLifecycle()
    val codeAnalysisState by vm.codeAnalysisState.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(settings.darkTheme) {
        onThemeChanged(settings.darkTheme)
    }

    CyberAiProTheme(darkTheme = settings.darkTheme) {
        val cyber = LocalCyberColors.current
        val strings = remember(settings.language) { AppStrings.forLanguage(settings.language) }
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDest = AppDestination.fromRoute(navBackStackEntry?.destination?.route)

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }
        var showNotificationsSheet by remember { mutableStateOf(false) }

        val operatorProfile = (profileState as? UiState.Success)?.data
        val operatorName = operatorProfile?.displayName?.ifBlank { null }
            ?: currentUser.displayName
            ?: "Cyber Operator"
        val operatorLevel = operatorProfile?.securityLevel ?: "Level 1 • Cyber Recruit"

        LaunchedEffect(statusBanner) {
            statusBanner?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                vm.clearBanner()
            }
        }

        fun navigateTo(dest: AppDestination) {
            scope.launch { drawerState.close() }
            if (currentDest != dest) {
                navController.navigate(dest.route) {
                    popUpTo(AppDestination.DASHBOARD.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.width(308.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.cyber_shield_icon),
                                contentDescription = "Cyber AI Pro Logo",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cyber.accentGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = operatorName,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        AnimatedStatusPill(label = operatorLevel)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        NavGroup.entries.forEach { group ->
                            item(key = "header_${group.name}") {
                                Text(
                                    text = group.title.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cyber.accentBlue,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            val groupItems = AppDestination.entries.filter { it.group == group }
                            items(groupItems, key = { it.route }) { dest ->
                                val selected = currentDest == dest
                                NavigationDrawerItem(
                                    icon = { Icon(dest.icon, contentDescription = null) },
                                    label = {
                                        Text(
                                            text = dest.titleSelector(strings),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    modifier = Modifier
                                        .padding(vertical = 1.dp)
                                        .testTag("drawer_item_${dest.route}"),
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = cyber.accentGreen.copy(alpha = 0.14f),
                                        selectedIconColor = cyber.accentGreen,
                                        selectedTextColor = cyber.accentGreen
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier
                                        .padding(top = 8.dp)
                                        .testTag("rail_menu_button")
                                ) {
                                    Icon(Icons.Default.Menu, contentDescription = "All 17 Security Modules")
                                }
                            }
                        ) {
                            Spacer(Modifier.height(8.dp))
                            AppDestination.primaryBottomTabs.forEach { dest ->
                                val selected = currentDest == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    icon = { Icon(dest.icon, contentDescription = null) },
                                    label = {
                                        Text(
                                            text = dest.titleSelector(strings).substringBefore(" "),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("rail_tab_${dest.route}"),
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = cyber.accentGreen,
                                        selectedTextColor = cyber.accentGreen,
                                        indicatorColor = cyber.accentGreen.copy(alpha = 0.14f)
                                    )
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            NavigationRailItem(
                                selected = currentDest == AppDestination.SETTINGS,
                                onClick = { navigateTo(AppDestination.SETTINGS) },
                                icon = { Icon(Icons.Default.Settings, contentDescription = strings.settings) },
                                label = { Text(strings.settings) },
                                modifier = Modifier
                                    .padding(bottom = 12.dp)
                                    .testTag("rail_tab_settings"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = cyber.accentBlue,
                                    selectedTextColor = cyber.accentBlue,
                                    indicatorColor = cyber.accentBlue.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    titleContentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("nav_drawer_button")
                                    ) {
                                        Icon(Icons.Default.Menu, contentDescription = "Open security modules menu")
                                    }
                                },
                                title = {
                                    Column {
                                        Text(
                                            text = currentDest.titleSelector(strings),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "CYBER AI PRO • SOC WORKSTATION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cyber.accentBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            vm.updateSettings(settings.copy(darkTheme = !settings.darkTheme))
                                        },
                                        modifier = Modifier.testTag("topbar_theme_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (settings.darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = "Toggle light or dark appearance"
                                        )
                                    }
                                    IconButton(
                                        onClick = { showNotificationsSheet = true },
                                        modifier = Modifier.testTag("notifications_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (notifications.isNotEmpty()) {
                                                    Badge(containerColor = cyber.accentGreen, contentColor = MaterialTheme.colorScheme.onPrimary) {
                                                        Text(notifications.size.coerceAtMost(9).toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.Notifications, contentDescription = "Open notification center")
                                        }
                                    }
                                    IconButton(
                                        onClick = { navigateTo(AppDestination.SETTINGS) },
                                        modifier = Modifier.testTag("topbar_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = "Operator profile and settings",
                                            tint = cyber.accentGreen
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    tonalElevation = 6.dp
                                ) {
                                    AppDestination.primaryBottomTabs.forEach { dest ->
                                        val selected = currentDest == dest
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(dest) },
                                            icon = { Icon(dest.icon, contentDescription = null) },
                                            label = {
                                                Text(
                                                    text = dest.titleSelector(strings).substringBefore(" "),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.testTag("bottom_tab_${dest.route}"),
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = cyber.accentGreen,
                                                selectedTextColor = cyber.accentGreen,
                                                indicatorColor = cyber.accentGreen.copy(alpha = 0.14f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = AppDestination.DASHBOARD.route,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable(AppDestination.DASHBOARD.route) {
                                DashboardScreen(
                                    strings = strings,
                                    profileState = profileState,
                                    lessonProgress = lessonProgress,
                                    reportsState = securityReports,
                                    history = analysisHistory,
                                    onNavigate = ::navigateTo
                                )
                            }
                            composable(AppDestination.AI_ASSISTANT.route) {
                                AiAssistantScreen(
                                    sessionsState = chatSessions,
                                    activeSessionId = activeSessionId,
                                    messages = activeMessages,
                                    streamingText = aiStreamingText,
                                    isBusy = aiBusy,
                                    errorText = aiError,
                                    defaultLanguage = settings.language,
                                    preferredModel = settings.preferredModel,
                                    onSelectSession = vm::selectSession,
                                    onNewSession = vm::startNewSession,
                                    onDeleteSession = vm::deleteSession,
                                    onSendMessage = vm::sendChatMessage
                                )
                            }
                            composable(AppDestination.ACADEMY.route) {
                                AcademyScreen(
                                    operatorName = operatorName,
                                    lessonProgress = lessonProgress,
                                    onSubmitQuiz = vm::completeLessonQuiz
                                )
                            }
                            composable(AppDestination.WEBSITE_ANALYZER.route) {
                                WebsiteAnalyzerScreen(
                                    onSaveReport = vm::saveReport,
                                    onLogHistory = vm::logToolRun
                                )
                            }
                            composable(AppDestination.NETWORK_CENTER.route) {
                                NetworkSecurityCenterScreen()
                            }
                            composable(AppDestination.PORT_LAB.route) {
                                PortServiceLabScreen(onLogHistory = vm::logToolRun)
                            }
                            composable(AppDestination.LINUX_TERMINAL.route) {
                                LinuxTerminalScreen(onExplainWithAi = vm::explainTerminalCommand)
                            }
                            composable(AppDestination.VULNERABILITY_SCANNER.route) {
                                VulnerabilityAssessmentScreen(
                                    onSaveReport = vm::saveReport,
                                    onLogHistory = vm::logToolRun
                                )
                            }
                            composable(AppDestination.SQL_LAB.route) {
                                SqlInjectionLabScreen()
                            }
                            composable(AppDestination.XSS_LAB.route) {
                                XssSecurityLabScreen()
                            }
                            composable(AppDestination.PASSWORD_CHECKER.route) {
                                PasswordSecurityScreen()
                            }
                            composable(AppDestination.WIFI_ACADEMY.route) {
                                WifiSecurityAcademyScreen()
                            }
                            composable(AppDestination.CRYPTO_TOOLS.route) {
                                CryptographyToolsScreen()
                            }
                            composable(AppDestination.IP_DNS_TOOL.route) {
                                IpDnsInfoScreen(onLogHistory = vm::logToolRun)
                            }
                            composable(AppDestination.CODE_ANALYZER.route) {
                                CodeSecurityAnalyzerScreen(
                                    analysisState = codeAnalysisState,
                                    onAnalyzeCode = vm::analyzeCodeWithAi,
                                    onSaveReport = vm::saveReport
                                )
                            }
                            composable(AppDestination.REPORTS.route) {
                                SecurityReportsScreen(
                                    reportsState = securityReports,
                                    onSaveReport = vm::saveReport,
                                    onDeleteReport = vm::deleteReport
                                )
                            }
                            composable(AppDestination.SETTINGS.route) {
                                SettingsScreen(
                                    profileState = profileState,
                                    settings = settings,
                                    onUpdateSettings = vm::updateSettings,
                                    onExportData = vm::exportUserDataJson,
                                    onDeleteAccountData = vm::deleteAccountData,
                                    onSignOut = onSignOut
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showNotificationsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showNotificationsSheet = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = cyber.accentGreen.copy(alpha = 0.16f)) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = cyber.accentGreen,
                                    modifier = Modifier.padding(8.dp).size(18.dp)
                                )
                            }
                            Text("SOC Notification Center", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { showNotificationsSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close notifications")
                        }
                    }

                    if (notifications.isEmpty()) {
                        Text(
                            text = "No advisories or recent tool alerts yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(340.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(notifications, key = { it.id }) { entry ->
                                CyberGlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        SeverityBadge(entry.category)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = entry.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
