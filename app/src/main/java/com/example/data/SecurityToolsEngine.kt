package com.example.data

import com.example.core.SsrfValidator
import com.example.core.UrlValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.net.ssl.HttpsURLConnection

data class WebsiteFinding(
    val title: String,
    val severity: String,
    val evidence: String,
    val explanation: String,
    val recommendation: String
)

data class WebsiteHeaderStatus(
    val name: String,
    val status: String, // "Present", "Missing", "Not tested"
    val value: String
)

data class WebsiteAuditResult(
    val normalizedUrl: String,
    val host: String,
    val resolvedIp: String,
    val httpStatusCode: Int?,
    val httpsAvailable: String,
    val tlsProtocol: String,
    val tlsCipher: String,
    val certSubject: String,
    val certIssuer: String,
    val certExpiry: String,
    val headerStatuses: List<WebsiteHeaderStatus>,
    val cookieNotes: List<String>,
    val serverTechInfo: String,
    val overallAssessment: String,
    val findings: List<WebsiteFinding>,
    val checklist: List<String>,
    val checkedAt: String
)

data class DnsRecordEntry(
    val type: String,
    val name: String,
    val ttl: Int,
    val data: String
)

data class DnsLookupResult(
    val domain: String,
    val source: String,
    val retrievedAt: String,
    val records: List<DnsRecordEntry>
)

data class CveLookupResult(
    val cveId: String,
    val description: String,
    val severity: String,
    val baseScore: String,
    val vector: String,
    val published: String,
    val references: List<String>,
    val source: String
)

data class SubnetCalculation(
    val networkAddress: String,
    val broadcastAddress: String,
    val subnetMask: String,
    val wildcardMask: String,
    val firstUsable: String,
    val lastUsable: String,
    val usableHosts: Long,
    val cidr: Int,
    val ipClassAndScope: String
)

data class PasswordAnalysis(
    val scoreOutOf100: Int,
    val label: String,
    val length: Int,
    val hasLower: Boolean,
    val hasUpper: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean,
    val estimatedEntropyBits: Int,
    val isCommonOrPattern: Boolean,
    val warningMessage: String?,
    val recommendations: List<String>
)

object SecurityToolsEngine {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var lastWebsiteAuditMs = 0L

    suspend fun analyzeWebsitePassively(rawUrl: String): WebsiteAuditResult = withContext(Dispatchers.IO) {
        val nowMs = System.currentTimeMillis()
        if (nowMs - lastWebsiteAuditMs < 2500L) {
            throw IllegalStateException("Rate limit active: please wait a moment between passive checks.")
        }
        lastWebsiteAuditMs = nowMs

        val validation = SsrfValidator.validatePublicUrl(rawUrl)
        if (validation is UrlValidationResult.Invalid) {
            throw IllegalArgumentException(validation.reason)
        }
        val valid = validation as UrlValidationResult.Valid

        val request = Request.Builder()
            .url(valid.normalizedUrl)
            .get()
            .header("User-Agent", "CyberAIPro-PassiveSecurityAuditor/1.0")
            .build()

        var statusCode: Int? = null
        var headersMap: Map<String, List<String>> = emptyMap()
        var tlsProtocol = "Not tested"
        var tlsCipher = "Not tested"
        var certSubject = "Not tested"
        var certIssuer = "Not tested"
        var certExpiry = "Not tested"
        var httpsAvailable = if (valid.normalizedUrl.startsWith("https://")) "Yes" else "No (HTTP requested)"

        httpClient.newCall(request).execute().use { response ->
            statusCode = response.code
            headersMap = response.headers.toMultimap()
            response.handshake?.let { hs ->
                tlsProtocol = hs.tlsVersion.javaName
                tlsCipher = hs.cipherSuite.javaName
                val leaf = hs.peerCertificates.firstOrNull() as? X509Certificate
                if (leaf != null) {
                    certSubject = leaf.subjectX500Principal.name
                    certIssuer = leaf.issuerX500Principal.name
                    val daysLeft = TimeUnit.MILLISECONDS.toDays(leaf.notAfter.time - System.currentTimeMillis())
                    val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(leaf.notAfter)
                    certExpiry = "$dateStr ($daysLeft days remaining)"
                }
            }
        }

        // If user entered http://, also passively check whether https:// handshake succeeds
        if (valid.normalizedUrl.startsWith("http://")) {
            val httpsUrl = "https://${valid.host}/"
            try {
                val conn = java.net.URL(httpsUrl).openConnection() as HttpsURLConnection
                conn.instanceFollowRedirects = false
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                conn.requestMethod = "HEAD"
                conn.connect()
                httpsAvailable = "Available (HTTPS reachable on 443)"
                conn.disconnect()
            } catch (_: Exception) {
                httpsAvailable = "Unavailable or failed handshake"
            }
        }

        fun headerVal(name: String): String? =
            headersMap.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.joinToString("; ")

        val csp = headerVal("Content-Security-Policy")
        val hsts = headerVal("Strict-Transport-Security")
        val xcto = headerVal("X-Content-Type-Options")
        val refPol = headerVal("Referrer-Policy")
        val xfo = headerVal("X-Frame-Options")
        val permPol = headerVal("Permissions-Policy")

        val headerStatuses = listOf(
            WebsiteHeaderStatus("Content-Security-Policy", if (csp != null) "Present" else "Missing", csp ?: "Not set"),
            WebsiteHeaderStatus("Strict-Transport-Security", if (hsts != null) "Present" else "Missing", hsts ?: "Not set"),
            WebsiteHeaderStatus("X-Content-Type-Options", if (xcto != null) "Present" else "Missing", xcto ?: "Not set"),
            WebsiteHeaderStatus("Referrer-Policy", if (refPol != null) "Present" else "Missing", refPol ?: "Not set"),
            WebsiteHeaderStatus("X-Frame-Options", if (xfo != null) "Present" else "Missing", xfo ?: "Not set"),
            WebsiteHeaderStatus("Permissions-Policy", if (permPol != null) "Present" else "Missing", permPol ?: "Not set")
        )

        val setCookies = headersMap.entries
            .firstOrNull { it.key.equals("Set-Cookie", ignoreCase = true) }
            ?.value.orEmpty()
        val cookieNotes = if (setCookies.isEmpty()) {
            listOf("No Set-Cookie headers observed on initial response (Not tested for authenticated pages).")
        } else {
            setCookies.mapIndexed { i, raw ->
                val name = raw.substringBefore("=").take(40)
                val lower = raw.lowercase(Locale.US)
                val hasSecure = "secure" in lower
                val hasHttpOnly = "httponly" in lower
                val hasSameSite = "samesite" in lower
                "Cookie #${i + 1} ($name): Secure=$hasSecure, HttpOnly=$hasHttpOnly, SameSite=$hasSameSite"
            }
        }

        val serverHdr = headerVal("Server")
        val poweredBy = headerVal("X-Powered-By")
        val serverTechInfo = buildList {
            if (serverHdr != null) add("Server: $serverHdr")
            if (poweredBy != null) add("X-Powered-By: $poweredBy")
        }.ifEmpty { listOf("No verbose Server/X-Powered-By banner exposed") }.joinToString(" | ")

        val findings = mutableListOf<WebsiteFinding>()
        if (valid.normalizedUrl.startsWith("http://")) {
            findings += WebsiteFinding(
                "Unencrypted HTTP URL Assessed",
                "High",
                "Requested URL used plaintext http:// scheme",
                "Unencrypted HTTP exposes traffic to interception and tampering.",
                "Redirect all HTTP requests permanently (301) to HTTPS and enable HSTS."
            )
        }
        if (hsts == null) {
            findings += WebsiteFinding(
                "Missing Strict-Transport-Security (HSTS)",
                "Medium",
                "Strict-Transport-Security header absent in response",
                "Without HSTS, first-hop requests may be vulnerable to SSL stripping.",
                "Add header: Strict-Transport-Security: max-age=31536000; includeSubDomains"
            )
        }
        if (csp == null) {
            findings += WebsiteFinding(
                "Missing Content-Security-Policy (CSP)",
                "Medium",
                "Content-Security-Policy header absent",
                "CSP provides defense-in-depth against Cross-Site Scripting and unauthorized script loads.",
                "Define a strict Content-Security-Policy restricting script-src and object-src."
            )
        }
        if (xcto == null || !xcto.equals("nosniff", ignoreCase = true)) {
            findings += WebsiteFinding(
                "Missing or Weak X-Content-Type-Options",
                "Low",
                "X-Content-Type-Options value: ${xcto ?: "absent"}",
                "Browsers may MIME-sniff responses away from declared content types.",
                "Set X-Content-Type-Options: nosniff"
            )
        }
        if (refPol == null) {
            findings += WebsiteFinding(
                "Missing Referrer-Policy Header",
                "Low",
                "Referrer-Policy header absent",
                "Default referrer behavior may leak query path context to external origins.",
                "Set Referrer-Policy: strict-origin-when-cross-origin"
            )
        }
        if (poweredBy != null) {
            findings += WebsiteFinding(
                "Technology Banner Exposed via X-Powered-By",
                "Informational",
                "X-Powered-By: $poweredBy",
                "Exposing framework versions assists attackers during passive reconnaissance.",
                "Disable X-Powered-By response header in server configuration."
            )
        }
        setCookies.forEachIndexed { idx, raw ->
            val lower = raw.lowercase(Locale.US)
            if ("secure" !in lower || "httponly" !in lower) {
                findings += WebsiteFinding(
                    "Cookie Missing Defensive Flags (#${idx + 1})",
                    "Medium",
                    "Set-Cookie missing Secure or HttpOnly attribute",
                    "Cookies lacking Secure or HttpOnly are more exposed to interception or script access.",
                    "Add Secure; HttpOnly; SameSite=Lax (or Strict) to sensitive cookies."
                )
            }
        }
        if (findings.isEmpty()) {
            findings += WebsiteFinding(
                "Strong Passive Baseline Observed",
                "Informational",
                "TLS active and core HTTP security headers present",
                "No obvious passive header omissions were detected on the tested URL.",
                "Continue periodic dependency, access-control, and configuration reviews."
            )
        }

        val checklist = listOf(
            "Enforce HTTPS with TLS 1.2/1.3 and monitor X.509 expiration",
            "Configure Strict-Transport-Security (HSTS)",
            "Deploy strict Content-Security-Policy",
            "Set X-Content-Type-Options: nosniff and Referrer-Policy",
            "Ensure all session cookies set Secure, HttpOnly, SameSite"
        )

        val assessment = when {
            findings.any { it.severity == "High" || it.severity == "Critical" } ->
                "High-priority transport/configuration improvements recommended."
            findings.any { it.severity == "Medium" } ->
                "Moderate passive hardening opportunities identified."
            else -> "Solid passive security header posture."
        }

        WebsiteAuditResult(
            normalizedUrl = valid.normalizedUrl,
            host = valid.host,
            resolvedIp = valid.resolvedIp,
            httpStatusCode = statusCode,
            httpsAvailable = httpsAvailable,
            tlsProtocol = tlsProtocol,
            tlsCipher = tlsCipher,
            certSubject = certSubject,
            certIssuer = certIssuer,
            certExpiry = certExpiry,
            headerStatuses = headerStatuses,
            cookieNotes = cookieNotes,
            serverTechInfo = serverTechInfo,
            overallAssessment = assessment,
            findings = findings,
            checklist = checklist,
            checkedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(Date())
        )
    }

    suspend fun lookupDnsRecords(domain: String, recordTypes: List<String> = listOf("A", "AAAA", "MX", "TXT", "CNAME")): DnsLookupResult =
        withContext(Dispatchers.IO) {
            val cleanDomain = domain.trim().lowercase().trimEnd('.')
            if (!SsrfValidator.isValidPublicDomain(cleanDomain)) {
                throw IllegalArgumentException("Please enter a valid public domain name (e.g., example.com). Local/internal names are blocked.")
            }
            val results = mutableListOf<DnsRecordEntry>()
            for (type in recordTypes) {
                val encodedName = URLEncoder.encode(cleanDomain, "UTF-8")
                val url = "https://dns.google/resolve?name=$encodedName&type=$type"
                val req = Request.Builder().url(url).header("Accept", "application/dns-json").build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        throw IllegalStateException("DNS lookup service returned HTTP ${resp.code}.")
                    }
                    val body = resp.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val answers = json.optJSONArray("Answer")
                    if (answers != null) {
                        for (i in 0 until answers.length()) {
                            val item = answers.getJSONObject(i)
                            results += DnsRecordEntry(
                                type = type,
                                name = item.optString("name", cleanDomain),
                                ttl = item.optInt("TTL", 0),
                                data = item.optString("data", "")
                            )
                        }
                    }
                }
            }
            DnsLookupResult(
                domain = cleanDomain,
                source = "Google Public DNS over HTTPS (dns.google)",
                retrievedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(Date()),
                records = results
            )
        }

    suspend fun lookupCveFromNvd(rawCveId: String): CveLookupResult = withContext(Dispatchers.IO) {
        val cveId = rawCveId.trim().uppercase(Locale.US)
        if (!Regex("^CVE-\\d{4}-\\d{4,}$").matches(cveId)) {
            throw IllegalArgumentException("Enter a valid CVE identifier (e.g., CVE-2021-44228).")
        }
        val url = "https://services.nvd.nist.gov/rest/json/cves/2.0?cveId=$cveId"
        val req = Request.Builder().url(url).header("User-Agent", "CyberAIPro/1.0").build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("NIST NVD API returned HTTP ${resp.code}. Try again in a moment.")
            }
            val body = resp.body?.string().orEmpty()
            val root = JSONObject(body)
            val vulns = root.optJSONArray("vulnerabilities")
            if (vulns == null || vulns.length() == 0) {
                throw IllegalStateException("No NVD record found for $cveId.")
            }
            val cveObj = vulns.getJSONObject(0).getJSONObject("cve")
            val descArr = cveObj.optJSONArray("descriptions")
            var desc = "No description available."
            if (descArr != null) {
                for (i in 0 until descArr.length()) {
                    val d = descArr.getJSONObject(i)
                    if (d.optString("lang") == "en") {
                        desc = d.optString("value")
                        break
                    }
                }
            }
            var severity = "Informational"
            var baseScore = "N/A"
            var vector = "N/A"
            val metrics = cveObj.optJSONObject("metrics")
            val v31 = metrics?.optJSONArray("cvssMetricV31") ?: metrics?.optJSONArray("cvssMetricV30")
            if (v31 != null && v31.length() > 0) {
                val cvssData = v31.getJSONObject(0).getJSONObject("cvssData")
                baseScore = cvssData.optDouble("baseScore", 0.0).toString()
                severity = cvssData.optString("baseSeverity", "Informational")
                    .lowercase().replaceFirstChar { it.uppercase() }
                vector = cvssData.optString("vectorString", "N/A")
            }
            val refsArr = cveObj.optJSONArray("references")
            val refs = buildList {
                if (refsArr != null) {
                    for (i in 0 until minOf(refsArr.length(), 4)) {
                        add(refsArr.getJSONObject(i).optString("url"))
                    }
                }
            }
            CveLookupResult(
                cveId = cveId,
                description = desc,
                severity = severity,
                baseScore = baseScore,
                vector = vector,
                published = cveObj.optString("published", "").take(10),
                references = refs,
                source = "NIST National Vulnerability Database (NVD API 2.0)"
            )
        }
    }

    fun calculateSubnet(ipInput: String, cidr: Int): SubnetCalculation {
        require(cidr in 0..32) { "CIDR must be between 0 and 32." }
        val parts = ipInput.trim().split(".")
        require(parts.size == 4) { "Enter a valid IPv4 address (e.g., 192.168.10.25)." }
        val octets = parts.map {
            val n = it.toIntOrNull() ?: throw IllegalArgumentException("Invalid IPv4 octet: $it")
            require(n in 0..255) { "IPv4 octets must be 0..255." }
            n.toLong()
        }
        val ipInt = (octets[0] shl 24) or (octets[1] shl 16) or (octets[2] shl 8) or octets[3]
        val maskInt = if (cidr == 0) 0L else (0xFFFFFFFFL shl (32 - cidr)) and 0xFFFFFFFFL
        val wildcardInt = maskInt xor 0xFFFFFFFFL
        val networkInt = ipInt and maskInt
        val broadcastInt = networkInt or wildcardInt

        fun fmt(v: Long): String = "${(v shr 24) and 0xFF}.${(v shr 16) and 0xFF}.${(v shr 8) and 0xFF}.${v and 0xFF}"

        val totalAddresses = 1L shl (32 - cidr)
        val usable = when {
            cidr == 32 -> 1L
            cidr == 31 -> 2L
            else -> (totalAddresses - 2L).coerceAtLeast(0L)
        }
        val firstUsable = if (cidr >= 31) fmt(networkInt) else fmt(networkInt + 1)
        val lastUsable = if (cidr >= 31) fmt(broadcastInt) else fmt(broadcastInt - 1)

        val scope = classifyIpAddress(ipInput.trim())
        return SubnetCalculation(
            networkAddress = fmt(networkInt),
            broadcastAddress = fmt(broadcastInt),
            subnetMask = fmt(maskInt),
            wildcardMask = fmt(wildcardInt),
            firstUsable = firstUsable,
            lastUsable = lastUsable,
            usableHosts = usable,
            cidr = cidr,
            ipClassAndScope = scope
        )
    }

    fun classifyIpAddress(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return "Enter an IPv4 or IPv6 address to inspect."
        return try {
            // Check literal numeric format only (never trigger remote lookup on arbitrary strings)
            val isLiteralV4 = Regex("^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$").matches(trimmed)
            val isLiteralV6 = ":" in trimmed
            if (!isLiteralV4 && !isLiteralV6) {
                return "Invalid IP literal format."
            }
            val addr = InetAddress.getByName(trimmed)
            when {
                addr.isLoopbackAddress -> "Loopback Address (Host-local only)"
                addr.isLinkLocalAddress -> "Link-Local Address (169.254.0.0/16 or fe80::/10 — non-routable)"
                addr.isSiteLocalAddress -> "Private RFC 1918 / Site-Local Address (Internal LAN only)"
                addr.isMulticastAddress -> "Multicast Address"
                addr is Inet4Address -> {
                    val b0 = addr.address[0].toInt() and 0xFF
                    val b1 = addr.address[1].toInt() and 0xFF
                    if (b0 == 100 && b1 in 64..127) "Carrier-Grade NAT (100.64.0.0/10)"
                    else "Public Routable IPv4 Address"
                }
                addr is Inet6Address -> {
                    val b0 = addr.address[0].toInt() and 0xFF
                    if ((b0 and 0xFE) == 0xFC) "Unique Local IPv6 Address (fc00::/7 — Private)"
                    else "Public / Global IPv6 Address"
                }
                else -> "Valid IP Address"
            }
        } catch (_: Exception) {
            "Invalid IPv4 or IPv6 address format."
        }
    }

    // Strictly local password analysis (no network, no persistence, no logging)
    private val commonPasswords = setOf(
        "password", "123456", "12345678", "qwerty", "abc123", "monkey", "letmein",
        "dragon", "111111", "baseball", "iloveyou", "trustno1", "sunshine", "princess",
        "admin", "welcome", "shadow", "ashley", "football", "jesus", "michael", "ninja",
        "mustang", "password1", "123456789", "admin123", "root", "passw0rd", "p@ssword"
    )

    fun analyzePasswordLocally(password: String): PasswordAnalysis {
        val len = password.length
        val hasLower = password.any { it.isLowerCase() }
        val hasUpper = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        var pool = 0
        if (hasLower) pool += 26
        if (hasUpper) pool += 26
        if (hasDigit) pool += 10
        if (hasSymbol) pool += 32

        val lower = password.lowercase(Locale.US)
        val isCommon = lower in commonPasswords || (len > 0 && lower.all { it == lower[0] }) ||
            "1234" in lower || "abcd" in lower || "qwerty" in lower

        val entropy = if (len == 0 || pool == 0) 0 else (len * (Math.log(pool.toDouble()) / Math.log(2.0))).toInt()
        var score = 0
        if (len >= 8) score += 20
        if (len >= 12) score += 20
        if (len >= 16) score += 15
        if (hasLower) score += 10
        if (hasUpper) score += 10
        if (hasDigit) score += 10
        if (hasSymbol) score += 15
        if (isCommon) score = (score - 45).coerceAtLeast(5)
        score = score.coerceIn(0, 100)

        val label = when {
            len == 0 -> "Empty"
            score < 35 -> "Weak"
            score < 60 -> "Fair"
            score < 82 -> "Strong"
            else -> "Very Strong"
        }

        val recs = buildList {
            if (len < 12) add("Increase length to at least 12–16 characters.")
            if (!hasUpper) add("Include uppercase letters.")
            if (!hasLower) add("Include lowercase letters.")
            if (!hasDigit) add("Include numeric digits.")
            if (!hasSymbol) add("Include special symbols (e.g., !@#\$%).")
            if (isCommon) add("Avoid dictionary words, repeated characters, or keyboard sequences.")
            if (isEmpty()) add("Strong passphrase! Use a password manager so it stays unique per site.")
        }

        val warning = if (isCommon) "Matches a commonly breached password or predictable sequence." else null

        return PasswordAnalysis(
            scoreOutOf100 = score,
            label = label,
            length = len,
            hasLower = hasLower,
            hasUpper = hasUpper,
            hasDigit = hasDigit,
            hasSymbol = hasSymbol,
            estimatedEntropyBits = entropy,
            isCommonOrPattern = isCommon,
            warningMessage = warning,
            recommendations = recs
        )
    }

    fun generateSecurePassword(length: Int, includeSymbols: Boolean, includeDigits: Boolean): String {
        val safeLen = length.coerceIn(8, 64)
        val lower = "abcdefghijklmnopqrstuvwxyz"
        val upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        val digits = "0123456789"
        val symbols = "!@#\$%^&*()-_=+[]{}?"
        val pool = buildString {
            append(lower)
            append(upper)
            if (includeDigits) append(digits)
            if (includeSymbols) append(symbols)
        }
        val rng = SecureRandom()
        return (0 until safeLen).map { pool[rng.nextInt(pool.length)] }.joinToString("")
    }

    // Local Cryptography Utilities
    fun sha256(input: String): String = hash("SHA-256", input)
    fun sha512(input: String): String = hash("SHA-512", input)

    private fun hash(algo: String, input: String): String {
        val digest = MessageDigest.getInstance(algo).digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun base64Encode(input: String): String =
        Base64.getEncoder().encodeToString(input.toByteArray(Charsets.UTF_8))

    fun base64Decode(input: String): String =
        String(Base64.getDecoder().decode(input.trim()), Charsets.UTF_8)

    fun urlEncode(input: String): String = URLEncoder.encode(input, "UTF-8")
    fun urlDecode(input: String): String = java.net.URLDecoder.decode(input, "UTF-8")
    fun toHex(input: String): String = input.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }
    fun fromHex(hex: String): String {
        val clean = hex.replace(" ", "").trim()
        require(clean.length % 2 == 0) { "Hex string length must be even." }
        val bytes = clean.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        return String(bytes, Charsets.UTF_8)
    }

    fun generateSecureToken(bytesCount: Int = 24): String {
        val bytes = ByteArray(bytesCount.coerceIn(8, 64))
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
