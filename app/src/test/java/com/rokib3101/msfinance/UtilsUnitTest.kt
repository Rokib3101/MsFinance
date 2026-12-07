package com.rokib3101.msfinance

import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.core.utils.MathEvaluator
import org.junit.Assert.assertEquals
import org.junit.Test

class UtilsUnitTest {

    @Test
    fun testBanglaUtilsConversion() {
        assertEquals("১,০০,০০০", BanglaUtils.toBangla(100000))
        assertEquals("500.0", BanglaUtils.toEnglish("৫০0.০"))
        assertEquals(500.0, BanglaUtils.parseDouble("৫০0.০"), 0.001)
    }

    @Test
    fun testMathEvaluator() {
        assertEquals(150.0, MathEvaluator.evaluate("100+50") ?: 0.0, 0.001)
        assertEquals(800.0, MathEvaluator.evaluate("1000-200") ?: 0.0, 0.001)
        assertEquals(1500.0, MathEvaluator.evaluate("+500", baseValue = 1000.0) ?: 0.0, 0.001)
        assertEquals(30.0, MathEvaluator.evaluate("১০+২০") ?: 0.0, 0.001)
    }
}
