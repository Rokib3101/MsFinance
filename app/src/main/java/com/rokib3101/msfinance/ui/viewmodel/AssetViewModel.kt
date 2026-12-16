package com.rokib3101.msfinance.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.model.Asset
import com.rokib3101.msfinance.data.repo.AssetRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class AssetViewModel(private val repo: AssetRepository) : BaseViewModel() {
    val assets: StateFlow<List<Asset>> = repo.assets

    val netWorth: StateFlow<Double> = repo.assets
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    fun add(name: String, amount: Double) = launchSafely { repo.add(name, amount) }
    fun update(id: String, name: String, amount: Double) = launchSafely { repo.update(id, name, amount) }
    fun adjust(id: String, delta: Double) = launchSafely { repo.adjust(id, delta) }
    fun delete(id: String) = launchSafely { repo.delete(id) }
}
