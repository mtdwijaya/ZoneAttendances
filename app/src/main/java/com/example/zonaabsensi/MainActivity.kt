package com.example.zonaabsensi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zonaabsensi.ui.navigation.AbsenKuNav
import com.example.zonaabsensi.ui.theme.ZonaAbsensiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AbsenKuApp
        setContent {
            val profile by app.userPreferences.profile.collectAsStateWithLifecycle(
                initialValue = com.example.zonaabsensi.data.prefs.UserProfile()
            )
            ZonaAbsensiTheme(darkTheme = profile.darkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AbsenKuNav(userPreferences = app.userPreferences)
                }
            }
        }
    }
}
