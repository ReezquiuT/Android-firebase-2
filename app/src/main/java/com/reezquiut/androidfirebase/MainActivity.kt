package com.reezquiut.androidfirebase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import com.reezquiut.androidfirebase.ui.navigation.Navigation
import com.reezquiut.androidfirebase.ui.theme.AndroidFirebaseTheme
import com.reezquiut.androidfirebase.utils.AnalyticsManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val analytics = AnalyticsManager(this)

        setContent {
            AndroidFirebaseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        Navigation(analytics = analytics)
                    }
                }
            }
        }
    }
}
