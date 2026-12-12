package com.sleepflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.sleepflow.app.domain.model.UserPreferences
import com.sleepflow.app.navigation.SleepFlowNavHost
import com.sleepflow.app.ui.theme.SleepFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SleepFlowApplication).container

        setContent {
            val prefs by container.preferencesRepository.userPreferences
                .collectAsState(initial = UserPreferences())

            SleepFlowTheme(darkTheme = prefs.isDarkTheme) {
                SleepFlowNavHost(container = container)
            }
        }
    }
}
