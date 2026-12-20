package com.ummugulsum.aklimdayken

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.data.ThemePreferences
import com.ummugulsum.aklimdayken.ui.navigation.AppNavigation
import com.ummugulsum.aklimdayken.ui.theme.AklimdaykenTheme
import com.ummugulsum.aklimdayken.ui.welcome.WelcomeScreen
import kotlinx.coroutines.launch

/**
 * Uygulamanın giriş kapısı.
 * Ad kayıtlı değilse karşılama ekranını, kayıtlıysa uygulamanın kendisini gösterir.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Uygulama hep aydınlık olduğu için üst/alt çubuk ikonları her zaman koyu renkte olsun
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val prefs = (application as AsistanApp).themePreferences

        setContent {
            val theme by prefs.themeFlow.collectAsState(initial = AppThemeMode.NESELI)
            val userName by prefs.nameFlow.collectAsState(initial = ThemePreferences.LOADING)
            val scope = rememberCoroutineScope()
            val changeTheme: (AppThemeMode) -> Unit = { mode -> scope.launch { prefs.setTheme(mode) } }
            val changeName: (String) -> Unit = { name -> scope.launch { prefs.setUserName(name) } }

            AklimdaykenTheme(mode = theme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (userName) {
                        ThemePreferences.LOADING -> Unit // ayarlar okunuyor (göz açıp kapayıncaya kadar)
                        "" -> WelcomeScreen(
                            currentTheme = theme,
                            onThemeChange = changeTheme,
                            onStart = changeName
                        )
                        else -> AppNavigation(
                            userName = userName,
                            currentTheme = theme,
                            onThemeChange = changeTheme,
                            onNameChange = changeName
                        )
                    }
                }
            }
        }
    }
}
