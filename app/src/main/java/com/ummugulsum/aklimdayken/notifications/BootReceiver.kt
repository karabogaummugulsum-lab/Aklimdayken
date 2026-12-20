package com.ummugulsum.aklimdayken.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ummugulsum.aklimdayken.AsistanApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Telefon kapanıp açılınca tüm alarmlar silinir; bu sınıf onları yeniden kurar. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as AsistanApp
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.repository.enabledRemindersOnce().forEach { app.alarmScheduler.schedule(it) }
                app.alarmScheduler.scheduleDailyDigest()
            } finally {
                pending.finish()
            }
        }
    }
}
