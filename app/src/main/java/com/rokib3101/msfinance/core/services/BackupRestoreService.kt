package com.rokib3101.msfinance.core.services

import android.content.Context
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.rokib3101.msfinance.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class BackupSummary(
    val transactionCount: Int,
    val trashedCount: Int,
    val walletCount: Int,
    val categoryCount: Int,
    val assetCount: Int,
    val marketListCount: Int,
    val comparatorListCount: Int,
    val latestTransactionDate: Date?,
    val backupDate: Date?,
    val version: Int
)

class BackupRestoreService(private val context: Context) {
    private val storage = JsonStorage(context)
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    private fun getISO8601Date(timestamp: Long?): String? {
        if (timestamp == null) return null
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)
        return sdf.format(Date(timestamp))
    }

    suspend fun exportToJson(): String? = withContext(Dispatchers.IO) {
        try {
            val transactions = storage.readList("transactions", object : TypeToken<List<TransactionEntity>>() {})
            val wallets = storage.readList("wallets", object : TypeToken<List<WalletEntity>>() {})
            val categories = storage.readList("categories", object : TypeToken<List<CategoryEntity>>() {})
            val assets = storage.readList("assets", object : TypeToken<List<AssetEntity>>() {})
            val marketLists = storage.readList("market_lists", object : TypeToken<List<MarketListEntity>>() {})
            val marketItems = storage.readList("market_items", object : TypeToken<List<MarketItemEntity>>() {})
            val comparatorLists = storage.readList("comparator_lists", object : TypeToken<List<ComparatorListEntity>>() {})
            val comparatorItems = storage.readList("comparator_items", object : TypeToken<List<ComparatorItemEntity>>() {})

            val data = mapOf(
                "version" to 4,
                "backupDate" to getISO8601Date(System.currentTimeMillis()),
                "transactions" to transactions,
                "wallets" to wallets,
                "categories" to categories,
                "assets" to assets,
                "marketLists" to marketLists.map { l ->
                    mapOf(
                        "title" to l.title,
                        "createdAt" to getISO8601Date(l.createdAt),
                        "items" to marketItems.filter { it.listId == l.id }
                    )
                },
                "comparatorLists" to comparatorLists.map { l ->
                    mapOf(
                        "title" to l.title,
                        "createdAt" to getISO8601Date(l.createdAt),
                        "items" to comparatorItems.filter { it.listId == l.id }
                    )
                }
            )

            val jsonString = gson.toJson(data)
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "ms_finance_backup_$dateStr.json"
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val file = File(dir, fileName)
            file.writeText(jsonString)
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportToCsv(): String? = withContext(Dispatchers.IO) {
        try {
            val transactions = storage.readList("transactions", object : TypeToken<List<TransactionEntity>>() {})
            val assets = storage.readList("assets", object : TypeToken<List<AssetEntity>>() {})
            val sb = StringBuilder()

            sb.appendLine("--- TRANSACTIONS ---")
            sb.appendLine("ID,Amount,Type,Category,Date,WalletID,Note,IsDeleted")

            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)
            for (t in transactions) {
                if (t.isDeleted) continue
                val dateStr = sdf.format(Date(t.date))
                val escapedNote = t.note.replace("\"", "\"\"")
                sb.appendLine("\"${t.id}\",${t.amount},\"${t.type.name}\",\"${t.category}\",\"$dateStr\",\"${t.walletId}\",\"$escapedNote\",\"${t.isDeleted}\"")
            }

            if (assets.isNotEmpty()) {
                sb.appendLine()
                sb.appendLine("--- ASSETS ---")
                sb.appendLine("ID,Name,Amount,LastModified")
                for (a in assets) {
                    val modStr = sdf.format(Date(a.lastModified))
                    val escapedName = a.name.replace("\"", "\"\"")
                    sb.appendLine("\"${a.id}\",\"$escapedName\",${a.amount},\"$modStr\"")
                }
            }

            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "ms_finance_transactions_$dateStr.csv"
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val file = File(dir, fileName)
            file.writeText(sb.toString())
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportShoppingToJson(): String? = withContext(Dispatchers.IO) {
        try {
            val marketLists = storage.readList("market_lists", object : TypeToken<List<MarketListEntity>>() {})
            val marketItems = storage.readList("market_items", object : TypeToken<List<MarketItemEntity>>() {})
            val data = mapOf(
                "marketLists" to marketLists.map { l ->
                    mapOf(
                        "title" to l.title,
                        "createdAt" to getISO8601Date(l.createdAt),
                        "items" to marketItems.filter { it.listId == l.id }
                    )
                }
            )
            val jsonString = gson.toJson(data)
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir, "ms_finance_shopping_$dateStr.json")
            file.writeText(jsonString)
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun importShoppingFromJson(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().use { r -> r.readText() } } ?: return@withContext false
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java) ?: return@withContext false
            if (jsonObject.has("marketLists")) {
                val rawList = jsonObject.getAsJsonArray("marketLists")
                val parsedLists = mutableListOf<MarketListEntity>()
                val parsedItems = mutableListOf<MarketItemEntity>()
                for (element in rawList) {
                    val obj = element.asJsonObject
                    val title = obj.get("title")?.asString ?: "Shopping List"
                    val listId = UUID.randomUUID().toString()
                    parsedLists.add(MarketListEntity(id = listId, title = title, createdAt = System.currentTimeMillis()))
                    if (obj.has("items")) {
                        for (itemElem in obj.getAsJsonArray("items")) {
                            val itemObj = itemElem.asJsonObject
                            parsedItems.add(
                                MarketItemEntity(
                                    id = UUID.randomUUID().toString(),
                                    listId = listId,
                                    name = itemObj.get("name")?.asString ?: "",
                                    quantity = itemObj.get("quantity")?.asDouble ?: 1.0,
                                    unit = itemObj.get("unit")?.asString ?: "",
                                    unitPrice = itemObj.get("unitPrice")?.asDouble ?: 0.0,
                                    isBought = itemObj.get("isBought")?.asBoolean ?: false
                                )
                            )
                        }
                    }
                }
                storage.writeList("market_lists", parsedLists)
                storage.writeList("market_items", parsedItems)
                true
            } else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun exportComparatorToJson(): String? = withContext(Dispatchers.IO) {
        try {
            val comparatorLists = storage.readList("comparator_lists", object : TypeToken<List<ComparatorListEntity>>() {})
            val comparatorItems = storage.readList("comparator_items", object : TypeToken<List<ComparatorItemEntity>>() {})
            val data = mapOf(
                "comparatorLists" to comparatorLists.map { l ->
                    mapOf(
                        "title" to l.title,
                        "createdAt" to getISO8601Date(l.createdAt),
                        "items" to comparatorItems.filter { it.listId == l.id }
                    )
                }
            )
            val jsonString = gson.toJson(data)
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir, "ms_finance_comparator_$dateStr.json")
            file.writeText(jsonString)
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun importComparatorFromJson(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().use { r -> r.readText() } } ?: return@withContext false
            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java) ?: return@withContext false
            if (jsonObject.has("comparatorLists")) {
                val rawList = jsonObject.getAsJsonArray("comparatorLists")
                val parsedLists = mutableListOf<ComparatorListEntity>()
                val parsedItems = mutableListOf<ComparatorItemEntity>()
                for (element in rawList) {
                    val obj = element.asJsonObject
                    val title = obj.get("title")?.asString ?: "Comparator List"
                    val listId = UUID.randomUUID().toString()
                    parsedLists.add(ComparatorListEntity(id = listId, title = title, createdAt = System.currentTimeMillis()))
                    if (obj.has("items")) {
                        for (itemElem in obj.getAsJsonArray("items")) {
                            val itemObj = itemElem.asJsonObject
                            parsedItems.add(
                                ComparatorItemEntity(
                                    id = UUID.randomUUID().toString(),
                                    listId = listId,
                                    name = itemObj.get("name")?.asString ?: "",
                                    quantity = itemObj.get("quantity")?.asDouble ?: 0.0,
                                    unit = itemObj.get("unit")?.asString ?: "",
                                    totalPrice = itemObj.get("totalPrice")?.asDouble ?: 0.0
                                )
                            )
                        }
                    }
                }
                storage.writeList("comparator_lists", parsedLists)
                storage.writeList("comparator_items", parsedItems)
                true
            } else false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun analyzeBackupFile(uri: android.net.Uri): BackupSummary? = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().use { it.readText() }
            } ?: return@withContext null

            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java) ?: return@withContext null

            val version = if (jsonObject.has("version")) jsonObject.get("version").asInt else 1
            val txs = if (jsonObject.has("transactions")) jsonObject.getAsJsonArray("transactions") else null
            val wallets = if (jsonObject.has("wallets")) jsonObject.getAsJsonArray("wallets") else null
            val categories = if (jsonObject.has("categories")) jsonObject.getAsJsonArray("categories") else null
            val assets = if (jsonObject.has("assets")) jsonObject.getAsJsonArray("assets") else null
            val marketLists = if (jsonObject.has("marketLists")) jsonObject.getAsJsonArray("marketLists") else null
            val comparatorLists = if (jsonObject.has("comparatorLists")) jsonObject.getAsJsonArray("comparatorLists") else null

            val backupDateStr = if (jsonObject.has("backupDate")) jsonObject.get("backupDate").asString else null
            val backupDate = backupDateStr?.let { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US).parse(it) }

            var activeCount = 0
            var trashedCount = 0
            var latestDate: Date? = null
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)

            txs?.forEach { elem ->
                val obj = elem.asJsonObject
                val isDel = obj.has("isDeleted") && obj.get("isDeleted").asBoolean
                if (isDel) trashedCount++ else activeCount++
                if (obj.has("date")) {
                    val dateStr = obj.get("date").asString
                    val d = try { sdf.parse(dateStr) } catch (_: Exception) { null }
                    if (d != null && (latestDate == null || d.after(latestDate))) {
                        latestDate = d
                    }
                }
            }

            BackupSummary(
                transactionCount = activeCount,
                trashedCount = trashedCount,
                walletCount = wallets?.size() ?: 0,
                categoryCount = categories?.size() ?: 0,
                assetCount = assets?.size() ?: 0,
                marketListCount = marketLists?.size() ?: 0,
                comparatorListCount = comparatorLists?.size() ?: 0,
                latestTransactionDate = latestDate,
                backupDate = backupDate,
                version = version
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun importFromJson(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().use { it.readText() }
            } ?: return@withContext false

            val jsonObject = gson.fromJson(jsonString, JsonObject::class.java) ?: return@withContext false

            if (jsonObject.has("transactions")) {
                val listType = object : TypeToken<List<TransactionEntity>>() {}.type
                val list: List<TransactionEntity> = gson.fromJson(jsonObject.get("transactions"), listType)
                storage.writeList("transactions", list)
            }

            if (jsonObject.has("wallets")) {
                val listType = object : TypeToken<List<WalletEntity>>() {}.type
                val list: List<WalletEntity> = gson.fromJson(jsonObject.get("wallets"), listType)
                storage.writeList("wallets", list)
            }

            if (jsonObject.has("categories")) {
                val listType = object : TypeToken<List<CategoryEntity>>() {}.type
                val list: List<CategoryEntity> = gson.fromJson(jsonObject.get("categories"), listType)
                storage.writeList("categories", list)
            }

            if (jsonObject.has("assets")) {
                val listType = object : TypeToken<List<AssetEntity>>() {}.type
                val list: List<AssetEntity> = gson.fromJson(jsonObject.get("assets"), listType)
                storage.writeList("assets", list)
            }

            if (jsonObject.has("marketLists")) {
                val rawList = jsonObject.getAsJsonArray("marketLists")
                val parsedLists = mutableListOf<MarketListEntity>()
                val parsedItems = mutableListOf<MarketItemEntity>()
                for (element in rawList) {
                    val obj = element.asJsonObject
                    val title = obj.get("title")?.asString ?: "Untitled Market List"
                    val listId = UUID.randomUUID().toString()
                    val listEntity = MarketListEntity(id = listId, title = title, createdAt = System.currentTimeMillis())
                    parsedLists.add(listEntity)

                    if (obj.has("items")) {
                        val itemsArray = obj.getAsJsonArray("items")
                        for (itemElem in itemsArray) {
                            val itemObj = itemElem.asJsonObject
                            val name = itemObj.get("name")?.asString ?: ""
                            val quantity = itemObj.get("quantity")?.asDouble ?: 1.0
                            val unit = itemObj.get("unit")?.asString ?: ""
                            val unitPrice = itemObj.get("unitPrice")?.asDouble ?: 0.0
                            val isBought = itemObj.get("isBought")?.asBoolean ?: false
                            val itemEntity = MarketItemEntity(
                                id = UUID.randomUUID().toString(),
                                listId = listId,
                                name = name,
                                quantity = quantity,
                                unit = unit,
                                unitPrice = unitPrice,
                                isBought = isBought
                            )
                            parsedItems.add(itemEntity)
                        }
                    }
                }
                storage.writeList("market_lists", parsedLists)
                storage.writeList("market_items", parsedItems)
            }

            if (jsonObject.has("comparatorLists")) {
                val rawList = jsonObject.getAsJsonArray("comparatorLists")
                val parsedLists = mutableListOf<ComparatorListEntity>()
                val parsedItems = mutableListOf<ComparatorItemEntity>()
                for (element in rawList) {
                    val obj = element.asJsonObject
                    val title = obj.get("title")?.asString ?: "Untitled Comparator List"
                    val listId = UUID.randomUUID().toString()
                    val listEntity = ComparatorListEntity(id = listId, title = title, createdAt = System.currentTimeMillis())
                    parsedLists.add(listEntity)

                    if (obj.has("items")) {
                        val itemsArray = obj.getAsJsonArray("items")
                        for (itemElem in itemsArray) {
                            val itemObj = itemElem.asJsonObject
                            val name = itemObj.get("name")?.asString ?: ""
                            val quantity = itemObj.get("quantity")?.asDouble ?: 0.0
                            val unit = itemObj.get("unit")?.asString ?: ""
                            val totalPrice = itemObj.get("totalPrice")?.asDouble ?: 0.0
                            val itemEntity = ComparatorItemEntity(
                                id = UUID.randomUUID().toString(),
                                listId = listId,
                                name = name,
                                quantity = quantity,
                                unit = unit,
                                totalPrice = totalPrice
                            )
                            parsedItems.add(itemEntity)
                        }
                    }
                }
                storage.writeList("comparator_lists", parsedLists)
                storage.writeList("comparator_items", parsedItems)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun importFromCsv(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val lines = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().use { it.readLines() }
            } ?: return@withContext false

            val existingTransactions = storage.readList("transactions", object : TypeToken<List<TransactionEntity>>() {}).toMutableList()
            val existingIds = existingTransactions.map { it.id }.toSet()

            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)
            var parsingTransactions = false

            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("--- TRANSACTIONS ---")) {
                    parsingTransactions = true
                    continue
                } else if (trimmed.startsWith("--- ASSETS ---")) {
                    parsingTransactions = false
                    continue
                }
                if (trimmed.startsWith("ID,") || trimmed.isEmpty()) continue

                if (parsingTransactions) {
                    val parts = parseCsvLine(trimmed)
                    if (parts.size >= 8) {
                        try {
                            val id = parts[0].trim('"')
                            val amount = parts[1].toDoubleOrNull() ?: continue
                            val typeStr = parts[2].trim('"')
                            val type = try { TransactionType.valueOf(typeStr) } catch (_: Exception) { TransactionType.EXPENSE }
                            val category = parts[3].trim('"')
                            val dateStr = parts[4].trim('"')
                            val date = try { sdf.parse(dateStr)?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
                            val walletId = parts[5].trim('"')
                            val note = parts[6].trim('"').replace("\"\"", "\"")
                            val isDeleted = parts[7].trim('"').toBoolean()

                            if (!existingIds.contains(id)) {
                                val tx = TransactionEntity(
                                    id = id.ifEmpty { UUID.randomUUID().toString() },
                                    amount = amount,
                                    category = category,
                                    date = date,
                                    note = note,
                                    type = type,
                                    walletId = walletId.ifEmpty { "cash" },
                                    isDeleted = isDeleted
                                )
                                existingTransactions.add(tx)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }

            storage.writeList("transactions", existingTransactions)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun exportAssetsToCsv(): String? = withContext(Dispatchers.IO) {
        try {
            val assets = storage.readList("assets", object : TypeToken<List<AssetEntity>>() {})
            val sb = StringBuilder()
            sb.appendLine("--- ASSETS ---")
            sb.appendLine("ID,Name,Amount,LastModified")
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)
            for (a in assets) {
                val modStr = sdf.format(Date(a.lastModified))
                val escapedName = a.name.replace("\"", "\"\"")
                sb.appendLine("\"${a.id}\",\"$escapedName\",${a.amount},\"$modStr\"")
            }
            val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir, "ms_finance_assets_$dateStr.csv")
            file.writeText(sb.toString())
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun importAssetsFromCsv(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val lines = context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().use { r -> r.readLines() } } ?: return@withContext false
            val existing = storage.readList("assets", object : TypeToken<List<AssetEntity>>() {}).toMutableList()
            val existingIds = existing.map { it.id }.toSet()
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)

            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("---") || trimmed.startsWith("ID,") || trimmed.isEmpty()) continue
                val parts = parseCsvLine(trimmed)
                if (parts.size >= 4) {
                    val id = parts[0].trim('"')
                    val name = parts[1].trim('"').replace("\"\"", "\"")
                    val amount = parts[2].toDoubleOrNull() ?: continue
                    val dateStr = parts[3].trim('"')
                    val lastModified = try { sdf.parse(dateStr)?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }

                    if (!existingIds.contains(id)) {
                        existing.add(AssetEntity(id = id.ifEmpty { UUID.randomUUID().toString() }, name = name, amount = amount, lastModified = lastModified))
                    }
                }
            }
            storage.writeList("assets", existing)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var inQuotes = false
        val sb = StringBuilder()
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    inQuotes = !inQuotes
                    sb.append(c)
                }
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.clear()
                }
                else -> {
                    sb.append(c)
                }
            }
            i++
        }
        result.add(sb.toString())
        return result
    }
}
