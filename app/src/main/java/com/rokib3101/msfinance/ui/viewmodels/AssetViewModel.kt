package com.rokib3101.msfinance.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.local.AssetEntity
import com.rokib3101.msfinance.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AssetViewModel(private val repository: AssetRepository) : ViewModel() {

    val assets: StateFlow<List<AssetEntity>> = repository.assetsFlow

    val totalNetWorth: StateFlow<Double> = assets.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    fun addAsset(name: String, amount: Double) {
        viewModelScope.launch {
            repository.addAsset(name, amount)
        }
    }

    fun updateAsset(id: String, name: String? = null, amount: Double? = null) {
        viewModelScope.launch {
            repository.updateAsset(id, name, amount)
        }
    }

    fun deleteAsset(id: String) {
        viewModelScope.launch {
            repository.deleteAsset(id)
        }
    }

    fun reload() {
        viewModelScope.launch {
            repository.reload()
        }
    }
}
