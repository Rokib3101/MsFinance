package com.rokib3101.msfinance.data.repo

import com.rokib3101.msfinance.core.storage.jsonStore
import com.rokib3101.msfinance.data.model.ComparatorItem
import com.rokib3101.msfinance.data.model.ComparatorList
import com.rokib3101.msfinance.data.model.MarketItem
import com.rokib3101.msfinance.data.model.MarketList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/** Shopping (market) lists and unit-price comparator lists. */
class ShoppingRepository(dir: File) {
    private val marketListStore = jsonStore<MarketList>(File(dir, "market_lists.json"))
    private val marketItemStore = jsonStore<MarketItem>(File(dir, "market_items.json"))
    private val comparatorListStore = jsonStore<ComparatorList>(File(dir, "comparator_lists.json"))
    private val comparatorItemStore = jsonStore<ComparatorItem>(File(dir, "comparator_items.json"))
    private val mutex = Mutex()

    private val _marketLists = MutableStateFlow<List<MarketList>>(emptyList())
    val marketLists: StateFlow<List<MarketList>> = _marketLists.asStateFlow()

    private val _marketItems = MutableStateFlow<List<MarketItem>>(emptyList())
    val marketItems: StateFlow<List<MarketItem>> = _marketItems.asStateFlow()

    private val _comparatorLists = MutableStateFlow<List<ComparatorList>>(emptyList())
    val comparatorLists: StateFlow<List<ComparatorList>> = _comparatorLists.asStateFlow()

    private val _comparatorItems = MutableStateFlow<List<ComparatorItem>>(emptyList())
    val comparatorItems: StateFlow<List<ComparatorItem>> = _comparatorItems.asStateFlow()

    suspend fun load() = mutex.withLock {
        _marketLists.value = marketListStore.read().sortedByDescending { it.createdAt }
        _marketItems.value = marketItemStore.read()
        _comparatorLists.value = comparatorListStore.read().sortedByDescending { it.createdAt }
        _comparatorItems.value = comparatorItemStore.read()
    }

    // ---- Market lists ---------------------------------------------------------------------

    suspend fun createMarketList(title: String): MarketList = mutex.withLock {
        val list = MarketList(title = requireTitle(title))
        val all = listOf(list) + _marketLists.value
        marketListStore.write(all)
        _marketLists.value = all
        list
    }

    suspend fun renameMarketList(id: String, title: String) = mutex.withLock {
        val clean = requireTitle(title)
        val all = _marketLists.value.map { if (it.id == id) it.copy(title = clean) else it }
        marketListStore.write(all)
        _marketLists.value = all
    }

    suspend fun deleteMarketList(id: String) = mutex.withLock {
        val lists = _marketLists.value.filterNot { it.id == id }
        val items = _marketItems.value.filterNot { it.listId == id }
        marketItemStore.write(items)
        marketListStore.write(lists)
        _marketItems.value = items
        _marketLists.value = lists
    }

    suspend fun saveMarketItem(item: MarketItem) = mutex.withLock {
        if (item.name.isBlank()) throw UserFacingException("Item name is required.")
        val exists = _marketItems.value.any { it.id == item.id }
        val all = if (exists) _marketItems.value.map { if (it.id == item.id) item else it } else _marketItems.value + item
        marketItemStore.write(all)
        _marketItems.value = all
    }

    suspend fun deleteMarketItem(id: String) = mutex.withLock {
        val all = _marketItems.value.filterNot { it.id == id }
        marketItemStore.write(all)
        _marketItems.value = all
    }

    // ---- Comparator lists -----------------------------------------------------------------

    suspend fun createComparatorList(title: String): ComparatorList = mutex.withLock {
        val list = ComparatorList(title = requireTitle(title))
        val all = listOf(list) + _comparatorLists.value
        comparatorListStore.write(all)
        _comparatorLists.value = all
        list
    }

    suspend fun renameComparatorList(id: String, title: String) = mutex.withLock {
        val clean = requireTitle(title)
        val all = _comparatorLists.value.map { if (it.id == id) it.copy(title = clean) else it }
        comparatorListStore.write(all)
        _comparatorLists.value = all
    }

    suspend fun deleteComparatorList(id: String) = mutex.withLock {
        val lists = _comparatorLists.value.filterNot { it.id == id }
        val items = _comparatorItems.value.filterNot { it.listId == id }
        comparatorItemStore.write(items)
        comparatorListStore.write(lists)
        _comparatorItems.value = items
        _comparatorLists.value = lists
    }

    suspend fun saveComparatorItem(item: ComparatorItem) = mutex.withLock {
        if (item.name.isBlank()) throw UserFacingException("Item name is required.")
        if (item.quantity <= 0) throw UserFacingException("Quantity must be greater than zero.")
        val exists = _comparatorItems.value.any { it.id == item.id }
        val all = if (exists) _comparatorItems.value.map { if (it.id == item.id) item else it } else _comparatorItems.value + item
        comparatorItemStore.write(all)
        _comparatorItems.value = all
    }

    suspend fun deleteComparatorItem(id: String) = mutex.withLock {
        val all = _comparatorItems.value.filterNot { it.id == id }
        comparatorItemStore.write(all)
        _comparatorItems.value = all
    }

    // ---- Backup support -------------------------------------------------------------------

    /** Replaces all shopping lists (full restore). */
    suspend fun replaceMarket(lists: List<MarketList>, items: List<MarketItem>) = mutex.withLock {
        writeMarket(lists, items)
    }

    /** Appends lists (import). Existing lists are kept. */
    suspend fun appendMarket(lists: List<MarketList>, items: List<MarketItem>) = mutex.withLock {
        writeMarket(lists + _marketLists.value, _marketItems.value + items)
    }

    suspend fun replaceComparator(lists: List<ComparatorList>, items: List<ComparatorItem>) = mutex.withLock {
        writeComparator(lists, items)
    }

    suspend fun appendComparator(lists: List<ComparatorList>, items: List<ComparatorItem>) = mutex.withLock {
        writeComparator(lists + _comparatorLists.value, _comparatorItems.value + items)
    }

    private suspend fun writeMarket(lists: List<MarketList>, items: List<MarketItem>) {
        val sorted = lists.sortedByDescending { it.createdAt }
        marketItemStore.write(items)
        marketListStore.write(sorted)
        _marketItems.value = items
        _marketLists.value = sorted
    }

    private suspend fun writeComparator(lists: List<ComparatorList>, items: List<ComparatorItem>) {
        val sorted = lists.sortedByDescending { it.createdAt }
        comparatorItemStore.write(items)
        comparatorListStore.write(sorted)
        _comparatorItems.value = items
        _comparatorLists.value = sorted
    }

    private fun requireTitle(title: String): String {
        val clean = title.trim()
        if (clean.isEmpty()) throw UserFacingException("Title is required.")
        return clean
    }
}
