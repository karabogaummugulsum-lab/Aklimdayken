package com.ummugulsum.aklimdayken.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.TaskEntity
import com.ummugulsum.aklimdayken.data.local.TaskPriority
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class TaskFilter(val label: String) { ALL("Tümü"), ACTIVE("Aktif"), DONE("Biten") }

/** Ekranın ihtiyaç duyduğu her şey tek pakette. */
data class TasksUiState(
    val day: LocalDate = LocalDate.now(),
    val filter: TaskFilter = TaskFilter.ALL,
    val tasks: List<TaskEntity> = emptyList(),
    val doneCount: Int = 0,
    val totalCount: Int = 0
)

/**
 * Görevler ekranının "beyni". Ekran sadece gösterir; karar ve veri işleri burada.
 * Seçili gün veya filtre değişince liste otomatik yeniden hesaplanır.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(private val repository: AppRepository) : ViewModel() {
    private val selectedDay = MutableStateFlow(LocalDate.now())
    private val filter = MutableStateFlow(TaskFilter.ALL)

    // Gün değişince veritabanından o günün görevlerini dinlemeye başla
    private val tasksOfDay = selectedDay.flatMapLatest { day ->
        repository.tasksForDay(day.toEpochDay())
    }

    val uiState: StateFlow<TasksUiState> =
        combine(selectedDay, filter, tasksOfDay) { day, currentFilter, all ->
            val shown = when (currentFilter) {
                TaskFilter.ALL -> all
                TaskFilter.ACTIVE -> all.filter { !it.isDone }
                TaskFilter.DONE -> all.filter { it.isDone }
            }
            TasksUiState(day, currentFilter, shown, all.count { it.isDone }, all.size)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    fun previousDay() { selectedDay.value = selectedDay.value.minusDays(1) }
    fun nextDay() { selectedDay.value = selectedDay.value.plusDays(1) }
    fun goToday() { selectedDay.value = LocalDate.now() }
    fun setFilter(newFilter: TaskFilter) { filter.value = newFilter }

    /** editing null ise yeni görev ekler, değilse mevcut görevi günceller. */
    fun save(title: String, note: String, priority: TaskPriority, editing: TaskEntity?) {
        val cleanNote = note.trim().ifBlank { null }
        viewModelScope.launch {
            if (editing == null) {
                repository.addTask(
                    TaskEntity(
                        title = title.trim(),
                        note = cleanNote,
                        dateEpochDay = selectedDay.value.toEpochDay(),
                        priority = priority.value
                    )
                )
            } else {
                repository.updateTask(editing.copy(title = title.trim(), note = cleanNote, priority = priority.value))
            }
        }
    }

    /** Görevi bir sonraki güne taşır (bitmemiş olarak). */
    fun postpone(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(dateEpochDay = task.dateEpochDay + 1, isDone = false))
        }
    }

    /** Ertelemeyi geri al: görevi eski haline döndür. */
    fun undoPostpone(original: TaskEntity) {
        viewModelScope.launch { repository.updateTask(original) }
    }

    fun toggleDone(task: TaskEntity) {
        viewModelScope.launch { repository.updateTask(task.copy(isDone = !task.isDone)) }
    }

    fun delete(task: TaskEntity) { viewModelScope.launch { repository.deleteTask(task) } }

    /** "Geri al" için silinen görevi aynı haliyle geri koyar. */
    fun restore(task: TaskEntity) { viewModelScope.launch { repository.addTask(task) } }

    companion object {
        val Factory = viewModelFactory {
            initializer { TasksViewModel((this[APPLICATION_KEY] as AsistanApp).repository) }
        }
    }
}
