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

// DataStore: telefonda tutulan küçük bir "ayar defteri". Tema, kullanıcı adı ve babanın numarası burada saklanır.
private val Context.dataStore by preferencesDataStore(name = "settings")

class ThemePreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val nameKey = stringPreferencesKey("user_name")
    private val parentPhoneKey = stringPreferencesKey("parent_phone")

    /** Kayıtlı temayı okur; hiç seçilmemişse Neşeli mod gelir. */
    val themeFlow: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        prefs[themeKey]
            ?.let { saved -> AppThemeMode.entries.firstOrNull { it.name == saved } }
            ?: AppThemeMode.NESELI
    }

    /** Kullanıcının adı. Boş metin = henüz girilmedi (karşılama ekranı gösterilir). */
    val nameFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[nameKey] ?: "" }

    /** Harçlık isteği için babanın WhatsApp numarası (sadece bu telefonda saklanır). */
    val parentPhoneFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[parentPhoneKey] ?: "" }

    suspend fun setParentPhone(phone: String) {
        context.dataStore.edit { prefs -> prefs[parentPhoneKey] = phone.trim() }
    }

    suspend fun setTheme(mode: AppThemeMode) {
        context.dataStore.edit { prefs -> prefs[themeKey] = mode.name }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { prefs -> prefs[nameKey] = name.trim() }
    }

    companion object {
        /** Ayarlar diskten okunurken kısa süre kullanılan geçici değer (ekran titremesin diye). */
        const val LOADING = "\u0000loading"
    }
}
