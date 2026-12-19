package com.ummugulsum.aklimdayken.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Tarihle ilgili küçük yardımcılar: Türkçe biçimlendirme, "kaç gün kaldı", yıllık tekrar. */
object DateUtils {
    private val turkish: Locale = Locale.forLanguageTag("tr-TR")

    fun format(date: LocalDate, pattern: String = "d MMMM yyyy"): String =
        date.format(DateTimeFormatter.ofPattern(pattern, turkish))

    /** "Bugün", "Yarın", "Dün" ya da "21 Aralık Pazartesi" */
    fun friendlyDay(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
        today -> "Bugün"
        today.plusDays(1) -> "Yarın"
        today.minusDays(1) -> "Dün"
        else -> format(date, "d MMMM EEEE")
    }

    /**
     * Yıllık tekrar eden günlerde (doğum günü gibi) bir sonraki yıl dönümünü bulur.
     * Örn: doğum günü 5 Mart 2000, bugün 18 Aralık 2026 → 5 Mart 2027.
     */
    fun nextOccurrence(date: LocalDate, repeatsYearly: Boolean, today: LocalDate = LocalDate.now()): LocalDate {
        if (!repeatsYearly) return date
        val thisYear = date.withYear(today.year) // 29 Şubat otomatik 28 Şubat'a döner
        return if (thisYear.isBefore(today)) date.withYear(today.year + 1) else thisYear
    }

    fun daysBetween(from: LocalDate, to: LocalDate): Long = ChronoUnit.DAYS.between(from, to)

    fun daysLeftText(days: Long): String = when {
        days < 0 -> "Geçti"
        days == 0L -> "Bugün"
        days == 1L -> "Yarın"
        else -> "$days gün kaldı"
    }
}
