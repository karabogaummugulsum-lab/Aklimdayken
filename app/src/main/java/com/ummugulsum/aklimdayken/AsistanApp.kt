package com.ummugulsum.aklimdayken

import android.app.Application
import com.ummugulsum.aklimdayken.data.ThemePreferences
import com.ummugulsum.aklimdayken.data.local.AppDatabase
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import com.ummugulsum.aklimdayken.notifications.AlarmScheduler
import com.ummugulsum.aklimdayken.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Uygulama açılırken ilk çalışan sınıf.
 * Veritabanı, repository, ayarlar ve alarm kurucuyu BİR kez oluşturup her yere buradan dağıtırız.
 * "by lazy" = ilk ihtiyaç duyulduğunda oluştur.
 */
class AsistanApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { AppRepository(database) }
    val themePreferences by lazy { ThemePreferences(this) }
    val alarmScheduler by lazy { AlarmScheduler(this) }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Bildirim kanalını oluştur (Android 8+ zorunlu)
        NotificationHelper.createChannel(this)
        // Her sabah 09:00'da önemli günleri kontrol eden alarmı kur
        alarmScheduler.scheduleDailyDigest()
        // Telefon bazı alarmları silmiş olabilir: açık hatırlatıcıları tazele
        appScope.launch {
            repository.enabledRemindersOnce().forEach { alarmScheduler.schedule(it) }
        }
    }
}
