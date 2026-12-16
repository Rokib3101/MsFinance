package com.rokib3101.msfinance.data.backup

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.rokib3101.msfinance.data.model.Asset
import com.rokib3101.msfinance.data.model.Category
import com.rokib3101.msfinance.data.model.ComparatorItem
import com.rokib3101.msfinance.data.model.ComparatorList
import com.rokib3101.msfinance.data.model.MarketItem
import com.rokib3101.msfinance.data.model.MarketList
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import com.rokib3101.msfinance.data.model.newId
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MarketBundle(val list: MarketList, val items: List<MarketItem>)
data class ComparatorBundle(val list: ComparatorList, val items: List<ComparatorItem>)

/** Everything a backup can hold. A null section was not present in the file. */
data class BackupData(
    val transactions: List<Transaction>? = null,
    val wallets: List<Wallet>? = null,
    val categories: List<Category>? = null,
    val assets: List<Asset>? = null,
    val marketLists: List<MarketBundle>? = null,
    val comparatorLists: List<ComparatorBundle>? = null,
    val version: Int = 1,
    val backupDate: Long? = null
)

data class BackupSummary(
    val version: Int,
    val backupDate: Long?,
    val transactionCount: Int,
    val trashedCount: Int,
    val walletCount: Int,
    val categoryCount: Int,
    val assetCount: Int,
    val marketListCount: Int,
    val comparatorListCount: Int,
    val latestTransactionDate: Long?
)

/**
 * Reads and writes the JSON backup format. Output is compatible with earlier app versions
 * (format version 4), and parsing accepts older files, numeric or ISO-8601 dates, and missing fields.
 */
object BackupCodec {
    const val FORMAT_VERSION = 4
    private const val ISO = "yyyy-MM-dd'T'HH:mm:ss.SSS"

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    private fun iso(millis: Long): String = SimpleDateFormat(ISO, Locale.US).format(Date(millis))

    // ---- Encoding -------------------------------------------------------------------------

    fun encodeFull(
        transactions: List<Transaction>,
        wallets: List<Wallet>,
        categories: List<Category>,
        assets: List<Asset>,
        marketLists: List<MarketList>,
        marketItems: List<MarketItem>,
        comparatorLists: List<ComparatorList>,
        comparatorItems: List<ComparatorItem>,
        now: Long = System.currentTimeMillis()
    ): String {
        val root = JsonObject()
        root.addProperty("version", FORMAT_VERSION)
        root.addProperty("backupDate", iso(now))
        root.add("transactions", gson.toJsonTree(transactions))
        root.add("wallets", gson.toJsonTree(wallets))
        root.add("categories", gson.toJsonTree(categories))
        root.add("assets", gson.toJsonTree(assets))
        root.add("marketLists", marketArray(marketLists, marketItems))
        root.add("comparatorLists", comparatorArray(comparatorLists, comparatorItems))
        return gson.toJson(root)
    }

    fun encodeShopping(lists: List<MarketList>, items: List<MarketItem>): String {
        val root = JsonObject()
        root.add("marketLists", marketArray(lists, items))
        return gson.toJson(root)
    }

    fun encodeComparator(lists: List<ComparatorList>, items: List<ComparatorItem>): String {
        val root = JsonObject()
        root.add("comparatorLists", comparatorArray(lists, items))
        return gson.toJson(root)
    }

    private fun marketArray(lists: List<MarketList>, items: List<MarketItem>): JsonArray {
        val arr = JsonArray()
        for (l in lists) {
            val o = JsonObject()
            o.addProperty("title", l.title)
            o.addProperty("createdAt", iso(l.createdAt))
            o.add("items", gson.toJsonTree(items.filter { it.listId == l.id }))
            arr.add(o)
        }
        return arr
    }

    private fun comparatorArray(lists: List<ComparatorList>, items: List<ComparatorItem>): JsonArray {
        val arr = JsonArray()
        for (l in lists) {
            val o = JsonObject()
            o.addProperty("title", l.title)
            o.addProperty("createdAt", iso(l.createdAt))
            o.add("items", gson.toJsonTree(items.filter { it.listId == l.id }))
            arr.add(o)
        }
        return arr
    }

    // ---- Decoding -------------------------------------------------------------------------

    /** Returns null if [json] is not a JSON object. */
    fun decode(json: String): BackupData? {
        val root = try {
            JsonParser.parseString(json)
        } catch (_: Exception) {
            return null
        }
        if (!root.isJsonObject) return null
        val o = root.asJsonObject
        return try {
            BackupData(
                transactions = o.array("transactions")?.mapObjects { transaction(it) },
                wallets = o.array("wallets")?.mapObjects { wallet(it) },
                categories = o.array("categories")?.mapObjects { category(it) },
                assets = o.array("assets")?.mapObjects { asset(it) },
                marketLists = o.array("marketLists")?.mapObjects { marketBundle(it) },
                comparatorLists = o.array("comparatorLists")?.mapObjects { comparatorBundle(it) },
                version = o.int("version") ?: 1,
                backupDate = o.get("backupDate")?.let(::parseDate)
            )
        } catch (_: Exception) {
            null
        }
    }

    fun summarize(data: BackupData): BackupSummary {
        val txs = data.transactions.orEmpty()
        return BackupSummary(
            version = data.version,
            backupDate = data.backupDate,
            transactionCount = txs.count { !it.isDeleted },
            trashedCount = txs.count { it.isDeleted },
            walletCount = data.wallets?.size ?: 0,
            categoryCount = data.categories?.size ?: 0,
            assetCount = data.assets?.size ?: 0,
            marketListCount = data.marketLists?.size ?: 0,
            comparatorListCount = data.comparatorLists?.size ?: 0,
            latestTransactionDate = txs.filter { !it.isDeleted }.maxOfOrNull { it.date }
        )
    }

    private fun transaction(o: JsonObject) = Transaction(
        id = o.string("id") ?: newId(),
        amount = o.double("amount") ?: 0.0,
        category = o.string("category").orEmpty(),
        date = o.get("date")?.let(::parseDate) ?: System.currentTimeMillis(),
        note = o.string("note").orEmpty(),
        type = o.string("type")?.let { runCatching { TransactionType.valueOf(it) }.getOrNull() } ?: TransactionType.EXPENSE,
        walletId = o.string("walletId").orEmpty(),
        toWalletId = o.string("toWalletId"),
        isDeleted = o.bool("isDeleted") ?: false,
        deletedAt = o.get("deletedAt")?.let(::parseDate)
    )

    private fun wallet(o: JsonObject) = Wallet(
        id = o.string("id") ?: newId(),
        name = o.string("name").orEmpty(),
        balance = o.double("balance") ?: 0.0,
        icon = o.string("icon") ?: "account_balance_wallet"
    )

    private fun category(o: JsonObject) = Category(
        id = o.string("id") ?: newId(),
        name = o.string("name").orEmpty(),
        type = o.string("type")?.let { runCatching { TransactionType.valueOf(it) }.getOrNull() } ?: TransactionType.EXPENSE
    )

    private fun asset(o: JsonObject) = Asset(
        id = o.string("id") ?: newId(),
        name = o.string("name").orEmpty(),
        amount = o.double("amount") ?: 0.0,
        lastModified = o.get("lastModified")?.let(::parseDate) ?: System.currentTimeMillis()
    )

    private fun marketBundle(o: JsonObject): MarketBundle {
        val list = MarketList(
            title = o.string("title") ?: "Shopping List",
            createdAt = o.get("createdAt")?.let(::parseDate) ?: System.currentTimeMillis()
        )
        val items = o.array("items").orEmptyObjects().map {
            MarketItem(
                listId = list.id,
                name = it.string("name").orEmpty(),
                quantity = it.double("quantity") ?: 1.0,
                unit = it.string("unit").orEmpty(),
                unitPrice = it.double("unitPrice") ?: 0.0,
                isBought = it.bool("isBought") ?: false,
                boughtPrice = it.double("boughtPrice") ?: 0.0
            )
        }
        return MarketBundle(list, items)
    }

    private fun comparatorBundle(o: JsonObject): ComparatorBundle {
        val list = ComparatorList(
            title = o.string("title") ?: "Comparison",
            createdAt = o.get("createdAt")?.let(::parseDate) ?: System.currentTimeMillis()
        )
        val items = o.array("items").orEmptyObjects().map {
            ComparatorItem(
                listId = list.id,
                name = it.string("name").orEmpty(),
                quantity = it.double("quantity") ?: 0.0,
                unit = it.string("unit").orEmpty(),
                totalPrice = it.double("totalPrice") ?: 0.0
            )
        }
        return ComparatorBundle(list, items)
    }

    // ---- JSON helpers ---------------------------------------------------------------------

    private fun JsonObject.array(name: String): JsonArray? =
        get(name)?.takeIf { it.isJsonArray }?.asJsonArray

    private fun JsonArray?.orEmptyObjects(): List<JsonObject> =
        this?.filter { it.isJsonObject }?.map { it.asJsonObject } ?: emptyList()

    private fun <T> JsonArray.mapObjects(block: (JsonObject) -> T): List<T> =
        filter { it.isJsonObject }.map { block(it.asJsonObject) }

    private fun JsonObject.string(name: String): String? =
        get(name)?.takeIf { it.isJsonPrimitive }?.asString

    private fun JsonObject.double(name: String): Double? =
        get(name)?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asDouble }.getOrNull() }

    private fun JsonObject.int(name: String): Int? =
        get(name)?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asInt }.getOrNull() }

    private fun JsonObject.bool(name: String): Boolean? =
        get(name)?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asBoolean }.getOrNull() }

    /** Accepts epoch milliseconds (number or numeric string) or "yyyy-MM-dd'T'HH:mm:ss[.SSS]". */
    fun parseDate(element: JsonElement): Long? {
        if (!element.isJsonPrimitive) return null
        val prim = element.asJsonPrimitive
        if (prim.isNumber) return prim.asLong
        return parseDate(prim.asString)
    }

    fun parseDate(text: String): Long? {
        val s = text.trim()
        if (s.isEmpty()) return null
        s.toLongOrNull()?.let { return it }
        for (pattern in listOf(ISO, "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd")) {
            try {
                return SimpleDateFormat(pattern, Locale.US).parse(s)?.time
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun formatDate(millis: Long): String = iso(millis)
}
