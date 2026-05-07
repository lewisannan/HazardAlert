package com.lewis.hazardalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lewis.hazardalert.ui.navigation.HazardAlertNavGraph
import com.lewis.hazardalert.ui.theme.HazardAlertTheme
import com.lewis.hazardalert.utils.PreferencesManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HazardAlertTheme {
                HazardAlertNavGraph()
            }
        }
    }
}
