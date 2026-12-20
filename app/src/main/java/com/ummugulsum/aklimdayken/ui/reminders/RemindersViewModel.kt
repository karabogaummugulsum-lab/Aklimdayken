package com.ummugulsum.aklimdayken.ui.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.MedicationLogEntity
import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import com.ummugulsum.aklimdayken.notifications.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Ekranda gösterilecek hali: hatırlatıcı + (ilaçsa) bugün içildi mi + son 7 gün. */
data class ReminderUi(
    val reminder: ReminderEntity,
    val takenToday: MedicationLogEntity?,
    val lastSevenDays: List<Pair<LocalDate, Boolean>> // eskiden bugüne: (gün, içildi mi)
)

/**
 * Hatırlatıcılar ekranının beyni.
 * Her değişiklikte HEM veritabanını HEM de telefonun alarmını günceller.
 */
class RemindersViewModel(
    private val repository: AppRepository,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    private val today = LocalDate.now()

    val reminders: StateFlow<List<ReminderUi>> = combine(
        repository.reminders(),
        repository.medicationLogsSince(today.minusDays(6).toEpochDay())
    ) { reminders, logs ->
        reminders.map { r ->
            val myLogs = logs.filter { it.reminderId == r.id }
            val takenDays = myLogs.map { it.dateEpochDay }.toSet()
            ReminderUi(
                reminder = r,
                takenToday = myLogs.firstOrNull { it.dateEpochDay == today.toEpochDay() },
                lastSevenDays = (6 downTo 0).map { back ->
                    val day = today.minusDays(back.toLong())
                    day to (day.toEpochDay() in takenDays)
                }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(
        title: String,
        hour: Int,
        minute: Int,
        repeatDaily: Boolean,
        date: LocalDate,
        isMedication: Boolean,
        editing: ReminderEntity?
    ) {
        viewModelScope.launch {
            val reminder = ReminderEntity(
                id = editing?.id ?: 0,
                title = title.trim(),
                hour = hour,
                minute = minute,
                repeatDaily = repeatDaily,
                dateEpochDay = if (repeatDaily) null else date.toEpochDay(),
                isEnabled = true,
                isMedication = isMedication
            )
            val saved = if (editing == null) {
                reminder.copy(id = repository.addReminder(reminder)) // yeni id'yi alarm için kullan
            } else {
                repository.updateReminder(reminder); reminder
            }
            scheduler.schedule(saved)
        }
    }

    fun setEnabled(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = enabled)
            repository.updateReminder(updated)
            if (enabled) scheduler.schedule(updated) else scheduler.cancel(updated)
        }
    }

    fun markTaken(reminder: ReminderEntity) { viewModelScope.launch { repository.markTaken(reminder.id) } }
    fun unmarkTaken(reminder: ReminderEntity) { viewModelScope.launch { repository.unmarkTaken(reminder.id) } }

    fun delete(reminder: ReminderEntity) {
        viewModelScope.launch {
            scheduler.cancel(reminder)
            repository.deleteReminder(reminder)
        }
    }

    fun restore(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.addReminder(reminder)
            if (reminder.isEnabled) scheduler.schedule(reminder)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AsistanApp
                RemindersViewModel(app.repository, app.alarmScheduler)
            }
        }
    }
}
