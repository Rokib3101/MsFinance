package com.rokib3101.msfinance

import com.rokib3101.msfinance.data.backup.BackupCodec
import com.rokib3101.msfinance.data.model.Asset
import com.rokib3101.msfinance.data.model.MarketItem
import com.rokib3101.msfinance.data.model.MarketList
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupCodecTest {
    @Test fun fullRoundTrip() {
        val list = MarketList(title = "Bazaar")
        val json = BackupCodec.encodeFull(
            transactions = listOf(Transaction(id = "t1", amount = 20.0, type = TransactionType.INCOME, walletId = "cash", date = 1_700_000_000_000)),
            wallets = listOf(Wallet("cash", "Cash", 20.0)),
            categories = emptyList(),
            assets = listOf(Asset(name = "Gold", amount = 5.0)),
            marketLists = listOf(list),
            marketItems = listOf(MarketItem(listId = list.id, name = "Rice", quantity = 2.0, unitPrice = 60.0, isBought = true, boughtPrice = 58.0)),
            comparatorLists = emptyList(),
            comparatorItems = emptyList()
        )
        val data = BackupCodec.decode(json)!!
        assertEquals(1_700_000_000_000, data.transactions!![0].date)
        assertEquals(20.0, data.wallets!![0].balance, 0.0)
        assertEquals("Gold", data.assets!![0].name)
        val item = data.marketLists!![0].items[0]
        assertEquals(58.0, item.boughtPrice, 0.0)
        assertEquals(true, item.isBought)
        assertEquals(BackupCodec.FORMAT_VERSION, data.version)
        val summary = BackupCodec.summarize(data)
        assertEquals(1_700_000_000_000, summary.latestTransactionDate)
    }

    @Test fun acceptsIsoDatesAndMissingFields() {
        val data = BackupCodec.decode("""{"transactions":[{"amount":5,"date":"2025-01-02T03:04:05.000","type":"INCOME"}]}""")!!
        val tx = data.transactions!![0]
        assertEquals(5.0, tx.amount, 0.0)
        assertEquals(TransactionType.INCOME, tx.type)
        assertNotNull(BackupCodec.parseDate("2025-01-02T03:04:05"))
        assertNull(data.wallets)
    }

    @Test fun rejectsGarbage() {
        assertNull(BackupCodec.decode("not json"))
        assertNull(BackupCodec.decode("[1,2]"))
    }
}
