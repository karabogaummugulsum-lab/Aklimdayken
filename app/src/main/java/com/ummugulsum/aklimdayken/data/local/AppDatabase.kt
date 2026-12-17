package com.ummugulsum.aklimdayken.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Uygulamanın tek veritabanı ("aklimdayken.db"), telefonun içinde saklanır.
 * 4 tablo içerir. Uygulama kapanıp açılsa da veriler burada kalır.
 */
@Database(
    entities = [
        TaskEntity::class,
        ShoppingItemEntity::class,
        ImportantDayEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun importantDayDao(): ImportantDayDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // "Singleton": uygulama boyunca veritabanından sadece BİR tane açılır.
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aklimdayken.db"
                ).build().also { INSTANCE = it }
            }
    }
}
