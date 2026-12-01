package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Http
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.LocalizedStrings

enum class NavGroup(val title: String) {
    CORE("Command Center"),
    AI_AND_AUDIT("AI & Security Audits"),
    ACADEMY("Academy"),
    NETWORK_AND_TERMINAL("Network & Terminal"),
    LABS_AND_CRYPTO("Labs & Cryptography"),
    SYSTEM("Reports & System")
}

enum class AppDestination(
    val route: String,
    val group: NavGroup,
    val icon: ImageVector,
    val titleSelector: (LocalizedStrings) -> String
) {
    DASHBOARD("dashboard", NavGroup.CORE, Icons.Default.Dashboard, { it.dashboard }),
    AI_ASSISTANT("ai_assistant", NavGroup.AI_AND_AUDIT, Icons.Default.SmartToy, { it.aiAssistant }),
    ACADEMY("academy", NavGroup.ACADEMY, Icons.Default.School, { it.academy }),
    WEBSITE_ANALYZER("website_analyzer", NavGroup.AI_AND_AUDIT, Icons.Default.Security, { it.websiteAnalyzer }),
    NETWORK_CENTER("network_center", NavGroup.NETWORK_AND_TERMINAL, Icons.Default.Hub, { it.networkCenter }),
    PORT_LAB("port_lab", NavGroup.NETWORK_AND_TERMINAL, Icons.Default.Lan, { it.portLab }),
    LINUX_TERMINAL("linux_terminal", NavGroup.NETWORK_AND_TERMINAL, Icons.Default.Terminal, { it.linuxTerminal }),
    VULNERABILITY_SCANNER("vulnerability_scanner", NavGroup.AI_AND_AUDIT, Icons.Default.BugReport, { it.vulnerabilityScanner }),
    SQL_LAB("sql_lab", NavGroup.LABS_AND_CRYPTO, Icons.Default.Storage, { it.sqlLab }),
    XSS_LAB("xss_lab", NavGroup.LABS_AND_CRYPTO, Icons.Default.Http, { it.xssLab }),
    PASSWORD_CHECKER("password_checker", NavGroup.LABS_AND_CRYPTO, Icons.Default.Password, { it.passwordChecker }),
    WIFI_ACADEMY("wifi_academy", NavGroup.ACADEMY, Icons.Default.Wifi, { it.wifiAcademy }),
    CRYPTO_TOOLS("crypto_tools", NavGroup.LABS_AND_CRYPTO, Icons.Default.EnhancedEncryption, { it.cryptoTools }),
    IP_DNS_TOOL("ip_dns_tool", NavGroup.NETWORK_AND_TERMINAL, Icons.Default.Dns, { it.ipDnsTool }),
    CODE_ANALYZER("code_analyzer", NavGroup.AI_AND_AUDIT, Icons.Default.Code, { it.codeAnalyzer }),
    REPORTS("reports", NavGroup.SYSTEM, Icons.AutoMirrored.Filled.Assignment, { it.securityReports }),
    SETTINGS("settings", NavGroup.SYSTEM, Icons.Default.Settings, { it.settings });

    companion object {
        fun fromRoute(route: String?): AppDestination =
            entries.firstOrNull { it.route == route } ?: DASHBOARD

        val primaryBottomTabs = listOf(DASHBOARD, AI_ASSISTANT, ACADEMY, WEBSITE_ANALYZER)
    }
}
