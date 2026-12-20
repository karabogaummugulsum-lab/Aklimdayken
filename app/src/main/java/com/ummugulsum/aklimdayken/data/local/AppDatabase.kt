package com.ummugulsum.aklimdayken.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ummugulsum.aklimdayken.util.ShoppingCategorizer

/**
 * Uygulamanın tek veritabanı ("aklimdayken.db"), telefonun içinde saklanır.
 * Uygulama kapanıp açılsa da veriler burada kalır.
 *
 * Sürüm 1: görevler, alışveriş, önemli günler, hatırlatıcılar
 * Sürüm 2: + görev önceliği, + alışveriş kategorisi, + ilaç takibi (yeni tablo)
 */
@Database(
    entities = [
        TaskEntity::class,
        ShoppingItemEntity::class,
        ImportantDayEntity::class,
        ReminderEntity::class,
        MedicationLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun importantDayDao(): ImportantDayDao
    abstract fun reminderDao(): ReminderDao
    abstract fun medicationLogDao(): MedicationLogDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        /**
         * MIGRATION (veritabanı güncellemesi): Uygulama güncellenince kullanıcının verileri SİLİNMEZ.
         * Eski tablolara yeni sütunlar eklenir, yeni tablo oluşturulur,
         * mevcut alışveriş ürünleri de otomatik olarak reyonlarına yerleştirilir.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tasks ADD COLUMN priority INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE shopping_items ADD COLUMN category TEXT NOT NULL DEFAULT 'DIGER'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN isMedication INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS medication_logs (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "reminderId INTEGER NOT NULL, " +
                        "dateEpochDay INTEGER NOT NULL, " +
                        "takenAtMillis INTEGER NOT NULL)"
                )
                // Var olan ürünleri reyonlarına yerleştir
                db.query("SELECT id, name FROM shopping_items").use { cursor ->
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        val name = cursor.getString(1)
                        db.execSQL(
                            "UPDATE shopping_items SET category = ? WHERE id = ?",
                            arrayOf<Any>(ShoppingCategorizer.categorize(name).name, id)
                        )
                    }
                }
            }
        }

        // "Singleton": uygulama boyunca veritabanından sadece BİR tane açılır.
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aklimdayken.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
