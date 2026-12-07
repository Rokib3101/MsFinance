package com.rokib3101.msfinance.data.repository

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.rokib3101.msfinance.data.local.AssetEntity
import com.rokib3101.msfinance.data.local.JsonStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking

class AssetRepository(private val context: Context) {
    private val storage = JsonStorage(context)

    private val _assets = MutableStateFlow<List<AssetEntity>>(emptyList())
    val assetsFlow: StateFlow<List<AssetEntity>> = _assets.asStateFlow()

    init {
        runBlocking(Dispatchers.IO) {
            loadAssets()
        }
    }

    private suspend fun loadAssets() {
        _assets.value = storage.readList("assets", object : TypeToken<List<AssetEntity>>() {})
            .sortedByDescending { it.lastModified }
    }

    suspend fun reload() {
        loadAssets()
    }

    private suspend fun saveAssets(list: List<AssetEntity>) {
        _assets.value = list.sortedByDescending { it.lastModified }
        storage.writeList("assets", list)
    }

    suspend fun addAsset(name: String, amount: Double) {
        val asset = AssetEntity(name = name, amount = amount, lastModified = System.currentTimeMillis())
        saveAssets(_assets.value + asset)
    }

    suspend fun updateAsset(id: String, name: String? = null, amount: Double? = null) {
        val updated = _assets.value.map {
            if (it.id == id) {
                it.copy(
                    name = name ?: it.name,
                    amount = amount ?: it.amount,
                    lastModified = System.currentTimeMillis()
                )
            } else it
        }
        saveAssets(updated)
    }

    suspend fun deleteAsset(id: String) {
        saveAssets(_assets.value.filter { it.id != id })
    }

    suspend fun clearAssets() {
        saveAssets(emptyList())
    }
}
