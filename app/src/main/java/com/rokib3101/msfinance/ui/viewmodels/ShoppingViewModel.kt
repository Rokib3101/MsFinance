package com.rokib3101.msfinance.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.local.*
import com.rokib3101.msfinance.data.repository.ShoppingMarketRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ShoppingViewModel(private val repository: ShoppingMarketRepository) : ViewModel() {

    val marketLists: StateFlow<List<MarketListEntity>> = repository.marketListsFlow

    val marketItems: StateFlow<List<MarketItemEntity>> = repository.marketItemsFlow

    val comparatorLists: StateFlow<List<ComparatorListEntity>> = repository.comparatorListsFlow

    fun getMarketItemsFlow(listId: String): Flow<List<MarketItemEntity>> {
        return repository.getMarketItemsFlow(listId)
    }

    fun createMarketList(title: String, onCreated: (MarketListEntity) -> Unit) {
        viewModelScope.launch {
            val list = repository.createMarketList(title)
            onCreated(list)
        }
    }

    fun updateMarketList(list: MarketListEntity) {
        viewModelScope.launch {
            repository.updateMarketList(list)
        }
    }

    fun deleteMarketList(listId: String) {
        viewModelScope.launch {
            repository.deleteMarketList(listId)
        }
    }

    fun addMarketItem(listId: String, name: String, quantity: Double, unit: String, unitPrice: Double, boughtPrice: Double = 0.0) {
        viewModelScope.launch {
            repository.addMarketItem(listId, name, quantity, unit, unitPrice, boughtPrice)
        }
    }

    fun updateMarketItem(item: MarketItemEntity) {
        viewModelScope.launch {
            repository.updateMarketItem(item)
        }
    }

    fun deleteMarketItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteMarketItem(itemId)
        }
    }

    fun getComparatorItemsFlow(listId: String): Flow<List<ComparatorItemEntity>> {
        return repository.getComparatorItemsFlow(listId)
    }

    fun createComparatorList(title: String, onCreated: (ComparatorListEntity) -> Unit) {
        viewModelScope.launch {
            val list = repository.createComparatorList(title)
            onCreated(list)
        }
    }

    fun updateComparatorList(list: ComparatorListEntity) {
        viewModelScope.launch {
            repository.updateComparatorList(list)
        }
    }

    fun deleteComparatorList(listId: String) {
        viewModelScope.launch {
            repository.deleteComparatorList(listId)
        }
    }

    fun addComparatorItem(listId: String, name: String, quantity: Double, unit: String, totalPrice: Double) {
        viewModelScope.launch {
            repository.addComparatorItem(listId, name, quantity, unit, totalPrice)
        }
    }

    fun updateComparatorItem(item: ComparatorItemEntity) {
        viewModelScope.launch {
            repository.updateComparatorItem(item)
        }
    }

    fun deleteComparatorItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteComparatorItem(itemId)
        }
    }

    fun reload() {
        viewModelScope.launch {
            repository.reload()
        }
    }
}
