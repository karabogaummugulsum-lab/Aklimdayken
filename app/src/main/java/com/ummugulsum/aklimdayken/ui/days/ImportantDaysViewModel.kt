package com.ummugulsum.aklimdayken.ui.days

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.DayType
import com.ummugulsum.aklimdayken.data.local.ImportantDayEntity
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ImportantDaysViewModel(private val repository: AppRepository) : ViewModel() {

    val days: StateFlow<List<ImportantDayUi>> = repository.importantDays()
        .map { it.toSortedUi() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(
        title: String,
        type: DayType,
        date: LocalDate,
        repeatsYearly: Boolean,
        note: String,
        editing: ImportantDayEntity?
    ) {
        val cleanNote = note.trim().ifBlank { null }
        viewModelScope.launch {
            if (editing == null) {
                repository.addDay(
                    ImportantDayEntity(
                        title = title.trim(), type = type.name, dateEpochDay = date.toEpochDay(),
                        repeatsYearly = repeatsYearly, note = cleanNote
                    )
                )
            } else {
                repository.updateDay(
                    editing.copy(
                        title = title.trim(), type = type.name, dateEpochDay = date.toEpochDay(),
                        repeatsYearly = repeatsYearly, note = cleanNote
                    )
                )
            }
        }
    }

    fun delete(day: ImportantDayEntity) { viewModelScope.launch { repository.deleteDay(day) } }
    fun restore(day: ImportantDayEntity) { viewModelScope.launch { repository.addDay(day) } }

    companion object {
        val Factory = viewModelFactory {
            initializer { ImportantDaysViewModel((this[APPLICATION_KEY] as AsistanApp).repository) }
        }
    }
}
