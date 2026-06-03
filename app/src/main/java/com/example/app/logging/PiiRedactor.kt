package com.example.app.logging

import org.json.JSONObject
import timber.log.Timber
import java.util.regex.Pattern

/**
 * Redacts common PII patterns before logs leave the device.
 */
object PiiRedactor {
    private val EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val PHONE = Pattern.compile("\\b\\d{3}[-.]?\\d{3}[-.]?\\d{4}\\b")
    private val BEARER = Pattern.compile("(?i)bearer\\s+[A-Za-z0-9._-]+")
    private val CARD = Pattern.compile("\\b\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}[\\s-]?\\d{4}\\b")

    fun redact(message: String?): String {
        if (message.isNullOrEmpty()) return ""
        var result = message
        result = EMAIL.matcher(result).replaceAll("[REDACTED_EMAIL]")
        result = PHONE.matcher(result).replaceAll("[REDACTED_PHONE]")
        result = BEARER.matcher(result).replaceAll("Bearer [REDACTED_TOKEN]")
        result = CARD.matcher(result).replaceAll("[REDACTED_CARD]")
        return result
    }
}
