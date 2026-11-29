package com.reezquiut.androidfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.reezquiut.androidfirebase.ui.navigation.Navigation
import com.reezquiut.androidfirebase.ui.theme.AndroidFirebaseTheme
import com.reezquiut.androidfirebase.utils.AnalyticsManager
import com.reezquiut.androidfirebase.utils.AuthManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val analytics = AnalyticsManager(this)
        val auth = AuthManager()

        setContent {
            AndroidFirebaseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Navigation(analytics = analytics, auth = auth)
                }
            }
        }
    }
}
