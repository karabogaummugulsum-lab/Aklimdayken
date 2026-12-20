package com.ummugulsum.aklimdayken.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.ReminderEntity
import com.ummugulsum.aklimdayken.data.local.ShoppingItemEntity
import com.ummugulsum.aklimdayken.data.local.TaskEntity
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import com.ummugulsum.aklimdayken.ui.days.ImportantDayUi
import com.ummugulsum.aklimdayken.ui.days.toSortedUi
import com.ummugulsum.aklimdayken.util.ReminderTime
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalDateTime

/** Ana ekranın tek bakışta gösterdiği özet. */
data class HomeUiState(
    val todayTasks: List<TaskEntity> = emptyList(),
    val upcomingDays: List<ImportantDayUi> = emptyList(),
    val shoppingToBuy: List<ShoppingItemEntity> = emptyList(),
    val nextReminder: ReminderEntity? = null,
    val nextReminderTime: LocalDateTime? = null
) {
    val doneCount: Int get() = todayTasks.count { it.isDone }
    val totalCount: Int get() = todayTasks.size
    val allDone: Boolean get() = totalCount > 0 && doneCount == totalCount
}

/**
 * 4 farklı tabloyu (görevler, önemli günler, alışveriş, hatırlatıcılar) aynı anda dinler
 * ve tek bir özet halinde birleştirir. Herhangi biri değişirse ana ekran kendiliğinden güncellenir.
 */
class HomeViewModel(repository: AppRepository) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.tasksForDay(LocalDate.now().toEpochDay()),
        repository.importantDays(),
        repository.shoppingItems(),
        repository.reminders()
    ) { tasks, days, shopping, reminders ->
        val now = LocalDateTime.now()
        val next = reminders
            .filter { it.isEnabled }
            .mapNotNull { r -> ReminderTime.nextTrigger(r, now)?.let { r to it } }
            .minByOrNull { it.second }
        HomeUiState(
            todayTasks = tasks,
            upcomingDays = days.toSortedUi().filter { it.daysLeft >= 0 }.take(3),
            shoppingToBuy = shopping.filter { !it.isBought },
            nextReminder = next?.first,
            nextReminderTime = next?.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel((this[APPLICATION_KEY] as AsistanApp).repository) }
        }
    }
}
