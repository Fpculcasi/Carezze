package com.fpculcasi.carezze

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.fpculcasi.carezze.data.local.ThemePreferenceStore
import com.fpculcasi.carezze.data.service.EXTRA_PERSON_ID
import com.fpculcasi.carezze.data.service.EXTRA_ROUTE_TYPE
import com.fpculcasi.carezze.data.service.EXTRA_THERAPY_ID
import com.fpculcasi.carezze.domain.model.ThemeMode
import com.fpculcasi.carezze.ui.navigation.AppNavigation
import com.fpculcasi.carezze.ui.theme.CarezzeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var themePreferenceStore: ThemePreferenceStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent()
        setContent {
            val themeMode by themePreferenceStore.observeThemeMode().collectAsState(initial = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme =
                when (themeMode) {
                    ThemeMode.SYSTEM -> systemDark
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            // Le icone delle barre di sistema devono seguire il tema scelto, non quello di sistema.
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            CarezzeTheme(darkTheme = darkTheme) {
                AppNavigation()
            }
        }
    }

    private fun handleNotificationIntent() {
        val routeType = intent?.getStringExtra(EXTRA_ROUTE_TYPE) ?: return
        val personId = intent.getStringExtra(EXTRA_PERSON_ID) ?: ""
        val therapyId = intent.getStringExtra(EXTRA_THERAPY_ID) ?: ""
        // TODO(M7-7.4): pass (routeType, personId, therapyId) to AppNavigation for deep-link routing
        Log.d("MainActivity", "Notification tap: type=$routeType person=$personId therapy=$therapyId")
    }
}
