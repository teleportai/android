package com.example.app

import android.app.Application
import com.example.app.logging.AppLogger

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLogger.init()
    }
}
