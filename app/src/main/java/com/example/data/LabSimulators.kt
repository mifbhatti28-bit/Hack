package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 1. Sandboxed Linux Virtual Filesystem Simulator (pure in-memory, zero host execution)
class LinuxSandbox {
    sealed class FsNode(val name: String, val permissions: String, val owner: String = "operator") {
        class Dir(
            name: String,
            permissions: String = "drwxr-xr-x",
            val children: MutableMap<String, FsNode> = linkedMapOf()
        ) : FsNode(name, permissions)

        class File(
            name: String,
            var content: String,
            permissions: String = "-rw-r--r--"
        ) : FsNode(name, permissions)
    }

    private val root = FsNode.Dir("/")
    private var currentPath: MutableList<String> = mutableListOf("home", "operator")

    init {
        val home = FsNode.Dir("home")
        val operator = FsNode.Dir("operator")
        operator.children["readme.txt"] = FsNode.File(
            "readme.txt",
            "Welcome to Cyber AI Pro Sandboxed Linux Lab.\nTry: ls -la, cd /var/log, cat auth.log, find / -name *.conf"
        )
        operator.children["audit_notes.md"] = FsNode.File(
            "audit_notes.md",
            "# Hardening Notes\n- Disable root SSH password login\n- Verify /etc/ssh/sshd_config permissions"
        )
        val scripts = FsNode.Dir("scripts")
        scripts.children["check_headers.sh"] = FsNode.File(
            "check_headers.sh",
            "#!/bin/sh\necho \"Always verify TLS and CSP headers!\"",
            "-rwxr-x---"
        )
        operator.children["scripts"] = scripts
        home.children["operator"] = operator

        val etc = FsNode.Dir("etc")
        val ssh = FsNode.Dir("ssh")
        ssh.children["sshd_config"] = FsNode.File(
            "sshd_config",
            "Port 22\nPermitRootLogin no\nPasswordAuthentication no\nPubkeyAuthentication yes",
            "-rw-r--r--"
        )
        etc.children["ssh"] = ssh
        etc.children["hosts"] = FsNode.File("hosts", "127.0.0.1 localhost\n10.0.1.15 training-web-01.lab")

        val varDir = FsNode.Dir("var")
        val logDir = FsNode.Dir("log")
        logDir.children["auth.log"] = FsNode.File(
            "auth.log",
            "Dec 01 08:41:12 bastion sshd[412]: Accepted publickey for operator from 10.0.0.5\nDec 01 08:43:09 bastion sshd[419]: Failed password for invalid user admin from 203.0.113.44 [SIMULATED LOG]",
            "-rw-r-----"
        )
        logDir.children["security.conf"] = FsNode.File("security.conf", "audit_mode=enforcing\nrate_limit=strict")
        varDir.children["log"] = logDir

        val tmp = FsNode.Dir("tmp", "drwxrwxrwt")

        root.children["home"] = home
        root.children["etc"] = etc
        root.children["var"] = varDir
        root.children["tmp"] = tmp
    }

    fun getPromptPath(): String =
        if (currentPath.isEmpty()) "/" else "/" + currentPath.joinToString("/")

    private fun resolvePathTokens(pathArg: String): List<String> {
        val tokens = if (pathArg.startsWith("/")) mutableListOf() else currentPath.toMutableList()
        pathArg.split("/").forEach { part ->
            when (part) {
                "", "." -> {}
                ".." -> if (tokens.isNotEmpty()) tokens.removeAt(tokens.lastIndex)
                "~" -> {
                    tokens.clear()
                    tokens.addAll(listOf("home", "operator"))
                }
                else -> tokens.add(part)
            }
        }
        return tokens
    }

    private fun getNode(tokens: List<String>): FsNode? {
        var curr: FsNode = root
        for (t in tokens) {
            val dir = curr as? FsNode.Dir ?: return null
            curr = dir.children[t] ?: return null
        }
        return curr
    }

    fun execute(rawCommand: String): Pair<String, Boolean> {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return "" to false

        val parts = trimmed.split(Regex("\\s+"))
        val cmd = parts[0]
        val args = parts.drop(1)

        return when (cmd) {
            "clear" -> "__CLEAR__" to false
            "help" -> """
                Supported Sandboxed Commands:
                pwd            Print current directory
                ls [-la]       List files and permissions
                cd <dir>       Change directory (~, .., /var/log)
                mkdir <name>   Create a new directory
                touch <file>   Create an empty sample file
                cat <file>     Display file contents
                whoami         Show current simulated user
                date           Show current timestamp
                echo <text>    Print text output
                uname [-a]     Display simulated kernel/system info
                find <dir>     Search files recursively (supports -name <pattern>)
                clear          Clear terminal output
            """.trimIndent() to false
            "pwd" -> getPromptPath() to false
            "whoami" -> "operator" to false
            "id" -> "uid=1000(operator) gid=1000(secops) groups=1000(secops)" to false
            "date" -> SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US).format(Date()) to false
            "uname" -> (
                if (args.contains("-a")) "Linux cyber-sandbox 6.8.0-hardened #1 SMP PREEMPT_DYNAMIC x86_64 GNU/Linux (Simulated)"
                else "Linux"
            ) to false
            "echo" -> args.joinToString(" ").trim('"') to false
            "ls" -> {
                val showDetails = args.any { it.startsWith("-") && ("l" in it || "a" in it) }
                val targetArg = args.firstOrNull { !it.startsWith("-") }
                val tokens = if (targetArg != null) resolvePathTokens(targetArg) else currentPath
                val node = getNode(tokens) ?: return "ls: cannot access '${targetArg ?: "."}': No such file or directory" to true
                when (node) {
                    is FsNode.File -> if (showDetails) "${node.permissions} 1 ${node.owner} secops ${node.content.length} ${node.name}" else node.name
                    is FsNode.Dir -> {
                        if (node.children.isEmpty()) "(empty directory)"
                        else node.children.values.sortedBy { it.name }.joinToString(if (showDetails) "\n" else "  ") { child ->
                            if (showDetails) {
                                val size = if (child is FsNode.File) child.content.length else 4096
                                "${child.permissions} 1 ${child.owner} secops ${size.toString().padStart(5)} ${child.name}"
                            } else {
                                if (child is FsNode.Dir) "${child.name}/" else child.name
                            }
                        }
                    }
                } to false
            }
            "cd" -> {
                val target = args.firstOrNull() ?: "~"
                val tokens = resolvePathTokens(target)
                val node = getNode(tokens)
                when {
                    node == null -> "cd: $target: No such file or directory" to true
                    node !is FsNode.Dir -> "cd: $target: Not a directory" to true
                    else -> {
                        currentPath = tokens.toMutableList()
                        "" to false
                    }
                }
            }
            "mkdir" -> {
                val name = args.firstOrNull() ?: return "mkdir: missing operand" to true
                val parent = getNode(currentPath) as? FsNode.Dir ?: return "mkdir: invalid cwd" to true
                val cleanName = name.substringAfterLast("/")
                if (cleanName.isBlank() || "/" in name) {
                    "mkdir: create directories inside current directory in this sandbox (e.g. mkdir audit)" to true
                } else if (cleanName in parent.children) {
                    "mkdir: cannot create directory '$cleanName': File exists" to true
                } else {
                    parent.children[cleanName] = FsNode.Dir(cleanName)
                    "Directory '$cleanName' created." to false
                }
            }
            "touch" -> {
                val name = args.firstOrNull() ?: return "touch: missing file operand" to true
                val parent = getNode(currentPath) as? FsNode.Dir ?: return "touch: invalid cwd" to true
                val cleanName = name.substringAfterLast("/")
                if (cleanName !in parent.children) {
                    parent.children[cleanName] = FsNode.File(cleanName, "")
                }
                "" to false
            }
            "cat" -> {
                val target = args.firstOrNull() ?: return "cat: missing file operand" to true
                val node = getNode(resolvePathTokens(target))
                when {
                    node == null -> "cat: $target: No such file or directory" to true
                    node is FsNode.Dir -> "cat: $target: Is a directory" to true
                    node is FsNode.File -> (node.content.ifEmpty { "(empty file)" }) to false
                    else -> "" to false
                }
            }
            "find" -> {
                val startArg = args.firstOrNull { !it.startsWith("-") } ?: "."
                val nameIdx = args.indexOf("-name")
                val pattern = if (nameIdx >= 0 && nameIdx + 1 < args.size) args[nameIdx + 1].trim('"', '\'') else null
                val startTokens = resolvePathTokens(startArg)
                val startNode = getNode(startTokens) ?: return "find: '$startArg': No such file or directory" to true
                val matches = mutableListOf<String>()
                fun walk(prefix: String, node: FsNode) {
                    val full = if (prefix == "/") "/${node.name}".replace("//", "/") else "$prefix/${node.name}"
                    val display = if (node === root) "/" else full
                    if (pattern == null || matchesGlob(node.name, pattern)) {
                        matches += display
                    }
                    if (node is FsNode.Dir) {
                        node.children.values.forEach { walk(if (node === root) "" else display, it) }
                    }
                }
                val basePrefix = if (startTokens.isEmpty()) "" else "/" + startTokens.dropLast(1).joinToString("/")
                walk(basePrefix, startNode)
                matches.joinToString("\n").ifEmpty { "(no matches)" } to false
            }
            else -> "$cmd: command not supported in sandbox. Type 'help' for available commands." to true
        }
    }

    private fun matchesGlob(name: String, pattern: String): Boolean {
        val regex = Regex("^" + Regex.escape(pattern).replace("\\*", ".*").replace("\\?", ".") + "$")
        return regex.matches(name)
    }
}

// 2. Port & Service Learning Lab Data
data class PortServiceInfo(
    val port: String,
    val protocol: String,
    val service: String,
    val purpose: String,
    val risks: String,
    val defensiveRecommendations: String
)

data class SimulatedHostScan(
    val hostLabel: String,
    val environment: String,
    val openPorts: List<Pair<String, String>>, // Port -> Risk note
    val summary: String
)

object PortLabData {
    val ports = listOf(
        PortServiceInfo("20/21", "TCP", "FTP", "File Transfer Protocol for uploading and downloading files.", "Transmits credentials and files in cleartext; vulnerable to credential sniffing and anonymous login misconfigurations.", "Replace with SFTP (port 22) or FTPS; disable anonymous access and restrict IP allowlists."),
        PortServiceInfo("22", "TCP", "SSH", "Secure Shell for encrypted remote administration and file transfer.", "Brute-force password attempts, outdated cipher suites, or exposed root login.", "Disable root login and password authentication; enforce Ed25519 keys, fail2ban, and VPN/bastion access."),
        PortServiceInfo("23", "TCP", "Telnet", "Legacy unencrypted remote terminal protocol.", "All keystrokes, usernames, and passwords travel in plaintext over the network.", "Disable Telnet completely and migrate all management interfaces to SSH."),
        PortServiceInfo("25", "TCP", "SMTP", "Simple Mail Transfer Protocol for routing email between mail servers.", "Open relays enable spam/phishing abuse; missing TLS allows message interception.", "Require STARTTLS, disable open relaying, and enforce SPF, DKIM, and DMARC."),
        PortServiceInfo("53", "UDP/TCP", "DNS", "Domain Name System translating domain names to IP addresses.", "DNS cache poisoning, amplification DDoS via open resolvers, and unencrypted query snooping.", "Restrict recursion to internal clients, enable DNSSEC, and support DoH/DoT."),
        PortServiceInfo("80", "TCP", "HTTP", "Hypertext Transfer Protocol for unencrypted web traffic.", "Plaintext transport allows passive eavesdropping, session hijacking, and content tampering.", "Redirect all HTTP (80) traffic to HTTPS (443) and enforce HSTS."),
        PortServiceInfo("443", "TCP", "HTTPS", "HTTP encrypted inside TLS for secure web & API communications.", "Deprecated TLS 1.0/1.1, weak ciphers, expired certificates, or missing security headers.", "Enforce TLS 1.2/1.3, automate certificate renewal, and configure CSP/HSTS headers."),
        PortServiceInfo("3306", "TCP", "MySQL", "Relational database network listener.", "Public internet exposure invites brute-force attacks and exploitation of DB flaws.", "Bind MySQL to 127.0.0.1 or private VPC subnets only; require TLS and least-privilege accounts."),
        PortServiceInfo("5432", "TCP", "PostgreSQL", "Enterprise relational database server port.", "Exposed pg_hba.conf trust auth or weak credentials can expose entire datasets.", "Isolate behind private subnets, enforce scram-sha-256 auth, and require SSL connections."),
        PortServiceInfo("8080", "TCP", "HTTP-Alt", "Common alternate port for web proxies, dev servers, and admin consoles.", "Debug consoles or unauthenticated admin dashboards accidentally left reachable.", "Disable dev endpoints in production, place behind an authenticating reverse proxy, and firewall port 8080.")
    )

    val simulatedHosts = listOf(
        SimulatedHostScan(
            "training-web-01.lab",
            "SIMULATED TRAINING HOST — Public Web Tier",
            listOf("80/TCP (HTTP)" to "Medium: Redirects missing on /login", "443/TCP (HTTPS)" to "Info: TLS 1.3 active", "22/TCP (SSH)" to "Low: Key-only auth enabled"),
            "Simulated scan shows web tier ports. Recommend enforcing HTTP->HTTPS 301 redirect and restricting port 22 to bastion IP."
        ),
        SimulatedHostScan(
            "legacy-intranet.lab",
            "SIMULATED TRAINING HOST — Legacy Internal App",
            listOf("21/TCP (FTP)" to "High: Cleartext FTP service active", "23/TCP (Telnet)" to "Critical: Unencrypted Telnet daemon exposed", "3306/TCP (MySQL)" to "High: Database listening on all interfaces"),
            "Simulated legacy host exhibits severe cleartext and database exposure risks. Decommission Telnet/FTP and bind MySQL to private loopback."
        ),
        SimulatedHostScan(
            "hardened-api.lab",
            "SIMULATED TRAINING HOST — Hardened Microservice",
            listOf("443/TCP (HTTPS)" to "Info: TLS 1.3 + HSTS + strict security headers verified"),
            "Minimal attack surface: only HTTPS 443 exposed via TLS-terminating gateway."
        )
    )
}

// 3. Isolated SQL Injection & XSS Lab Simulators
data class SqlSimulationOutcome(
    val queryExecuted: String,
    val authenticated: Boolean,
    val returnedRows: List<String>,
    val explanation: String
)

object InjectionLabsEngine {
    private val sampleUsers = listOf(
        Triple("alice", "S3cur3!Pass", "Analyst"),
        Triple("admin", "Adm1n#Vault99", "Administrator"),
        Triple("student", "LabUser2026", "Learner")
    )

    fun simulateSqlLogin(username: String, password: String, useParameterized: Boolean): SqlSimulationOutcome {
        return if (useParameterized) {
            val queryDisplay = "SELECT username, role FROM users WHERE username = ? AND password_hash = HASH(?)\n  -- Bound parameters: [param1=\"$username\", param2=\"***\"]"
            val match = sampleUsers.firstOrNull { it.first == username && it.second == password }
            if (match != null) {
                SqlSimulationOutcome(
                    queryExecuted = queryDisplay,
                    authenticated = true,
                    returnedRows = listOf("user=${match.first}, role=${match.third}"),
                    explanation = "Parameterized query bound your input strictly as literal data. Exact credentials matched."
                )
            } else {
                SqlSimulationOutcome(
                    queryExecuted = queryDisplay,
                    authenticated = false,
                    returnedRows = emptyList(),
                    explanation = "SAFE: Even if input contains quotes or OR clauses, the SQL parser treats the entire string as literal text, so authentication fails cleanly."
                )
            }
        } else {
            val queryDisplay = "SELECT username, role FROM users WHERE username = '$username' AND password = '$password'"
            val lower = username.lowercase(Locale.US)
            val bypassed = ("' or '1'='1" in lower) || ("' or 1=1" in lower) || ("'--" in lower) || ("' or 'a'='a" in lower)
            if (bypassed) {
                SqlSimulationOutcome(
                    queryExecuted = queryDisplay,
                    authenticated = true,
                    returnedRows = sampleUsers.map { "user=${it.first}, role=${it.third}" },
                    explanation = "VULNERABLE: Unescaped quotes broke out of the string literal and changed the WHERE condition to evaluate TRUE, returning all simulated user rows!"
                )
            } else {
                val match = sampleUsers.firstOrNull { it.first == username && it.second == password }
                SqlSimulationOutcome(
                    queryExecuted = queryDisplay,
                    authenticated = match != null,
                    returnedRows = if (match != null) listOf("user=${match.first}, role=${match.third}") else emptyList(),
                    explanation = if (match != null) "Matched user credentials." else "No rows matched. Try the educational SQLi demonstration payload `' OR '1'='1` in Vulnerable mode, then switch to Parameterized mode to see it neutralized."
                )
            }
        }
    }

    data class XssSimulationOutcome(
        val renderedPreview: String,
        val rawHtmlOrEscaped: String,
        val scriptDetected: Boolean,
        val explanation: String
    )

    fun simulateXssRender(input: String, safeEncodingEnabled: Boolean): XssSimulationOutcome {
        val lower = input.lowercase(Locale.US)
        val hasDangerousTag = "<script" in lower || "onerror=" in lower || "onload=" in lower || "javascript:" in lower
        return if (safeEncodingEnabled) {
            val escaped = input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
            XssSimulationOutcome(
                renderedPreview = input,
                rawHtmlOrEscaped = "<div id=\"greeting\">$escaped</div>\n<!-- CSP Header: Content-Security-Policy: default-src 'self'; script-src 'self' -->",
                scriptDetected = false,
                explanation = "SAFE: Output encoding converted special HTML characters (<, >, \", ') into harmless character entities, and textContent/Compose Text binds data without HTML parsing."
            )
        } else {
            XssSimulationOutcome(
                renderedPreview = if (hasDangerousTag) "[SIMULATED ALERT TRIGGERED IN ISOLATED LAB] Payload parsed as active DOM element!" else input,
                rawHtmlOrEscaped = "<div id=\"greeting\">$input</div>  <!-- UNSAFE innerHTML sink! -->",
                scriptDetected = hasDangerousTag,
                explanation = if (hasDangerousTag) {
                    "VULNERABLE: Concatenating untrusted input into innerHTML caused the browser DOM parser to interpret tags/event handlers as executable code (simulated safely here without running JS)."
                } else {
                    "Try entering a harmless educational test pattern like `<img src=x onerror=alert('XSS')>` to compare Unsafe innerHTML vs Safe Output Encoding."
                }
            )
        }
    }
}

// 4. Simulated Training Vulnerability Assessments + Wi-Fi Academy Data
data class TrainingVulnerabilityFinding(
    val name: String,
    val severity: String,
    val affectedComponent: String,
    val description: String,
    val impact: String,
    val recommendedFix: String,
    val reference: String
)

data class TrainingAssessmentDataset(
    val id: String,
    val environmentName: String,
    val summary: String,
    val findings: List<TrainingVulnerabilityFinding>
)

object VulnerabilityTrainingData {
    val datasets = listOf(
        TrainingAssessmentDataset(
            "acme_shop",
            "Acme Demo E-Commerce (SIMULATED TRAINING DATA)",
            "Predefined training dataset representing common OWASP web misconfigurations.",
            listOf(
                TrainingVulnerabilityFinding(
                    "SQL Injection in Legacy Search Filter",
                    "Critical",
                    "/api/v1/products?category= (Simulated)",
                    "Concatenated user query parameter directly into SQL WHERE clause.",
                    "Unauthorized read access to simulated product and order tables.",
                    "Replace string concatenation with parameterized PreparedStatement queries.",
                    "OWASP A03:2021 / CWE-89"
                ),
                TrainingVulnerabilityFinding(
                    "Missing HttpOnly Flag on Session Cookie",
                    "Medium",
                    "Set-Cookie: SID= (Simulated)",
                    "Session identifier cookie accessible via client-side JavaScript.",
                    "Increases session hijacking impact if an XSS flaw occurs.",
                    "Set HttpOnly, Secure, and SameSite=Lax attributes on all session cookies.",
                    "OWASP A05:2021 / CWE-1004"
                ),
                TrainingVulnerabilityFinding(
                    "Verbose Server Version Banner",
                    "Informational",
                    "HTTP Response Header (Simulated)",
                    "Server header reveals exact runtime patch version.",
                    "Aids automated fingerprinting during reconnaissance.",
                    "Suppress detailed version tokens in reverse proxy configuration.",
                    "OWASP WSTG-INFO-02"
                )
            )
        ),
        TrainingAssessmentDataset(
            "fintech_api",
            "Training FinTech API (SIMULATED TRAINING DATA)",
            "Predefined training dataset focusing on API authorization and transport security.",
            listOf(
                TrainingVulnerabilityFinding(
                    "Broken Object Level Authorization (IDOR)",
                    "High",
                    "GET /api/statements/{id} (Simulated)",
                    "Endpoint fetches statement record without verifying authenticated user ownership.",
                    "Authenticated users could view another customer's statement ID.",
                    "Verify resource.ownerUid == auth.uid on every document read and write.",
                    "OWASP API1:2023"
                ),
                TrainingVulnerabilityFinding(
                    "TLS 1.1 Protocol Still Accepted",
                    "Medium",
                    "Load Balancer Port 443 (Simulated)",
                    "Legacy TLS 1.1 cipher suite enabled for backwards compatibility.",
                    "Exposes connections to known legacy protocol weaknesses.",
                    "Disable TLS 1.0/1.1 and restrict to TLS 1.2+ and TLS 1.3.",
                    "NIST SP 800-52r2"
                )
            )
        )
    )
}

object WifiAcademyData {
    val topics = listOf(
        "WPA2 vs WPA3 (SAE)" to "WPA3 replaces WPA2's 4-way PSK handshake with Simultaneous Authentication of Equals (SAE), protecting against offline dictionary attacks and providing forward secrecy.",
        "Router Administration Hardening" to "Change default router admin passwords immediately, disable remote WAN administration, disable WPS (Wi-Fi Protected Setup), and disable UPnP if unused.",
        "Guest Network Isolation" to "Place IoT devices and visitors on a separate Guest SSID with Client Isolation enabled so smart devices cannot reach primary laptops or NAS servers.",
        "Firmware & DNS Security" to "Enable automatic router firmware updates and configure encrypted DNS (DoH/DoT) or trusted DNS resolvers to block malicious domains."
    )

    val checklistItems = listOf(
        "Enable WPA3-Personal (or WPA2/WPA3-Transition with AES-CCMP only)",
        "Use a random 16+ character Wi-Fi passphrase",
        "Change default router admin username & password",
        "Disable WPS (Wi-Fi Protected Setup) PIN authentication",
        "Disable Remote Management over the public WAN",
        "Enable Guest Network with AP/Client Isolation for visitors & IoT",
        "Verify router firmware is updated to the latest vendor patch"
    )

    val quiz = listOf(
        QuizQuestion("Which handshake improvement in WPA3 defends against offline password dictionary attacks?", listOf("WEP IV", "SAE (Simultaneous Authentication of Equals)", "TKIP", "WPS PIN"), 1, "WPA3's Dragonfly/SAE handshake prevents offline brute-force captures."),
        QuizQuestion("Why should WPS (Wi-Fi Protected Setup) PIN be disabled on routers?", listOf("It slows down 5GHz speed", "Its 8-digit PIN design can be brute-forced rapidly", "It disables DHCP", "It blocks HTTPS"), 1, "WPS PIN verification leaks half the PIN at a time, making it weak."),
        QuizQuestion("What is the main security benefit of a Guest SSID with Client Isolation?", listOf("Doubles internet bandwidth", "Prevents guest/IoT devices from communicating with your private LAN devices", "Disables router passwords", "Replaces WPA3"), 1, "Network segmentation limits lateral movement from untrusted devices.")
    )
}
