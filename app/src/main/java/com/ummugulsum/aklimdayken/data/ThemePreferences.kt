package com.ummugulsum.aklimdayken.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Uygulamadaki iki görünüm modu. */
enum class AppThemeMode(val title: String, val description: String) {
    NESELI("Neşeli", "Pembe, lila ve şeftali tonları 🌸"),
    SADE("Sade", "Lacivert, adaçayı ve fildişi tonları")
}

// DataStore: telefonda tutulan küçük bir "ayar defteri". Seçilen tema burada saklanır.
private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")

    /** Kayıtlı temayı okur; hiç seçilmemişse Neşeli mod gelir. */
    val themeFlow: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        prefs[themeKey]
            ?.let { saved -> AppThemeMode.entries.firstOrNull { it.name == saved } }
            ?: AppThemeMode.NESELI
    }

    suspend fun setTheme(mode: AppThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeKey] = mode.name }
    }
}
