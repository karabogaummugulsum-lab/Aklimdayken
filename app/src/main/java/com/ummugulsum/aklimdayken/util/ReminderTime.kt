package com.ummugulsum.aklimdayken.util

import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Bir hatırlatıcının bir sonraki çalma zamanını hesaplar. */
object ReminderTime {

    /**
     * Her gün tekrarlayan: bugün o saat geçmediyse bugün, geçtiyse yarın.
     * Bir kerelik: seçilen gün+saat; geçmişte kaldıysa null (artık çalmayacak).
     */
    fun nextTrigger(reminder: ReminderEntity, now: LocalDateTime = LocalDateTime.now()): LocalDateTime? {
        val time = LocalTime.of(reminder.hour, reminder.minute)
        return if (reminder.repeatDaily) {
            val today = now.toLocalDate().atTime(time)
            if (today.isAfter(now)) today else today.plusDays(1)
        } else {
            val day = reminder.dateEpochDay?.let { LocalDate.ofEpochDay(it) } ?: return null
            val at = day.atTime(time)
            if (at.isAfter(now)) at else null
        }
    }

    fun format(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)
}
