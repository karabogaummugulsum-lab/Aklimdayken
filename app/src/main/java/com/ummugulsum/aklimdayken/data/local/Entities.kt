package com.ummugulsum.aklimdayken.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Her @Entity veritabanında bir TABLO demek. Her alan (title, isDone...) tablonun bir SÜTUNU.

/** Görev önceliği. Veritabanında sayı olarak saklanır (0, 1, 2) ki sıralama kolay olsun. */
enum class TaskPriority(val value: Int, val label: String, val emoji: String) {
    LOW(0, "Sonra", "🟢"),
    NORMAL(1, "Normal", "🟡"),
    HIGH(2, "Acil", "🔴");

    companion object {
        fun from(value: Int): TaskPriority = entries.firstOrNull { it.value == value } ?: NORMAL
    }
}

/** Günlük yapılacak görev. Tarihi "epochDay" (1970'ten beri geçen gün sayısı) olarak saklıyoruz. */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String? = null,
    val dateEpochDay: Long,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "1") val priority: Int = TaskPriority.NORMAL.value // v2'de eklendi
)

/** Market reyonları: listede bu sırayla gösterilir (markette gezme sırası gibi). */
enum class ShoppingCategory(val label: String, val emoji: String) {
    MEYVE_SEBZE("Meyve & Sebze", "🥬"),
    FIRIN("Fırın", "🥖"),
    SUT_KAHVALTI("Süt & Kahvaltılık", "🧀"),
    ET_TAVUK("Et, Tavuk & Balık", "🍗"),
    TEMEL_GIDA("Temel Gıda", "🍝"),
    ATISTIRMALIK("Atıştırmalık", "🍫"),
    ICECEK("İçecek", "🥤"),
    TEMIZLIK("Temizlik", "🧽"),
    KISISEL_BAKIM("Kişisel Bakım", "🧴"),
    DIGER("Diğer", "🛍️");

    companion object {
        fun from(name: String): ShoppingCategory = entries.firstOrNull { it.name == name } ?: DIGER
    }
}

/** Alışveriş listesindeki bir ürün. */
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: String? = null,
    val note: String? = null,
    val isBought: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "DIGER") val category: String = ShoppingCategory.DIGER.name // v2'de eklendi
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
    val isEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "0") val isMedication: Boolean = false // v2'de eklendi: "İçtim" takibi
)

/** İlaç içildi kaydı: hangi hatırlatıcı, hangi gün, saat kaçta. (v2'de eklenen yeni tablo) */
@Entity(tableName = "medication_logs")
data class MedicationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reminderId: Long,
    val dateEpochDay: Long,
    val takenAtMillis: Long = System.currentTimeMillis()
)
