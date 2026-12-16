package com.rokib3101.msfinance

import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.core.security.PinHasher
import com.rokib3101.msfinance.data.backup.Csv
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import com.rokib3101.msfinance.data.repo.Ledger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionParserTest {
    private fun eval(s: String, base: Double? = null) = ExpressionParser.evaluate(s, base)

    @Test fun precedence() = assertEquals(14.0, eval("2+3*4")!!, 0.0)
    @Test fun parentheses() = assertEquals(20.0, eval("(2+3)*4")!!, 0.0)
    @Test fun unaryMinus() = assertEquals(-3.0, eval("-5+2")!!, 0.0)
    @Test fun symbols() = assertEquals(5.0, eval("10÷2×1−0")!!, 0.0)
    @Test fun decimals() = assertEquals(2.75, eval("1.5+1.25")!!, 0.0)
    @Test fun banglaDigitsAndCommas() = assertEquals(1500.0, eval("১,০০০+৫০০")!!, 0.0)
    @Test fun blankIsZero() = assertEquals(0.0, eval("  ")!!, 0.0)
    @Test fun divisionByZeroIsInvalid() = assertNull(eval("5/0"))
    @Test fun garbageIsInvalid() { assertNull(eval("2++")); assertNull(eval("abc")); assertNull(eval("(2+3")); assertNull(eval("1.2.3")) }
    @Test fun relativeToBase() { assertEquals(1500.0, eval("+500", 1000.0)!!, 0.0); assertEquals(800.0, eval("-200", 1000.0)!!, 0.0) }
    @Test fun absoluteIgnoresBase() = assertEquals(300.0, eval("300", 1000.0)!!, 0.0)
    @Test fun negativeBase() = assertEquals(-600.0, eval("-100", -500.0)!!, 0.0)
    @Test fun isExpression() {
        assertFalse(ExpressionParser.isExpression("-5"))
        assertFalse(ExpressionParser.isExpression("120"))
        assertTrue(ExpressionParser.isExpression("120+5"))
        assertTrue(ExpressionParser.isExpression("(5)"))
    }
}

class FormatTest {
    @Test fun indianGrouping() {
        assertEquals("1,234", Bangla.groupIndian("1234"))
        assertEquals("12,34,567", Bangla.groupIndian("1234567"))
        assertEquals("-1,00,000.5", Bangla.groupIndian("-100000.5"))
        assertEquals("999", Bangla.groupIndian("999"))
    }
    @Test fun banglaDigits() {
        assertEquals("১২৩", Bangla.digits("123"))
        assertEquals("123", Bangla.toAscii("১২৩"))
    }
    @Test fun moneyPlain() {
        assertEquals("100", Money.plain(100.0))
        assertEquals("12.5", Money.plain(12.5))
        assertEquals("0.33", Money.plain(1.0 / 3))
        assertEquals("0", Money.plain(-0.001))
    }
    @Test fun moneyFormat() {
        assertEquals("৳ ১,২৩,৪৫৬", Money.format(123456.0))
        assertEquals("-৳ ৫০০", Money.format(-500.0))
        assertEquals("৳ ০", Money.format(-0.001))
    }
}

class LedgerTest {
    private val wallets = listOf(Wallet("a", "A", 100.0), Wallet("b", "B", 50.0))
    private fun bal(w: List<Wallet>, id: String) = w.first { it.id == id }.balance

    @Test fun income() = assertEquals(150.0, bal(Ledger.apply(wallets, Transaction(amount = 50.0, type = TransactionType.INCOME, walletId = "a")), "a"), 0.0)
    @Test fun expense() = assertEquals(70.0, bal(Ledger.apply(wallets, Transaction(amount = 30.0, type = TransactionType.EXPENSE, walletId = "a")), "a"), 0.0)
    @Test fun transfer() {
        val r = Ledger.apply(wallets, Transaction(amount = 40.0, type = TransactionType.TRANSFER, walletId = "a", toWalletId = "b"))
        assertEquals(60.0, bal(r, "a"), 0.0); assertEquals(90.0, bal(r, "b"), 0.0)
    }
    @Test fun reverseRestores() {
        val tx = Transaction(amount = 40.0, type = TransactionType.TRANSFER, walletId = "a", toWalletId = "b")
        assertEquals(wallets, Ledger.apply(Ledger.apply(wallets, tx), tx, reverse = true))
    }
    @Test fun deletedHasNoEffect() =
        assertEquals(wallets, Ledger.apply(wallets, Transaction(amount = 10.0, walletId = "a", isDeleted = true)))
    @Test fun monthTotals() {
        val cal = java.util.Calendar.getInstance().apply { clear(); set(2026, 2, 15) }
        val txs = listOf(
            Transaction(amount = 10.0, type = TransactionType.EXPENSE, date = cal.timeInMillis, category = "Food"),
            Transaction(amount = 5.0, type = TransactionType.EXPENSE, date = cal.timeInMillis, category = "Food"),
            Transaction(amount = 99.0, type = TransactionType.INCOME, date = cal.timeInMillis)
        )
        assertEquals(15.0, Ledger.total(txs, TransactionType.EXPENSE, 3, 2026), 0.0)
        assertEquals(0.0, Ledger.total(txs, TransactionType.EXPENSE, 4, 2026), 0.0)
        assertEquals(mapOf("Food" to 15.0), Ledger.expenseByCategory(txs, 3, 2026))
    }
}

class CsvTest {
    @Test fun roundTrip() {
        val line = Csv.row("id1", 12.5, "EXPENSE", "Food, drinks", "say \"hi\"\nnext", true, null)
        val rows = Csv.parse(line + "\n")
        assertEquals(1, rows.size)
        assertEquals(listOf("id1", "12.5", "EXPENSE", "Food, drinks", "say \"hi\"\nnext", "true", ""), rows[0])
    }
    @Test fun crlfAndBom() = assertEquals(listOf(listOf("a", "b"), listOf("c", "d")), Csv.parse("\uFEFFa,b\r\nc,d"))
}

class PinHasherTest {
    @Test fun verifiesCorrectPinOnly() {
        val salt = PinHasher.newSalt()
        val hash = PinHasher.hash("1234", salt)
        assertTrue(PinHasher.matches("1234", salt, hash))
        assertFalse(PinHasher.matches("1235", salt, hash))
        assertFalse(hash.contains("1234"))
    }
    @Test fun saltsDiffer() = assertFalse(PinHasher.newSalt() == PinHasher.newSalt())
    @Test fun validation() {
        assertTrue(PinHasher.isValidPin("0042")); assertFalse(PinHasher.isValidPin("123")); assertFalse(PinHasher.isValidPin("12a4"))
    }
}
