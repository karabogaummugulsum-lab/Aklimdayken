package com.ummugulsum.aklimdayken.data.repository

import com.ummugulsum.aklimdayken.data.local.AppDatabase
import com.ummugulsum.aklimdayken.data.local.ImportantDayEntity
import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import com.ummugulsum.aklimdayken.data.local.ShoppingItemEntity
import com.ummugulsum.aklimdayken.data.local.TaskEntity

/**
 * Repository = ekranlar ile veritabanı arasındaki "aracı".
 * Ekranlar veriyi nereden geldiğini bilmeden buradan ister.
 * Yarın bulut senkronizasyonu eklesek sadece bu sınıf değişir, ekranlar değişmez.
 */
class AppRepository(db: AppDatabase) {
    private val taskDao = db.taskDao()
    private val shoppingDao = db.shoppingDao()
    private val dayDao = db.importantDayDao()
    private val reminderDao = db.reminderDao()

    // Görevler
    fun tasksForDay(day: Long) = taskDao.tasksForDay(day)
    suspend fun addTask(task: TaskEntity) = taskDao.insert(task)
    suspend fun updateTask(task: TaskEntity) = taskDao.update(task)
    suspend fun deleteTask(task: TaskEntity) = taskDao.delete(task)

    // Alışveriş
    fun shoppingItems() = shoppingDao.getAll()
    suspend fun addShoppingItem(item: ShoppingItemEntity) = shoppingDao.insert(item)
    suspend fun updateShoppingItem(item: ShoppingItemEntity) = shoppingDao.update(item)
    suspend fun deleteShoppingItem(item: ShoppingItemEntity) = shoppingDao.delete(item)
    suspend fun clearBoughtItems() = shoppingDao.clearBought()

    // Önemli günler
    fun importantDays() = dayDao.getAll()
    suspend fun addDay(day: ImportantDayEntity) = dayDao.insert(day)
    suspend fun updateDay(day: ImportantDayEntity) = dayDao.update(day)
    suspend fun deleteDay(day: ImportantDayEntity) = dayDao.delete(day)

    // Hatırlatıcılar
    fun reminders() = reminderDao.getAll()
    suspend fun enabledRemindersOnce() = reminderDao.getEnabledOnce()
    suspend fun reminderById(id: Long) = reminderDao.getById(id)
    suspend fun addReminder(reminder: ReminderEntity) = reminderDao.insert(reminder)
    suspend fun updateReminder(reminder: ReminderEntity) = reminderDao.update(reminder)
    suspend fun deleteReminder(reminder: ReminderEntity) = reminderDao.delete(reminder)
}
