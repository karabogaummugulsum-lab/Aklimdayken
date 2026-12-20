package com.ummugulsum.aklimdayken.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.DayType
import com.ummugulsum.aklimdayken.ui.days.toSortedUi
import com.ummugulsum.aklimdayken.util.ReminderTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Alarm çalınca uyanan "görevli". İki iş yapar:
 * 1) Hatırlatıcı saati geldiyse bildirim gösterir (her günse yarına yeniden kurar).
 * 2) Sabah özeti: bugün/yarın olan önemli günler için bildirim gösterir.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as AsistanApp
        val pending = goAsync() // veritabanı işi bitene kadar Android'den biraz süre iste

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_REMINDER -> handleReminder(context, app, intent.getLongExtra(EXTRA_ID, -1))
                    ACTION_DAILY_DIGEST -> handleDigest(context, app)
                    ACTION_TAKEN -> {
                        // Bildirimdeki "İçtim ✅" butonuna basıldı
                        val id = intent.getLongExtra(EXTRA_ID, -1)
                        app.repository.markTaken(id)
                        NotificationHelper.cancel(context, id.toInt())
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handleReminder(context: Context, app: AsistanApp, id: Long) {
        val reminder = app.repository.reminderById(id) ?: return
        if (!reminder.isEnabled) return

        val time = ReminderTime.format(reminder.hour, reminder.minute)
        if (reminder.isMedication) {
            // Bugün zaten "içtim" denildiyse tekrar rahatsız etme
            if (!app.repository.isTakenToday(reminder.id)) {
                NotificationHelper.show(
                    context,
                    id = id.toInt(),
                    title = "💊 ${reminder.title} zamanı",
                    text = "Saat $time. İçtikten sonra \"İçtim\" butonuna bas, ben not alayım 💗",
                    takenReminderId = reminder.id
                )
            }
        } else {
            NotificationHelper.show(
                context,
                id = id.toInt(),
                title = "🔔 ${reminder.title}",
                text = "Saat $time oldu. Aklımdayken hatırlatıyor 💗"
            )
        }

        if (reminder.repeatDaily) {
            app.alarmScheduler.schedule(reminder) // yarın aynı saate kur
        } else {
            app.repository.updateReminder(reminder.copy(isEnabled = false)) // tek seferlikti, kapat
        }
    }

    private suspend fun handleDigest(context: Context, app: AsistanApp) {
        val days = app.repository.importantDays().first().toSortedUi()
        days.filter { it.daysLeft == 0L || it.daysLeft == 1L }.forEach { day ->
            val whenText = if (day.daysLeft == 0L) "Bugün" else "Yarın"
            val extra = when (day.type) {
                DayType.BIRTHDAY -> "Kutlamayı unutma!"
                DayType.EXAM -> "Başarılar, sen yaparsın!"
                DayType.DEADLINE -> "Teslim tarihi yaklaştı."
                DayType.SPECIAL -> "Özel bir gün."
            }
            NotificationHelper.show(
                context,
                id = DIGEST_ID_OFFSET + day.entity.id.toInt(),
                title = "$whenText: ${day.entity.title} ${day.type.emoji}",
                text = extra
            )
        }
        app.alarmScheduler.scheduleDailyDigest() // yarın sabaha tekrar kur
    }

    companion object {
        const val ACTION_REMINDER = "com.ummugulsum.aklimdayken.REMINDER"
        const val ACTION_DAILY_DIGEST = "com.ummugulsum.aklimdayken.DAILY_DIGEST"
        const val ACTION_TAKEN = "com.ummugulsum.aklimdayken.MEDICATION_TAKEN"
        const val EXTRA_ID = "reminder_id"
        private const val DIGEST_ID_OFFSET = 100_000
    }
}
