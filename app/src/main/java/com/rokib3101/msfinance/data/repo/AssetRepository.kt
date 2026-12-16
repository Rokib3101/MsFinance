package com.rokib3101.msfinance.data.repo

import com.rokib3101.msfinance.core.storage.jsonStore
import com.rokib3101.msfinance.data.model.Asset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

class AssetRepository(dir: File) {
    private val store = jsonStore<Asset>(File(dir, "assets.json"))
    private val mutex = Mutex()

    private val _assets = MutableStateFlow<List<Asset>>(emptyList())
    val assets: StateFlow<List<Asset>> = _assets.asStateFlow()

    suspend fun load() = mutex.withLock {
        _assets.value = store.read().sortedByDescending { it.lastModified }
    }

    suspend fun add(name: String, amount: Double) = mutex.withLock {
        val clean = name.trim()
        if (clean.isEmpty()) throw UserFacingException("Asset name is required.")
        save(_assets.value + Asset(name = clean, amount = amount))
    }

    suspend fun update(id: String, name: String, amount: Double) = mutex.withLock {
        val clean = name.trim()
        if (clean.isEmpty()) throw UserFacingException("Asset name is required.")
        save(_assets.value.map {
            if (it.id == id) it.copy(name = clean, amount = amount, lastModified = System.currentTimeMillis()) else it
        })
    }

    /** Adds [delta] to an existing asset (used by the cash counter). */
    suspend fun adjust(id: String, delta: Double) = mutex.withLock {
        save(_assets.value.map {
            if (it.id == id) it.copy(amount = it.amount + delta, lastModified = System.currentTimeMillis()) else it
        })
    }

    suspend fun delete(id: String) = mutex.withLock {
        save(_assets.value.filterNot { it.id == id })
    }

    suspend fun replaceAll(list: List<Asset>) = mutex.withLock { save(list) }

    /** Adds assets whose ids are not present yet. Returns how many were added. */
    suspend fun import(incoming: List<Asset>): Int = mutex.withLock {
        val known = _assets.value.map { it.id }.toHashSet()
        val fresh = incoming.filter { known.add(it.id) }
        if (fresh.isNotEmpty()) save(_assets.value + fresh)
        fresh.size
    }

    private suspend fun save(list: List<Asset>) {
        val sorted = list.sortedByDescending { it.lastModified }
        store.write(sorted)
        _assets.value = sorted
    }
}
