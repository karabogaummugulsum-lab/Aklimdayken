package com.ummugulsum.aklimdayken.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Her @Entity veritabanında bir TABLO demek. Her alan (title, isDone...) tablonun bir SÜTUNU.

/** Günlük yapılacak görev. Tarihi "epochDay" (1970'ten beri geçen gün sayısı) olarak saklıyoruz. */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String? = null,
    val dateEpochDay: Long,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/** Alışveriş listesindeki bir ürün. */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: String? = null,
    val note: String? = null,
    val isBought: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/** Önemli gün türleri: ekranda emoji ve Türkçe ad olarak gösterilir. */
enum class DayType(val label: String, val emoji: String) {
    BIRTHDAY("Doğum günü", "🎂"),
    EXAM("Sınav", "📝"),
    DEADLINE("Teslim", "⏰"),
    SPECIAL("Özel gün", "⭐")
}

/** Doğum günü, sınav, teslim tarihi gibi önemli günler. Tür, metin olarak (enum adı) saklanır. */
@Entity(tableName = "important_days")
data class ImportantDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String = DayType.SPECIAL.name,
    val dateEpochDay: Long,
    val repeatsYearly: Boolean = false,
    val note: String? = null
)

/** Saatli hatırlatıcı (ör. "Vitamin D - her gün 09:00"). Bildirim bu tablodan kurulur. */
@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val hour: Int,
    val minute: Int,
    val repeatDaily: Boolean = true,
    val dateEpochDay: Long? = null,
    val isEnabled: Boolean = true
)
