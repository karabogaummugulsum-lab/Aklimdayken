package com.ummugulsum.aklimdayken

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.navigation.AppNavigation
import com.ummugulsum.aklimdayken.ui.theme.AklimdaykenTheme
import kotlinx.coroutines.launch

/**
 * Uygulamanın giriş kapısı. Kayıtlı temayı okur, temayı uygular ve
 * navigasyon iskeletini (alt menü + ekranlar) ekrana koyar.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Uygulama hep aydınlık olduğu için üst/alt çubuk ikonları her zaman koyu renkte olsun
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val app = application as AsistanApp

        setContent {
            val theme by app.themePreferences.themeFlow.collectAsState(initial = AppThemeMode.NESELI)
            val scope = rememberCoroutineScope()

            AklimdaykenTheme(mode = theme) {
                AppNavigation(
                    currentTheme = theme,
                    onThemeChange = { mode -> scope.launch { app.themePreferences.setTheme(mode) } }
                )
            }
        }
    }
}
