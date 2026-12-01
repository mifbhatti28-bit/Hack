package com.example.core

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI

sealed interface UrlValidationResult {
    data class Valid(val normalizedUrl: String, val host: String, val resolvedIp: String) : UrlValidationResult
    data class Invalid(val reason: String) : UrlValidationResult
}

object SsrfValidator {
    private val blockedHostnames = setOf(
        "localhost",
        "localhost.localdomain",
        "ip6-localhost",
        "ip6-loopback",
        "metadata.google.internal",
        "metadata"
    )

    private val domainRegex = Regex("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

    fun validatePublicUrl(rawInput: String): UrlValidationResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return UrlValidationResult.Invalid("Please enter a website URL.")
        }

        val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = try {
            URI(withScheme)
        } catch (_: Exception) {
            return UrlValidationResult.Invalid("Invalid URL syntax.")
        }

        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            return UrlValidationResult.Invalid("Only http:// and https:// schemes are permitted.")
        }

        if (!uri.userInfo.isNullOrEmpty()) {
            return UrlValidationResult.Invalid("URLs with embedded credentials are not allowed.")
        }

        val host = uri.host?.lowercase()?.trimEnd('.')
            ?: return UrlValidationResult.Invalid("URL must contain a valid hostname.")

        if (host in blockedHostnames || host.endsWith(".local") || host.endsWith(".internal")) {
            return UrlValidationResult.Invalid("Local, loopback, and internal hostnames are blocked for safety.")
        }

        val port = uri.port
        if (port != -1 && port != 80 && port != 443) {
            return UrlValidationResult.Invalid("Only standard HTTP (80) and HTTPS (443) ports are permitted.")
        }

        val addresses = try {
            InetAddress.getAllByName(host)
        } catch (_: Exception) {
            return UrlValidationResult.Invalid("Could not resolve DNS for '$host'.")
        }

        if (addresses.isEmpty()) {
            return UrlValidationResult.Invalid("No DNS records resolved for '$host'.")
        }

        for (addr in addresses) {
            if (isDisallowedAddress(addr)) {
                return UrlValidationResult.Invalid(
                    "Blocked non-public IP range (${addr.hostAddress}). Localhost, private RFC1918, and link-local metadata addresses are restricted."
                )
            }
        }

        val path = uri.rawPath?.takeIf { it.isNotEmpty() } ?: "/"
        val query = uri.rawQuery?.let { "?$it" } ?: ""
        val normalized = "$scheme://$host$path$query"
        return UrlValidationResult.Valid(normalized, host, addresses.first().hostAddress ?: "")
    }

    fun isValidPublicDomain(domain: String): Boolean {
        val clean = domain.trim().lowercase().trimEnd('.')
        if (clean.isEmpty() || clean in blockedHostnames || clean.endsWith(".local") || clean.endsWith(".internal")) {
            return false
        }
        return domainRegex.matches(clean)
    }

    fun isDisallowedAddress(address: InetAddress): Boolean {
        if (address.isAnyLocalAddress ||
            address.isLoopbackAddress ||
            address.isLinkLocalAddress ||
            address.isSiteLocalAddress ||
            address.isMulticastAddress
        ) {
            return true
        }

        val bytes = address.address
        if (address is Inet4Address && bytes.size == 4) {
            val b0 = bytes[0].toInt() and 0xFF
            val b1 = bytes[1].toInt() and 0xFF
            // 0.0.0.0/8, 10.0.0.0/8, 100.64.0.0/10 (CGNAT), 127.0.0.0/8, 169.254.0.0/16, 172.16.0.0/12, 192.168.0.0/16
            if (b0 == 0 || b0 == 10 || b0 == 127) return true
            if (b0 == 100 && b1 in 64..127) return true
            if (b0 == 169 && b1 == 254) return true
            if (b0 == 172 && b1 in 16..31) return true
            if (b0 == 192 && b1 == 168) return true
            if (b0 >= 224) return true
        } else if (address is Inet6Address && bytes.size == 16) {
            val b0 = bytes[0].toInt() and 0xFF
            // fc00::/7 Unique local address
            if ((b0 and 0xFE) == 0xFC) return true
        }
        return false
    }
}
