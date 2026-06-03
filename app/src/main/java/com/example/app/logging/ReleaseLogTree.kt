package com.example.app.logging

import android.util.Log
import com.example.app.BuildConfig
import timber.log.Timber

/**
 * Release-only tree: respects [BuildConfig.LOG_LEVEL], redacts PII, and suppresses debug noise.
 */
class ReleaseLogTree : Timber.Tree() {
    private val minPriority = LogLevel.fromName(BuildConfig.LOG_LEVEL).androidPriority

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority < minPriority) return

        val safeMessage = PiiRedactor.redact(message)
        when (priority) {
            Log.ERROR -> Log.e(tag, safeMessage, t)
            Log.WARN -> Log.w(tag, safeMessage, t)
            Log.INFO -> Log.i(tag, safeMessage, t)
            else -> { /* DEBUG/VERBOSE suppressed in release builds */ }
        }
    }
}

private enum class LogLevel(val androidPriority: Int) {
    VERBOSE(Log.VERBOSE),
    DEBUG(Log.DEBUG),
    INFO(Log.INFO),
    WARN(Log.WARN),
    ERROR(Log.ERROR);

    companion object {
        fun fromName(name: String): LogLevel =
            entries.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) } ?: INFO
    }
}
