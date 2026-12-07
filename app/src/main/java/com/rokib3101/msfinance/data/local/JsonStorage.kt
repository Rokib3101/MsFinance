package com.rokib3101.msfinance.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class JsonStorage(private val context: Context) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    private fun getFile(name: String): File = File(context.filesDir, "$name.json")

    suspend fun <T> readList(name: String, typeToken: TypeToken<List<T>>): List<T> = withContext(Dispatchers.IO) {
        try {
            val file = getFile(name)
            if (!file.exists()) return@withContext emptyList<T>()
            val json = file.readText()
            gson.fromJson<List<T>>(json, typeToken.type) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun <T> writeList(name: String, list: List<T>) = withContext(Dispatchers.IO) {
        try {
            val file = getFile(name)
            val json = gson.toJson(list)
            file.writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
