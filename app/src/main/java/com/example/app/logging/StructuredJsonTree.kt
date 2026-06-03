package com.example.app.logging

import org.json.JSONObject
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Emits structured JSON log lines suitable for Cloud Logging, Datadog, or ELK ingestion.
 */
class StructuredJsonTree(
    private val minPriority: Int = android.util.Log.INFO,
) : Timber.Tree() {

    private val timestampFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < minPriority) return

        val payload = JSONObject()
            .put("timestamp", timestampFormat.format(Date()))
            .put("level", priorityLabel(priority))
            .put("tag", tag ?: "app")
            .put("message", PiiRedactor.redact(message))

        t?.let { payload.put("stacktrace", PiiRedactor.redact(it.stackTraceToString())) }

        println(payload.toString())
    }

    private fun priorityLabel(priority: Int): String = when (priority) {
        android.util.Log.VERBOSE -> "VERBOSE"
        android.util.Log.DEBUG -> "DEBUG"
        android.util.Log.INFO -> "INFO"
        android.util.Log.WARN -> "WARN"
        android.util.Log.ERROR -> "ERROR"
        android.util.Log.ASSERT -> "ASSERT"
        else -> "UNKNOWN"
    }
}
