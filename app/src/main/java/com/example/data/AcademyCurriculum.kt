package com.example.data

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AcademyLesson(
    val id: String,
    val levelNumber: Int,
    val orderInLevel: Int,
    val title: String,
    val durationMinutes: Int,
    val overview: String,
    val practicalExample: String,
    val interactiveExercisePrompt: String,
    val interactiveExerciseExpectedHint: String,
    val quiz: List<QuizQuestion>
)

data class AcademyLevelInfo(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val certificateTitle: String
)

object AcademyCurriculum {

    val levels = listOf(
        AcademyLevelInfo(1, "Level 1 — Beginner", "Foundations of Cybersecurity & Networking", "Cybersecurity Foundations Certificate"),
        AcademyLevelInfo(2, "Level 2 — Intermediate", "Linux, Web Architecture & Cryptography", "Systems & Web Security Certificate"),
        AcademyLevelInfo(3, "Level 3 — Advanced", "OWASP Top 10, Secure Coding & Incident Response", "Application Defense Specialist Certificate"),
        AcademyLevelInfo(4, "Level 4 — Professional", "Auditing, Threat Modeling & Digital Forensics", "Professional Security Engineering Certificate")
    )

    val lessons: List<AcademyLesson> = listOf(
        // LEVEL 1 — BEGINNER (7 lessons)
        makeLesson(
            "l1_intro", 1, 1, "Introduction to Cybersecurity", 10,
            "Cybersecurity protects systems, networks, and data from unauthorized access, disruption, or theft. Core goals follow the CIA Triad: Confidentiality (authorized access only), Integrity (accurate, untampered data), and Availability (reliable uptime).",
            "Example Defense:\n• Confidentiality -> Encrypting PII at rest with AES-256 and TLS 1.3 in transit\n• Integrity -> Verifying SHA-256 checksums and HMAC signatures\n• Availability -> Redundant load balancers and rate limiting",
            "Identify which CIA pillar is violated when an attacker alters an invoice total in transit without stealing it.",
            "Integrity (unauthorized modification of data).",
            q("Which triad pillar ensures data has not been altered unexpectedly?", listOf("Availability", "Integrity", "Portability", "Virtualization"), 1, "Integrity guarantees accuracy and trustworthiness against unauthorized modification."),
            q("Encrypting sensitive user records primarily supports which goal?", listOf("Confidentiality", "Denial of Service", "DNS Caching", "Load Balancing"), 0, "Encryption protects Confidentiality so unauthorized parties cannot read data.")
        ),
        makeLesson(
            "l1_ethical_hacking", 1, 2, "What is Ethical Hacking?", 12,
            "Ethical hacking is authorized, scoped security testing conducted with explicit written permission to identify weaknesses before malicious actors exploit them. Authorization separates legal security engineering from unauthorized intrusion.",
            "Rules of Engagement:\n1. Signed authorization & defined IP/domain scope\n2. Non-destructive verification\n3. Confidential reporting & remediation guidance",
            "You discover a bug on a public website without permission. What is the ethical action?",
            "Stop testing immediately and check for a responsible disclosure / security.txt policy.",
            q("What makes a security assessment ethical and legal?", listOf("Using open-source tools", "Explicit written authorization and defined scope", "Testing only at night", "Hiding your IP address"), 1, "Written authorization and strict adherence to scope define ethical hacking."),
            q("Which principle must ethical testers follow during an engagement?", listOf("Minimize disruption and avoid destructive payloads", "Publish raw customer data", "Install persistent backdoors", "Test out-of-scope partners"), 0, "Ethical testers protect system stability and data privacy.")
        ),
        makeLesson(
            "l1_networking", 1, 3, "Computer Networking Basics", 14,
            "Networks move data in structured packets using layered protocols. The OSI 7-layer model and TCP/IP stack separate Physical/Link transmission, IP routing, TCP/UDP transport, and Application protocols like HTTPS.",
            "TCP 3-Way Handshake:\nClient --[SYN]--> Server\nClient <--[SYN-ACK]-- Server\nClient --[ACK]--> Server",
            "Why does HTTPS rely on TCP rather than UDP for standard web pages?",
            "TCP provides reliable, ordered packet delivery and congestion control.",
            q("Which protocol provides reliable, ordered byte-stream delivery?", listOf("UDP", "ICMP", "TCP", "ARP"), 2, "TCP uses sequence numbers and acknowledgments for reliable delivery."),
            q("At which OSI layer do routers forward IP packets?", listOf("Layer 1 Physical", "Layer 3 Network", "Layer 5 Session", "Layer 7 Application"), 1, "Routers inspect IP addresses at Layer 3 (Network layer).")
        ),
        makeLesson(
            "l1_ip_addresses", 1, 4, "IP Addresses", 12,
            "IPv4 uses 32-bit addresses (e.g., 192.168.1.10) while IPv6 uses 128-bit addresses (e.g., 2001:db8::1). RFC 1918 reserves private ranges (10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16) for internal networks behind NAT.",
            "Address Classification:\n• 127.0.0.1 -> Loopback\n• 169.254.169.254 -> Link-local / Cloud Metadata\n• 10.20.0.5 -> Private RFC 1918\n• 93.184.216.34 -> Public routable IP",
            "Classify 172.20.14.8: Public or Private?",
            "Private (falls inside 172.16.0.0/12).",
            q("Which range is reserved for private internal networks?", listOf("8.8.8.0/24", "192.168.0.0/16", "1.1.1.0/24", "172.32.0.0/12"), 1, "192.168.0.0/16 is one of the three RFC 1918 private blocks."),
            q("Why must server-side URL fetchers block 169.254.169.254?", listOf("It slows down CSS", "It is the link-local cloud metadata service", "It is an IPv6 broadcast", "It belongs to DNS root servers"), 1, "Blocking 169.254.169.254 prevents SSRF access to cloud instance credentials.")
        ),
        makeLesson(
            "l1_dns", 1, 5, "DNS Fundamentals", 12,
            "The Domain Name System translates human-readable domain names into IP addresses and service records. Key records include A (IPv4), AAAA (IPv6), MX (mail servers), CNAME (alias), and TXT (SPF/DMARC verification).",
            "Security Controls in DNS:\n• DNSSEC -> Cryptographically signs DNS answers\n• SPF / DKIM / DMARC (via TXT) -> Prevents email spoofing\n• DoH / DoT -> Encrypts DNS queries in transit",
            "Which DNS record type stores SPF and domain ownership verification strings?",
            "TXT record.",
            q("Which DNS record maps a domain to an IPv6 address?", listOf("A", "AAAA", "MX", "PTR"), 1, "AAAA records store 128-bit IPv6 addresses."),
            q("What does DNSSEC protect against?", listOf("SQL injection", "Forged or spoofed DNS responses", "Weak Wi-Fi passwords", "Buffer overflows"), 1, "DNSSEC validates cryptographic signatures on DNS records.")
        ),
        makeLesson(
            "l1_http_https", 1, 6, "HTTP and HTTPS", 14,
            "HTTP is stateless request/response messaging over plaintext TCP. HTTPS wraps HTTP inside TLS, providing server authentication (X.509 certificates), encryption, and tamper detection.",
            "Defensive Security Headers:\nStrict-Transport-Security: max-age=31536000; includeSubDomains\nContent-Security-Policy: default-src 'self'\nX-Content-Type-Options: nosniff",
            "Why should cookies storing session tokens carry Secure and HttpOnly attributes?",
            "Secure restricts transmission to HTTPS; HttpOnly blocks JavaScript document.cookie access.",
            q("What does HSTS (Strict-Transport-Security) enforce?", listOf("Stronger user passwords", "Browsers must only connect over HTTPS", "Automatic database backups", "Port 22 SSH access"), 1, "HSTS prevents protocol downgrade and plaintext HTTP interception."),
            q("Which cookie flag prevents client-side scripts from reading a session cookie?", listOf("Path", "HttpOnly", "Max-Age", "Domain"), 1, "HttpOnly blocks document.cookie access, reducing XSS session theft impact.")
        ),
        makeLesson(
            "l1_os", 1, 7, "Operating System Fundamentals", 12,
            "Operating systems isolate processes, enforce user/kernel privilege rings, and manage filesystem permissions. Least privilege ensures applications and users run with only the minimum permissions required.",
            "POSIX File Mode Example:\n-rw-r----- 1 appadmin secgroup 2048 config.env\nOwner: read/write (6), Group: read (4), Others: none (0)",
            "What risk arises when a web server runs as root/SYSTEM?",
            "Any web application compromise immediately grants full administrative control of the host.",
            q("Why should services run under dedicated non-root accounts?", listOf("Faster CPU clock", "Limits blast radius if compromised (least privilege)", "Larger disk size", "Removes need for TLS"), 1, "Least privilege restricts what an attacker can access if a service is compromised."),
            q("In POSIX permissions, what does chmod 600 private.key grant?", listOf("Everyone can read and write", "Only the owner can read and write", "Executable by all", "Read-only for group"), 1, "600 gives rw- to owner and --- to group and others.")
        ),

        // LEVEL 2 — INTERMEDIATE (7 lessons)
        makeLesson(
            "l2_linux", 2, 1, "Linux Fundamentals", 15,
            "Most cloud servers and security workstations run Linux. Understanding the FHS directory tree (/etc, /var/log, /home, /tmp), users/groups, and service management is essential for defensive administration.",
            "Key Security Directories:\n• /etc/ -> System configs (passwd, ssh/sshd_config)\n• /var/log/ -> Audit and auth logs\n• /tmp/ -> World-writable temp space (mount with noexec)",
            "Where are authentication and system audit logs typically stored on Linux?",
            "/var/log/ (such as /var/log/auth.log or journald).",
            q("Which directory holds primary system configuration files on Linux?", listOf("/bin", "/etc", "/dev", "/proc"), 1, "/etc stores host configuration files."),
            q("Why is /tmp often mounted with noexec on hardened servers?", listOf("To increase RAM", "To prevent executing dropped binaries from temp storage", "To enable SSH", "To compress logs"), 1, "noexec blocks direct execution of scripts or binaries in /tmp.")
        ),
        makeLesson(
            "l2_cli", 2, 2, "Command Line Skills", 14,
            "Mastering shell navigation, file inspection, piping, and search filters allows defenders to inspect logs, verify permissions, and audit running processes rapidly.",
            "Safe Audit Commands:\npwd && ls -la\nfind /var/log -name '*.log'\ngrep -rn 'Failed password' /var/log/auth.log",
            "Which command prints the current working directory path?",
            "pwd",
            q("Which flag combination with ls shows hidden dotfiles and detailed permissions?", listOf("-r", "-la", "-q", "-v"), 1, "-l shows long listing (permissions/owners) and -a includes hidden dotfiles."),
            q("Which command searches recursively for files matching a pattern?", listOf("touch", "find", "whoami", "uname"), 1, "find traverses directory trees by name, type, or permission.")
        ),
        makeLesson(
            "l2_protocols", 2, 3, "Network Protocols", 15,
            "Cleartext legacy protocols (Telnet, FTP, HTTP) expose credentials and data on the wire. Modern architectures enforce encrypted replacements (SSH, SFTP, HTTPS/TLS 1.3) and network segmentation.",
            "Secure Protocol Upgrades:\n• Telnet (23) -> SSH (22) with key auth\n• FTP (21) -> SFTP or FTPS\n• HTTP (80) -> HTTPS (443) + HSTS",
            "Why should SSH disable password authentication when key-based auth is configured?",
            "Ed25519/RSA key authentication eliminates brute-force password guessing.",
            q("Which protocol securely replaces Telnet for remote administration?", listOf("FTP", "SSH", "SMTP", "SNMPv1"), 1, "SSH encrypts remote shell sessions and supports public-key auth."),
            q("Which port is standard for DNS resolution?", listOf("22", "53", "80", "3306"), 1, "DNS operates primarily over UDP/TCP port 53.")
        ),
        makeLesson(
            "l2_webapp", 2, 4, "Web Application Architecture", 15,
            "Modern web and mobile backends follow layered trust boundaries: Client -> API Gateway/WAF -> Application Server -> Database. Input validation and authorization must always happen on the server, never solely in client UI.",
            "Trust Boundary Checklist:\n• Client validation = UX convenience only\n• Server validation = Mandatory security boundary\n• Database layer = Parameterized queries & least-privilege DB roles",
            "Can a client-side JavaScript or mobile UI check enforce authorization?",
            "No. Attackers can call the API directly with curl or a proxy, bypassing client UI.",
            q("Where must access control and input validation always be enforced?", listOf("In CSS styles", "On the server/backend", "Only in placeholder text", "Only in browser localStorage"), 1, "Client controls can be bypassed; servers are the authoritative trust boundary."),
            q("What role does a Reverse Proxy / WAF play?", listOf("Stores plaintext passwords", "Terminates TLS, filters malicious requests, and rate-limits traffic", "Replaces database indexes", "Compiles Kotlin code"), 1, "Reverse proxies handle TLS termination, rate limiting, and request filtering.")
        ),
        makeLesson(
            "l2_auth", 2, 5, "Authentication and Authorization", 15,
            "Authentication (AuthN) verifies who the user is (e.g., OAuth2/OIDC, Passkeys, MFA). Authorization (AuthZ) verifies what the authenticated user is allowed to access (RBAC/ABAC, ownership checks).",
            "Insecure Direct Object Reference (IDOR) Fix:\n// Bad: db.collection('reports').doc(reportId)\n// Good: verify resource.data.userId == request.auth.uid",
            "Distinguish AuthN from AuthZ in one sentence.",
            "AuthN proves identity ('who are you?'); AuthZ checks permissions ('what can you access?').",
            q("Returning another user's private invoice by changing ?id=102 to ?id=103 is an example of:", listOf("Broken Object Level Authorization (IDOR)", "DNSSEC failure", "TLS downgrade", "Port mirroring"), 0, "Missing ownership checks on object IDs cause IDOR vulnerabilities."),
            q("Which factor category does a hardware FIDO2 security key belong to?", listOf("Something you know", "Something you have", "Something you are", "IP allowlist"), 1, "A physical security key is 'something you have' (possession factor).")
        ),
        makeLesson(
            "l2_passwords", 2, 6, "Password Security", 14,
            "Strong authentication relies on high-entropy passphrases, MFA, and slow salted password hashing on servers (Argon2id or bcrypt). Never encrypt or store plaintext passwords, and never use fast hashes like MD5/SHA-1 for passwords.",
            "Server Storage Best Practice:\nHash = Argon2id(password, random_128bit_salt, memory=64MB, iterations=3)\nNever transmit or log raw user passwords.",
            "Why is Argon2id preferred over raw SHA-256 for storing user password hashes?",
            "Argon2id is deliberately memory-hard and slow, resisting GPU/ASIC brute-force cracking.",
            q("Which algorithm is recommended by OWASP for server-side password storage?", listOf("MD5", "Base64", "Argon2id", "CRC32"), 2, "Argon2id is memory-hard and salted, making offline cracking costly."),
            q("What is the purpose of a unique per-user cryptographic salt?", listOf("Makes passwords shorter", "Defeats precomputed rainbow tables and identical-hash detection", "Encrypts DNS queries", "Compresses HTML"), 1, "Unique salts ensure identical passwords produce completely different hashes.")
        ),
        makeLesson(
            "l2_crypto", 2, 7, "Cryptography Basics", 16,
            "Encoding (Base64, URL encoding) is reversible formatting for transport — NOT security. Hashing (SHA-256) is one-way fingerprinting. Encryption (AES-GCM, RSA/ECDSA) uses secret keys for confidentiality and authenticity.",
            "Quick Reference:\n• Base64('hello') -> 'aGVsbG8=' (anyone can decode)\n• SHA-256('hello') -> fixed 256-bit digest (one-way)\n• AES-256-GCM -> authenticated encryption with secret key + nonce",
            "Is Base64 encoding a secure way to hide an API secret?",
            "No! Base64 provides zero confidentiality and is trivially decoded.",
            q("Which statement accurately describes Base64?", listOf("Symmetric encryption", "Quantum-safe hashing", "Data encoding format with zero secrecy", "Asymmetric signature"), 2, "Base64 only encodes binary data into ASCII text; it is not encryption."),
            q("Which property distinguishes cryptographic hashing from encryption?", listOf("Hashing is one-way without a decryption key", "Hashing always makes data shorter than 4 bytes", "Encryption cannot protect files", "Hashing requires public keys"), 0, "Cryptographic hash functions are deterministic and one-way.")
        ),

        // LEVEL 3 — ADVANCED (8 lessons)
        makeLesson(
            "l3_vuln_assess", 3, 1, "Vulnerability Assessment", 15,
            "Vulnerability assessments systematically identify, classify, and prioritize weaknesses using CVE identifiers and CVSS v3.1 severity scores (Base, Temporal, Environmental) to guide remediation.",
            "CVSS Severity Bands:\n• 9.0–10.0: Critical\n• 7.0–8.9: High\n• 4.0–6.9: Medium\n• 0.1–3.9: Low",
            "Why should remediation priority consider asset exposure in addition to CVSS Base Score?",
            "An internet-facing High vulnerability on a critical DB gateway may pose greater immediate risk than an isolated internal flaw.",
            q("What does a CVE identifier represent?", listOf("A proprietary firewall brand", "A standardized public identifier for a disclosed cybersecurity vulnerability", "An encryption key size", "A Linux kernel version"), 1, "CVE (Common Vulnerabilities and Exposures) uniquely identifies disclosed flaws."),
            q("Which CVSS score range corresponds to Critical severity?", listOf("0.0 - 3.9", "4.0 - 6.9", "7.0 - 8.9", "9.0 - 10.0"), 3, "CVSS scores of 9.0 to 10.0 are rated Critical.")
        ),
        makeLesson(
            "l3_secure_dev", 3, 2, "Secure Web Development", 16,
            "Secure SDLC embeds threat modeling, dependency auditing, secret scanning, and least-privilege configuration throughout development rather than bolting security on after release.",
            "Secure Coding Guardrails:\n• Store secrets in environment/vaults, never in Git\n• Disable debug stack traces in production\n• Validate Content-Type and schema on every API endpoint",
            "Why should production APIs suppress detailed stack traces in HTTP 500 responses?",
            "Stack traces leak internal file paths, SQL queries, framework versions, and library structure.",
            q("Where should API keys and signing secrets live?", listOf("Hardcoded in frontend JS", "In server-side environment secrets / secret manager", "In URL query strings", "In HTML comments"), 1, "Keeping secrets out of client code and repositories prevents exposure."),
            q("Why is automated dependency auditing important?", listOf("It formats CSS", "Third-party packages can introduce known CVEs", "It speeds up DNS", "It replaces TLS certificates"), 1, "Supply-chain and third-party library vulnerabilities are major attack vectors.")
        ),
        makeLesson(
            "l3_owasp", 3, 3, "OWASP Top 10", 16,
            "The OWASP Top 10 highlights the most critical web application risks, including Broken Access Control, Cryptographic Failures, Injection, Insecure Design, Security Misconfiguration, and SSRF.",
            "Top Priorities:\n1. A01 Broken Access Control -> Deny by default, enforce server-side ownership\n2. A02 Cryptographic Failures -> TLS 1.3 + strong AEAD ciphers\n3. A03 Injection -> Parameterized queries & contextual output encoding\n4. A10 SSRF -> Allowlist public hosts & block private/metadata IPs",
            "Which OWASP category covers fetching internal cloud metadata via a user-supplied URL?",
            "A10: Server-Side Request Forgery (SSRF).",
            q("Which risk ranks #1 in the OWASP Top 10 (2021)?", listOf("Broken Access Control", "XSS", "Weak Captcha", "Clickjacking"), 0, "Broken Access Control is ranked A01 in the OWASP Top 10."),
            q("Default credentials and unnecessary open admin ports belong to:", listOf("Cryptographic Failures", "Security Misconfiguration", "SQL Injection", "DNS Poisoning"), 1, "Insecure defaults and exposed management surfaces are Security Misconfiguration.")
        ),
        makeLesson(
            "l3_sqli", 3, 4, "SQL Injection Prevention", 16,
            "SQL Injection occurs when untrusted input is concatenated into SQL commands, allowing input data to alter query syntax. Parameterized queries (Prepared Statements) bind parameters separately from SQL structure.",
            "// Vulnerable:\n\"SELECT * FROM users WHERE email = '\" + email + \"'\"\n\n// Secure Parameterized:\nPreparedStatement ps = conn.prepareStatement(\"SELECT * FROM users WHERE email = ?\");\nps.setString(1, email);",
            "Why does input escaping alone fail more often than parameterized queries?",
            "Parameterized queries separate code from data at the database driver/parser level regardless of character sets.",
            q("What is the primary defense against SQL Injection?", listOf("Hiding the database name", "Parameterized queries / Prepared statements", "Base64 encoding inputs", "Client-side alerts"), 1, "Prepared statements ensure user input is never parsed as SQL syntax."),
            q("What secondary defense limits damage if a query flaw exists?", listOf("Granting DBA/admin rights to the web app DB user", "Least-privilege database account permissions", "Disabling TLS", "Logging passwords"), 1, "Least-privilege DB accounts prevent a single query bug from reading or dropping unrelated schemas.")
        ),
        makeLesson(
            "l3_xss", 3, 5, "XSS Prevention", 16,
            "Cross-Site Scripting (XSS) happens when untrusted data is rendered into HTML/DOM as executable script. Prevent XSS via context-aware output encoding, safe framework bindings (textContent instead of innerHTML), and strict Content Security Policy (CSP).",
            "// Unsafe DOM sink:\nelement.innerHTML = userInput;\n\n// Safe DOM binding:\nelement.textContent = userInput;\n// Plus HTTP header:\nContent-Security-Policy: default-src 'self'; object-src 'none'",
            "Why must dynamic URLs in <a href> also reject javascript: and data: schemes?",
            "HTML encoding alone does not stop a javascript: URI from executing when clicked.",
            q("Which DOM property inserts untrusted text safely without parsing HTML?", listOf("innerHTML", "outerHTML", "textContent", "document.write"), 2, "textContent treats the value strictly as literal text, not markup."),
            q("How does Content-Security-Policy (CSP) help mitigate XSS?", listOf("Encrypts SQL tables", "Restricts allowed script sources and blocks inline scripts", "Speeds up PNG loading", "Replaces HTTPS"), 1, "A strict CSP provides defense-in-depth by blocking unauthorized script execution.")
        ),
        makeLesson(
            "l3_access_control", 3, 6, "Access Control Security", 15,
            "Robust authorization applies deny-by-default rules, enforces ownership on every document/endpoint, prevents privilege escalation (mass assignment / shadow updates), and re-verifies sensitive actions.",
            "Firestore Rule Example:\nallow update: if isOwner(userId) &&\n  incoming().diff(existing()).affectedKeys().hasOnly(['displayName', 'updatedAt']);",
            "What is a 'mass assignment' or 'shadow field' vulnerability?",
            "An attacker sends extra fields like role='admin' or isVerified=true that the server blindly persists.",
            q("How do you stop mass-assignment privilege escalation?", listOf("Allowlist explicit mutable fields on the server/rules", "Trust hidden form inputs", "Hide UI buttons only", "Use GET instead of POST"), 0, "Allowlisting permitted update keys blocks unauthorized field modifications."),
            q("What should happen when a user signs out or permissions are revoked?", listOf("Keep listeners active", "Immediately invalidate tokens/listeners and deny access", "Wait 24 hours", "Only clear CSS"), 1, "Access revocation must take effect immediately on the backend and listeners.")
        ),
        makeLesson(
            "l3_logging", 3, 7, "Security Logging", 14,
            "Effective security logging records authentication events, authorization denials, configuration changes, and errors with timestamps and actor IDs—while strictly redacting passwords, tokens, and secrets.",
            "Structured Audit Log:\n{\n  \"event\": \"AUTHZ_DENIED\",\n  \"uid\": \"user_123\",\n  \"resource\": \"/reports/rep_9\",\n  \"timestamp\": \"2026-12-01T09:00:00Z\"\n}",
            "Name two items that must NEVER be written into application logs.",
            "Passwords, session cookies/JWTs, and API keys.",
            q("Why should structured JSON logging be used for security events?", listOf("Harder to parse", "Enables automated SIEM alerting and correlation", "Hides timestamps", "Replaces authentication"), 1, "Structured logs allow SIEM tools to detect brute force and anomalies quickly."),
            q("What happens if an app logs full HTTP Authorization headers?", listOf("Improves encryption", "Leaks active bearer tokens to anyone with log access", "Prevents XSS", "Fixes CORS"), 1, "Secrets and bearer tokens must always be masked or omitted from logs.")
        ),
        makeLesson(
            "l3_incident_response", 3, 8, "Incident Response", 16,
            "NIST SP 800-61 defines the Incident Response lifecycle: Preparation -> Detection & Analysis -> Containment, Eradication & Recovery -> Post-Incident Lessons Learned.",
            "Containment First:\n1. Preserve volatile evidence/logs\n2. Isolate affected host or revoke compromised credentials\n3. Patch root cause before restoring production traffic",
            "Why should compromised credentials be rotated AFTER identifying the entry vector if safe, or alongside containment?",
            "If the entry vector remains open, rotated credentials may be immediately compromised again.",
            q("What is the correct order of NIST Incident Response phases?", listOf("Recovery -> Preparation -> Containment", "Preparation -> Detection & Analysis -> Containment/Eradication/Recovery -> Post-Incident", "Deletion -> Publication -> Preparation", "Testing -> Ignoring -> Patching"), 1, "Preparation comes first, followed by detection, containment/eradication/recovery, and lessons learned."),
            q("Why preserve logs before wiping a compromised server?", listOf("For root-cause forensics and compliance evidence", "To make disks slower", "To increase billing", "To disable firewalls"), 0, "Preserved logs reveal how the intrusion happened and what data was touched.")
        ),

        // LEVEL 4 — PROFESSIONAL (7 lessons)
        makeLesson(
            "l4_pentest", 4, 1, "Penetration Testing Methodology", 18,
            "Professional authorized assessments follow structured methodologies (PTES / OWASP WSTG): Pre-Engagement Scope -> Intelligence Gathering -> Threat Modeling -> Vulnerability Verification -> Reporting -> Retesting.",
            "Deliverable Quality:\nEvery finding requires: Title, Severity, Reproducible Evidence, Business Impact, and Actionable Remediation.",
            "Why does a professional pentest report separate verified findings from unverified observations?",
            "Engineering teams need reliable evidence to prioritize fixes without chasing false positives.",
            q("Which phase establishes written legal boundaries and target allowlists?", listOf("Post-Exploitation", "Pre-Engagement / Scoping", "Password Cracking", "Cleanup"), 1, "Pre-engagement defines explicit written authorization, scope, and emergency contacts."),
            q("What is the final technical step after an organization patches reported findings?", listOf("Retesting / Verification", "Deleting the report", "Disabling MFA", "Changing the company logo"), 0, "Retesting confirms remediations actually resolved the vulnerability.")
        ),
        makeLesson(
            "l4_auditing", 4, 2, "Security Auditing", 16,
            "Security auditing systematically evaluates controls against standards (CIS Benchmarks, NIST CSF, ISO 27001, SOC 2) using configuration review, access audits, and evidence sampling.",
            "Audit Evidence Example:\n• IAM Least-Privilege Review -> Confirm 0 unused admin keys\n• TLS Posture -> Confirm TLS 1.2/1.3 only, TLS 1.0/1.1 disabled",
            "How does a compliance audit differ from a penetration test?",
            "Audits verify control alignment against a policy/standard; pentests actively test whether controls can be bypassed.",
            q("Which benchmark provides prescriptive hardening checklists for OS and cloud services?", listOf("CIS Benchmarks", "HTML5", "MPEG-4", "DHCP"), 0, "CIS Benchmarks provide consensus hardening baselines."),
            q("Why do auditors check for dormant privileged accounts?", listOf("They speed up Wi-Fi", "Unmonitored admin accounts are prime takeover targets", "They save HTML space", "They improve font rendering"), 1, "Dormant accounts often bypass active rotation and monitoring.")
        ),
        makeLesson(
            "l4_risk", 4, 3, "Risk Assessment", 15,
            "Risk is a function of Threat, Vulnerability, Likelihood, and Business Impact (Risk = Likelihood x Impact). Organizations treat risk via Mitigation, Transfer (insurance), Avoidance, or documented Acceptance.",
            "Risk Matrix:\nHigh Impact + High Likelihood -> Immediate Mitigation\nLow Impact + Low Likelihood -> Monitor or Accept with sign-off",
            "Give an example of Risk Mitigation vs Risk Acceptance.",
            "Mitigation: deploying MFA to cut account-takeover likelihood; Acceptance: formally signing off on a low-impact legacy UI warning.",
            q("Which four risk treatment options are standard in security governance?", listOf("Mitigate, Transfer, Avoid, Accept", "Delete, Hide, Ignore, Encrypt", "Scan, Ping, Reboot, Format", "Allow, Trust, Open, Share"), 0, "Risk can be mitigated, transferred, avoided, or formally accepted."),
            q("What determines residual risk?", listOf("Risk remaining after security controls are applied", "Total budget spent", "Number of lines of code", "DNS TTL value"), 0, "Residual risk is what remains after implementing safeguards.")
        ),
        makeLesson(
            "l4_threat_modeling", 4, 4, "Threat Modeling", 16,
            "Threat modeling identifies architectural weaknesses before code ships using STRIDE: Spoofing, Tampering, Repudiation, Information Disclosure, Denial of Service, Elevation of Privilege.",
            "STRIDE Mapping:\n• Spoofing -> Enforce OIDC / mTLS\n• Tampering -> HMAC / Firestore rules\n• Repudiation -> Immutable audit logs\n• Info Disclosure -> Encryption & PII isolation\n• DoS -> Rate limits & size bounds\n• EoP -> RBAC / owner checks",
            "Which STRIDE threat maps to an attacker modifying a request body in transit?",
            "Tampering.",
            q("In STRIDE, what does the 'E' stand for?", listOf("Encryption", "Elevation of Privilege", "Enumeration", "Execution"), 1, "E stands for Elevation of Privilege."),
            q("When is threat modeling most cost-effective?", listOf("After a breach", "During architecture and design before implementation", "Only at app retirement", "During marketing launch"), 1, "Fixing design flaws before coding is dramatically cheaper and safer.")
        ),
        makeLesson(
            "l4_infra", 4, 5, "Secure Infrastructure", 16,
            "Defense-in-depth layers network segmentation (DMZ, private subnets), zero-trust service authentication, immutable infrastructure-as-code, automated patching, and encrypted backups.",
            "Zero Trust Tenets:\n1. Verify explicitly (auth + device/context)\n2. Use least-privilege access\n3. Assume breach (micro-segmentation & telemetry)",
            "Why should database servers reside in private subnets unreachable from the public internet?",
            "Even if credentials leak or a port opens, attackers cannot reach the database directly from outside.",
            q("What does network micro-segmentation prevent?", listOf("Lateral movement after an initial compromise", "CSS layout shifts", "Browser caching", "Font downloading"), 0, "Segmentation restricts east-west traffic between workloads."),
            q("Why follow the 3-2-1 backup rule with immutable offline copies?", listOf("Protects recovery availability against ransomware", "Replaces TLS", "Speeds up SQL queries", "Disables firewalls"), 0, "Immutable backups ensure ransomware cannot encrypt or delete recovery points.")
        ),
        makeLesson(
            "l4_forensics", 4, 6, "Digital Forensics Fundamentals", 16,
            "Digital forensics preserves, collects, and analyzes digital artifacts while maintaining Chain of Custody and cryptographic integrity (SHA-256 hashes of disk images and log exports).",
            "Order of Volatility (RFC 3227):\n1. CPU registers / cache\n2. RAM (volatile memory)\n3. Network state & running processes\n4. Disk storage\n5. Remote logs / backups",
            "Why do forensic examiners compute a SHA-256 hash immediately upon acquiring evidence?",
            "To prove the forensic copy has not been altered during analysis (integrity & chain of custody).",
            q("Why capture RAM before powering off a suspect system when possible?", listOf("RAM contains volatile encryption keys, network sockets, and running processes", "RAM is slower than tape", "Disks erase on reboot", "It fixes network latency"), 0, "Volatile memory disappears on power-off and holds crucial live artifacts."),
            q("What documents who handled evidence, when, and how?", listOf("Chain of Custody", "robots.txt", "DNS MX record", "Package.json"), 0, "Chain of Custody establishes admissibility and integrity of evidence.")
        ),
        makeLesson(
            "l4_disclosure", 4, 7, "Responsible Vulnerability Disclosure", 14,
            "Coordinated Vulnerability Disclosure (CVD) gives vendors reasonable time to patch vulnerabilities before public details are shared, protecting users from active exploitation. Check /.well-known/security.txt for reporting contacts.",
            "Good-Faith Disclosure Report:\n• Clear reproduction steps on minimal proof\n• Impact summary & affected endpoint\n• No mass data exfiltration\n• Allow standard 90-day remediation window",
            "Where do organizations publish their official vulnerability reporting contact?",
            "/.well-known/security.txt (RFC 9116).",
            q("What is the purpose of Coordinated Vulnerability Disclosure?", listOf("Allow vendors time to patch before public exploit details emerge", "Sell exploits to brokers", "Bypass scope agreements", "Delete production databases"), 0, "Coordinated disclosure prioritizes user safety by enabling patching first."),
            q("Which standard file at a domain root lists security contacts?", listOf("/.well-known/security.txt", "/admin.php", "/backup.sql", "/passwords.txt"), 0, "RFC 9116 defines /.well-known/security.txt for security researcher contacts.")
        )
    )

    private fun makeLesson(
        id: String,
        level: Int,
        order: Int,
        title: String,
        duration: Int,
        overview: String,
        example: String,
        exercisePrompt: String,
        exerciseHint: String,
        vararg questions: QuizQuestion
    ) = AcademyLesson(
        id = id,
        levelNumber = level,
        orderInLevel = order,
        title = title,
        durationMinutes = duration,
        overview = overview,
        practicalExample = example,
        interactiveExercisePrompt = exercisePrompt,
        interactiveExerciseExpectedHint = exerciseHint,
        quiz = questions.toList()
    )

    private fun q(
        question: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String
    ) = QuizQuestion(question, options, correctIndex, explanation)

    fun lessonsForLevel(levelNumber: Int): List<AcademyLesson> =
        lessons.filter { it.levelNumber == levelNumber }.sortedBy { it.orderInLevel }

    fun findLesson(lessonId: String): AcademyLesson? =
        lessons.firstOrNull { it.id == lessonId }

    fun nextLesson(currentId: String): AcademyLesson? {
        val idx = lessons.indexOfFirst { it.id == currentId }
        return if (idx >= 0 && idx + 1 < lessons.size) lessons[idx + 1] else null
    }
}
