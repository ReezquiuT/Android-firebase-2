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

    private fun logEvent(name: String, params: Bundle.() -> Unit) {
        analytics.logEvent(name, Bundle().apply(params))
    }
}
