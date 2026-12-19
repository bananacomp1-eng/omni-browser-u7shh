package com.ai.omnibrowser

import android.app.Application
import android.webkit.WebView

class OmniBrowserApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            WebView.setWebContentsDebuggingEnabled(true)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
