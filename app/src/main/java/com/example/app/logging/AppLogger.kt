package com.example.app.logging

import android.util.Log
import com.example.app.BuildConfig
import timber.log.Timber

/**
 * Central logging bootstrap. Call once from [android.app.Application.onCreate].
 *
 * Debug builds: full Timber debug tree + JSON structured output.
 * Release builds: PII-aware release tree gated by LOG_LEVEL (BuildConfig / env at build time).
 */
object AppLogger {
    @JvmStatic
    fun init() {
        if (Timber.forest().isNotEmpty()) return

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.plant(StructuredJsonTree(minPriority = Log.VERBOSE))
        } else {
            Timber.plant(ReleaseLogTree())
            Timber.plant(StructuredJsonTree(minPriority = Log.INFO))
        }

        Timber.tag("AppLogger").i(
            "logger_initialized buildType=%s logLevel=%s",
            if (BuildConfig.DEBUG) "debug" else "release",
            BuildConfig.LOG_LEVEL,
        )
    }
}
