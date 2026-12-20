package com.ummugulsum.aklimdayken.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ummugulsum.aklimdayken.MainActivity
import com.ummugulsum.aklimdayken.R

/** Bildirimi ekrana düşüren "postacı". */
object NotificationHelper {
    const val CHANNEL_ID = "reminders"
    private const val TAKEN_REQUEST_OFFSET = 500_000

    /** Android 8+ için bildirim kanalı. Kullanıcı bunu telefon ayarlarında "Hatırlatıcılar" diye görür. */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Hatırlatıcılar",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "İlaç saati, önemli günler ve diğer hatırlatmalar" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Bildirim izni verilmiş mi? (Android 13+ için kullanıcıdan izin gerekir) */
    fun canNotify(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /**
     * Bildirim gösterir. takenReminderId verilirse (ilaç hatırlatıcısı) bildirimin altına
     * "İçtim ✅" butonu eklenir; basınca uygulamayı açmadan kayıt tutulur.
     */
    @SuppressLint("MissingPermission") // izni canNotify() ile kontrol ediyoruz
    fun show(context: Context, id: Int, title: String, text: String, takenReminderId: Long? = null) {
        if (!canNotify(context)) return

        // Bildirime dokununca uygulama açılsın
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFD94F8C.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)

        if (takenReminderId != null) {
            val takenIntent = PendingIntent.getBroadcast(
                context,
                TAKEN_REQUEST_OFFSET + takenReminderId.toInt(),
                Intent(context, ReminderReceiver::class.java)
                    .setAction(ReminderReceiver.ACTION_TAKEN)
                    .putExtra(ReminderReceiver.EXTRA_ID, takenReminderId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "İçtim ✅", takenIntent)
        }

        NotificationManagerCompat.from(context).notify(id, builder.build())
    }

    fun cancel(context: Context, id: Int) {
        NotificationManagerCompat.from(context).cancel(id)
    }
}
