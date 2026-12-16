package com.rokib3101.msfinance.ui.viewmodel

import com.rokib3101.msfinance.data.model.ComparatorItem
import com.rokib3101.msfinance.data.model.ComparatorList
import com.rokib3101.msfinance.data.model.MarketItem
import com.rokib3101.msfinance.data.model.MarketList
import com.rokib3101.msfinance.data.repo.ShoppingRepository
import kotlinx.coroutines.flow.StateFlow

class ShoppingViewModel(private val repo: ShoppingRepository) : BaseViewModel() {
    val marketLists: StateFlow<List<MarketList>> = repo.marketLists
    val marketItems: StateFlow<List<MarketItem>> = repo.marketItems
    val comparatorLists: StateFlow<List<ComparatorList>> = repo.comparatorLists
    val comparatorItems: StateFlow<List<ComparatorItem>> = repo.comparatorItems

    // Shopping lists
    fun createMarketList(title: String, onCreated: (MarketList) -> Unit) {
        launchSafely { onCreated(repo.createMarketList(title)) }
    }
    fun renameMarketList(id: String, title: String) = launchSafely { repo.renameMarketList(id, title) }
    fun deleteMarketList(id: String) = launchSafely { repo.deleteMarketList(id) }
    fun saveMarketItem(item: MarketItem) = launchSafely { repo.saveMarketItem(item) }
    fun deleteMarketItem(id: String) = launchSafely { repo.deleteMarketItem(id) }

    // Price comparator
    fun createComparatorList(title: String, onCreated: (ComparatorList) -> Unit) {
        launchSafely { onCreated(repo.createComparatorList(title)) }
    }
    fun renameComparatorList(id: String, title: String) = launchSafely { repo.renameComparatorList(id, title) }
    fun deleteComparatorList(id: String) = launchSafely { repo.deleteComparatorList(id) }
    fun saveComparatorItem(item: ComparatorItem) = launchSafely { repo.saveComparatorItem(item) }
    fun deleteComparatorItem(id: String) = launchSafely { repo.deleteComparatorItem(id) }
}
