package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.AppSettings
import com.example.ui.navigation.HavadethAppRoot
import com.example.ui.theme.HavadethTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as HavadethApplication
        val repository = app.repository

        setContent {
            val settings by repository.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            HavadethTheme(
                themeMode = settings.themeMode,
                fontScaleOption = settings.fontScale
            ) {
                HavadethAppRoot(repository = repository)
            }
        }
    }
}
