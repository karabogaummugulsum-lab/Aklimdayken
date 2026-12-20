package com.ummugulsum.aklimdayken.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import com.ummugulsum.aklimdayken.util.ReminderTime
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Telefonun "çalar saati" (AlarmManager) ile alarm kurar ve iptal eder.
 * Saat gelince Android, ReminderReceiver'ı uyandırır.
 */
class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(reminder: ReminderEntity) {
        if (!reminder.isEnabled) { cancel(reminder); return }
        val next = ReminderTime.nextTrigger(reminder) ?: run { cancel(reminder); return }
        setAlarm(next, reminderIntent(reminder.id))
    }

    fun cancel(reminder: ReminderEntity) {
        alarmManager.cancel(reminderIntent(reminder.id))
    }

    /** Her sabah 09:00'da önemli günleri kontrol et (bugün/yarın olanlar için bildirim). */
    fun scheduleDailyDigest() {
        val now = LocalDateTime.now()
        var at = now.toLocalDate().atTime(LocalTime.of(9, 0))
        if (!at.isAfter(now)) at = at.plusDays(1)
        setAlarm(at, digestIntent())
    }

    private fun setAlarm(at: LocalDateTime, pendingIntent: PendingIntent) {
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        // Tam saatinde çalma izni yoksa (Android 12+), Android'in uygun gördüğü yakın bir anda çalar
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    private fun reminderIntent(id: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        id.toInt(), // her hatırlatıcının kendi alarmı olsun diye id'yi kullanıyoruz
        Intent(context, ReminderReceiver::class.java)
            .setAction(ReminderReceiver.ACTION_REMINDER)
            .putExtra(ReminderReceiver.EXTRA_ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun digestIntent(): PendingIntent = PendingIntent.getBroadcast(
        context,
        DIGEST_REQUEST_CODE,
        Intent(context, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_DAILY_DIGEST),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private companion object {
        const val DIGEST_REQUEST_CODE = -1
    }
}
