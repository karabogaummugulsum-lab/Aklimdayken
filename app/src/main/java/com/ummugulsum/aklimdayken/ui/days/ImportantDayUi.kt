package com.ummugulsum.aklimdayken.ui.days

import com.ummugulsum.aklimdayken.data.local.DayType
import com.ummugulsum.aklimdayken.data.local.ImportantDayEntity
import com.ummugulsum.aklimdayken.util.DateUtils
import java.time.LocalDate

/**
 * Ekranda gösterilecek hali: veritabanındaki kayıt + HESAPLANAN bilgiler.
 * "Kaç gün kaldı" veritabanında saklanmaz; her açılışta bugüne göre hesaplanır, hiç eskimez.
 */
data class ImportantDayUi(
    val entity: ImportantDayEntity,
    val type: DayType,
    val nextDate: LocalDate,
    val daysLeft: Long,
    val turningAge: Int?
)

fun ImportantDayEntity.toUi(today: LocalDate = LocalDate.now()): ImportantDayUi {
    val dayType = DayType.entries.firstOrNull { it.name == type } ?: DayType.SPECIAL
    val original = LocalDate.ofEpochDay(dateEpochDay)
    val next = DateUtils.nextOccurrence(original, repeatsYearly, today)
    // Doğum yılı girildiyse "26. yaş günü" gibi gösterelim
    val age = if (dayType == DayType.BIRTHDAY && repeatsYearly && original.year < today.year) {
        next.year - original.year
    } else null
    return ImportantDayUi(this, dayType, next, DateUtils.daysBetween(today, next), age)
}

/** Yaklaşanlar önce (en yakın en üstte), geçmiş olanlar en sonda. */
fun List<ImportantDayEntity>.toSortedUi(today: LocalDate = LocalDate.now()): List<ImportantDayUi> =
    map { it.toUi(today) }.sortedWith(compareBy({ it.daysLeft < 0 }, { kotlin.math.abs(it.daysLeft) }))
