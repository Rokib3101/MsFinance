package com.rokib3101.msfinance.core.storage

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.reflect.Type

/**
 * A list of items persisted as a JSON array in a single file.
 *
 * - Writes are atomic (temp file + rename), so a crash mid-write can't corrupt the data.
 * - If the file can't be parsed it is moved aside as `<name>.corrupt` instead of being
 *   silently overwritten by the next save.
 * - Reads and writes are serialised with a mutex.
 *
 * The file names and field names are identical to earlier versions of the app, so existing
 * user data keeps working.
 */
class JsonStore<T : Any>(
    private val file: File,
    private val listType: Type,
    private val gson: Gson = DEFAULT_GSON
) {
    private val mutex = Mutex()

    suspend fun read(): List<T> = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!file.exists()) return@withLock emptyList()
            try {
                val parsed: List<T?>? = file.reader(Charsets.UTF_8).use { gson.fromJson(it, listType) }
                parsed?.filterNotNull() ?: emptyList()
            } catch (e: Exception) {
                quarantine()
                emptyList()
            }
        }
    }

    suspend fun write(items: List<T>) = withContext(Dispatchers.IO) {
        mutex.withLock {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(gson.toJson(items, listType), Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                // Some filesystems refuse to rename over an existing file.
                file.delete()
                if (!tmp.renameTo(file)) {
                    tmp.copyTo(file, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }

    suspend fun exists(): Boolean = withContext(Dispatchers.IO) { file.exists() }

    private fun quarantine() {
        try {
            val bad = File(file.parentFile, file.name + ".corrupt")
            bad.delete()
            file.renameTo(bad)
        } catch (_: Exception) {
        }
    }

    companion object {
        val DEFAULT_GSON: Gson = GsonBuilder().create()
    }
}

inline fun <reified T : Any> jsonStore(file: File): JsonStore<T> =
    JsonStore(file, TypeToken.getParameterized(List::class.java, T::class.java).type)
