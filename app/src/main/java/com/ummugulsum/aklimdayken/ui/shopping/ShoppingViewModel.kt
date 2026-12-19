package com.ummugulsum.aklimdayken.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.ShoppingItemEntity
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(val items: List<ShoppingItemEntity> = emptyList()) {
    val remainingCount: Int get() = items.count { !it.isBought }
    val boughtCount: Int get() = items.count { it.isBought }
}

class ShoppingViewModel(private val repository: AppRepository) : ViewModel() {

    val uiState: StateFlow<ShoppingUiState> = repository.shoppingItems()
        .map { ShoppingUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    /** Hızlı ekleme: sadece ürün adıyla. */
    fun quickAdd(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.addShoppingItem(ShoppingItemEntity(name = name.trim())) }
    }

    fun update(item: ShoppingItemEntity, name: String, quantity: String, note: String) {
        viewModelScope.launch {
            repository.updateShoppingItem(
                item.copy(
                    name = name.trim(),
                    quantity = quantity.trim().ifBlank { null },
                    note = note.trim().ifBlank { null }
                )
            )
        }
    }

    fun toggleBought(item: ShoppingItemEntity) {
        viewModelScope.launch { repository.updateShoppingItem(item.copy(isBought = !item.isBought)) }
    }

    fun delete(item: ShoppingItemEntity) { viewModelScope.launch { repository.deleteShoppingItem(item) } }
    fun restore(item: ShoppingItemEntity) { viewModelScope.launch { repository.addShoppingItem(item) } }
    fun clearBought() { viewModelScope.launch { repository.clearBoughtItems() } }

    companion object {
        val Factory = viewModelFactory {
            initializer { ShoppingViewModel((this[APPLICATION_KEY] as AsistanApp).repository) }
        }
    }
}
