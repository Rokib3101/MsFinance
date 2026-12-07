package com.rokib3101.msfinance.data.repository

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.rokib3101.msfinance.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking

class ShoppingMarketRepository(private val context: Context) {
    private val storage = JsonStorage(context)

    private val _marketLists = MutableStateFlow<List<MarketListEntity>>(emptyList())
    val marketListsFlow: StateFlow<List<MarketListEntity>> = _marketLists.asStateFlow()

    private val _marketItems = MutableStateFlow<List<MarketItemEntity>>(emptyList())
    val marketItemsFlow: StateFlow<List<MarketItemEntity>> = _marketItems.asStateFlow()

    private val _comparatorLists = MutableStateFlow<List<ComparatorListEntity>>(emptyList())
    val comparatorListsFlow: StateFlow<List<ComparatorListEntity>> = _comparatorLists.asStateFlow()

    private val _comparatorItems = MutableStateFlow<List<ComparatorItemEntity>>(emptyList())

    init {
        runBlocking(Dispatchers.IO) {
            loadShopping()
        }
    }

    private suspend fun loadShopping() {
        _marketLists.value = storage.readList("market_lists", object : TypeToken<List<MarketListEntity>>() {})
        _marketItems.value = storage.readList("market_items", object : TypeToken<List<MarketItemEntity>>() {})
        _comparatorLists.value = storage.readList("comparator_lists", object : TypeToken<List<ComparatorListEntity>>() {})
        _comparatorItems.value = storage.readList("comparator_items", object : TypeToken<List<ComparatorItemEntity>>() {})
    }

    suspend fun reload() {
        loadShopping()
    }

    // Market Lists
    fun getMarketItemsFlow(listId: String): Flow<List<MarketItemEntity>> {
        return _marketItems.map { items -> items.filter { it.listId == listId } }
    }

    suspend fun createMarketList(title: String): MarketListEntity {
        val list = MarketListEntity(title = title, createdAt = System.currentTimeMillis())
        _marketLists.value = listOf(list) + _marketLists.value
        storage.writeList("market_lists", _marketLists.value)
        return list
    }

    suspend fun updateMarketList(list: MarketListEntity) {
        _marketLists.value = _marketLists.value.map { if (it.id == list.id) list else it }
        storage.writeList("market_lists", _marketLists.value)
    }

    suspend fun deleteMarketList(listId: String) {
        _marketLists.value = _marketLists.value.filter { it.id != listId }
        _marketItems.value = _marketItems.value.filter { it.listId != listId }
        storage.writeList("market_lists", _marketLists.value)
        storage.writeList("market_items", _marketItems.value)
    }

    suspend fun addMarketItem(listId: String, name: String, quantity: Double, unit: String, unitPrice: Double, boughtPrice: Double = 0.0) {
        val item = MarketItemEntity(listId = listId, name = name, quantity = quantity, unit = unit, unitPrice = unitPrice, isBought = false, boughtPrice = boughtPrice)
        _marketItems.value = _marketItems.value + item
        storage.writeList("market_items", _marketItems.value)
    }

    suspend fun updateMarketItem(item: MarketItemEntity) {
        _marketItems.value = _marketItems.value.map { if (it.id == item.id) item else it }
        storage.writeList("market_items", _marketItems.value)
    }

    suspend fun deleteMarketItem(itemId: String) {
        _marketItems.value = _marketItems.value.filter { it.id != itemId }
        storage.writeList("market_items", _marketItems.value)
    }

    // Comparator Lists
    fun getComparatorItemsFlow(listId: String): Flow<List<ComparatorItemEntity>> {
        return _comparatorItems.map { items -> items.filter { it.listId == listId } }
    }

    suspend fun createComparatorList(title: String): ComparatorListEntity {
        val list = ComparatorListEntity(title = title, createdAt = System.currentTimeMillis())
        _comparatorLists.value = listOf(list) + _comparatorLists.value
        storage.writeList("comparator_lists", _comparatorLists.value)
        return list
    }

    suspend fun updateComparatorList(list: ComparatorListEntity) {
        _comparatorLists.value = _comparatorLists.value.map { if (it.id == list.id) list else it }
        storage.writeList("comparator_lists", _comparatorLists.value)
    }

    suspend fun deleteComparatorList(listId: String) {
        _comparatorLists.value = _comparatorLists.value.filter { it.id != listId }
        _comparatorItems.value = _comparatorItems.value.filter { it.listId != listId }
        storage.writeList("comparator_lists", _comparatorLists.value)
        storage.writeList("comparator_items", _comparatorItems.value)
    }

    suspend fun addComparatorItem(listId: String, name: String, quantity: Double, unit: String, totalPrice: Double) {
        val item = ComparatorItemEntity(listId = listId, name = name, quantity = quantity, unit = unit, totalPrice = totalPrice)
        _comparatorItems.value = _comparatorItems.value + item
        storage.writeList("comparator_items", _comparatorItems.value)
    }

    suspend fun updateComparatorItem(item: ComparatorItemEntity) {
        _comparatorItems.value = _comparatorItems.value.map { if (it.id == item.id) item else it }
        storage.writeList("comparator_items", _comparatorItems.value)
    }

    suspend fun deleteComparatorItem(itemId: String) {
        _comparatorItems.value = _comparatorItems.value.filter { it.id != itemId }
        storage.writeList("comparator_items", _comparatorItems.value)
    }
}
