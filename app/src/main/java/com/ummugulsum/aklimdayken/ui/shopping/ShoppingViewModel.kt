package com.ummugulsum.aklimdayken.ui.shopping

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ummugulsum.aklimdayken.AsistanApp
import com.ummugulsum.aklimdayken.data.local.ShoppingCategory
import com.ummugulsum.aklimdayken.data.local.ShoppingItemEntity
import com.ummugulsum.aklimdayken.data.repository.AppRepository
import com.ummugulsum.aklimdayken.util.ShoppingCategorizer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(val items: List<ShoppingItemEntity> = emptyList()) {
    val toBuy: List<ShoppingItemEntity> get() = items.filter { !it.isBought }
    val bought: List<ShoppingItemEntity> get() = items.filter { it.isBought }
    val remainingCount: Int get() = toBuy.size
    val boughtCount: Int get() = bought.size

    /** Alınacaklar, market reyonu sırasına göre gruplanmış hali. */
    val groupedToBuy: List<Pair<ShoppingCategory, List<ShoppingItemEntity>>>
        get() = toBuy
            .groupBy { ShoppingCategory.from(it.category) }
            .toList()
            .sortedBy { it.first.ordinal }
}

class ShoppingViewModel(private val repository: AppRepository) : ViewModel() {

    val uiState: StateFlow<ShoppingUiState> = repository.shoppingItems()
        .map { ShoppingUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    /** Hızlı ekleme: sadece ürün adıyla. Reyonu otomatik tahmin edilir. */
    fun quickAdd(name: String) {
        if (name.isBlank()) return
        val category = ShoppingCategorizer.categorize(name)
        viewModelScope.launch {
            repository.addShoppingItem(ShoppingItemEntity(name = name.trim(), category = category.name))
        }
    }

    fun update(item: ShoppingItemEntity, name: String, quantity: String, note: String, category: ShoppingCategory) {
        viewModelScope.launch {
            repository.updateShoppingItem(
                item.copy(
                    name = name.trim(),
                    quantity = quantity.trim().ifBlank { null },
                    note = note.trim().ifBlank { null },
                    category = category.name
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
