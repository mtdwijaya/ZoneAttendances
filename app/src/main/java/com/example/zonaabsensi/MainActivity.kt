package com.example.zonaabsensi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zonaabsensi.data.prefs.UserProfile
import com.example.zonaabsensi.ui.navigation.AbsenKuNav
import com.example.zonaabsensi.ui.theme.DarkBgGradientStart
import com.example.zonaabsensi.ui.theme.BgGradientStart
import com.example.zonaabsensi.ui.theme.ZonaAbsensiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as AbsenKuApp
        setContent {
            val profile by app.userPreferences.profile.collectAsStateWithLifecycle(
                initialValue = UserProfile()
            )
            val darkTheme = profile.darkMode

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(DarkBgGradientStart.toArgb())
                    } else {
                        SystemBarStyle.light(
                            BgGradientStart.toArgb(),
                            DarkBgGradientStart.toArgb()
                        )
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(DarkBgGradientStart.toArgb())
                    } else {
                        SystemBarStyle.light(
                            BgGradientStart.toArgb(),
                            DarkBgGradientStart.toArgb()
                        )
                    }
                )
                onDispose { }
            }

            ZonaAbsensiTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AbsenKuNav(userPreferences = app.userPreferences)
                }
            }
        }
    }
}
