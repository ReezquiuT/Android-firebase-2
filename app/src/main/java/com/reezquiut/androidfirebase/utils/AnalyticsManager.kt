package com.reezquiut.androidfirebase.utils

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Centraliza el envío de eventos a Firebase Analytics.
 */
class AnalyticsManager(context: Context) {

    private val analytics = FirebaseAnalytics.getInstance(context)

    fun logScreenView(screenName: String) {
        logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
        }
    }

    fun logButtonClicked(buttonName: String) {
        logEvent("button_clicked") {
            putString("button_name", buttonName)
        }
    }

    fun logError(message: String) {
        logEvent("app_error") {
            // Analytics acepta valores de texto de hasta 100 caracteres
            putString("error_message", message.take(100))
        }
    }

    private fun logEvent(name: String, params: Bundle.() -> Unit) {
        analytics.logEvent(name, Bundle().apply(params))
    }
}
