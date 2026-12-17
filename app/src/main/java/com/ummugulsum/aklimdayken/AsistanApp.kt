package com.ummugulsum.aklimdayken

import android.app.Application
import com.ummugulsum.aklimdayken.data.ThemePreferences
import com.ummugulsum.aklimdayken.data.local.AppDatabase
import com.ummugulsum.aklimdayken.data.repository.AppRepository

/**
 * Uygulama açılırken ilk çalışan sınıf.
 * Veritabanı, repository ve tema ayarlarını BİR kez oluşturup tüm ekranlara buradan dağıtırız.
 * "by lazy" = ilk ihtiyaç duyulduğunda oluştur.
 */
class AsistanApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { AppRepository(database) }
    val themePreferences by lazy { ThemePreferences(this) }
}
