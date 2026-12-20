package com.ummugulsum.aklimdayken.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// DAO = "Data Access Object": veritabanına sorulan soruların (SQL sorgularının) listesi.
// Flow döndüren sorgular "canlı"dır: tablo değişince ekran kendiliğinden güncellenir.

@Dao
interface TaskDao {
    // Önce bitmemişler, onların içinde önce acil olanlar, sonra en yeniler
    @Query("SELECT * FROM tasks WHERE dateEpochDay = :day ORDER BY isDone ASC, priority DESC, createdAt DESC")
    fun tasksForDay(day: Long): Flow<List<TaskEntity>>

    @Insert suspend fun insert(task: TaskEntity): Long
    @Update suspend fun update(task: TaskEntity)
    @Delete suspend fun delete(task: TaskEntity)
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items ORDER BY isBought ASC, createdAt DESC")
    fun getAll(): Flow<List<ShoppingItemEntity>>

    @Insert suspend fun insert(item: ShoppingItemEntity): Long
    @Update suspend fun update(item: ShoppingItemEntity)
    @Delete suspend fun delete(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE isBought = 1")
    suspend fun clearBought()
}

@Dao
interface ImportantDayDao {
    @Query("SELECT * FROM important_days ORDER BY dateEpochDay ASC")
    fun getAll(): Flow<List<ImportantDayEntity>>

    @Insert suspend fun insert(day: ImportantDayEntity): Long
    @Update suspend fun update(day: ImportantDayEntity)
    @Delete suspend fun delete(day: ImportantDayEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY hour ASC, minute ASC")
    fun getAll(): Flow<List<ReminderEntity>>

    /** Telefon yeniden başlayınca alarmları tekrar kurmak için (Flow değil, tek seferlik liste). */
    @Query("SELECT * FROM reminders WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Insert suspend fun insert(reminder: ReminderEntity): Long
    @Update suspend fun update(reminder: ReminderEntity)
    @Delete suspend fun delete(reminder: ReminderEntity)
}

@Dao
interface MedicationLogDao {
    /** Son X günün "içtim" kayıtları (ekrandaki 7 günlük noktalar için). */
    @Query("SELECT * FROM medication_logs WHERE dateEpochDay >= :fromDay")
    fun logsSince(fromDay: Long): Flow<List<MedicationLogEntity>>

    @Query("SELECT COUNT(*) FROM medication_logs WHERE reminderId = :reminderId AND dateEpochDay = :day")
    suspend fun countFor(reminderId: Long, day: Long): Int

    @Insert suspend fun insert(log: MedicationLogEntity): Long

    @Query("DELETE FROM medication_logs WHERE reminderId = :reminderId AND dateEpochDay = :day")
    suspend fun deleteFor(reminderId: Long, day: Long)
}
