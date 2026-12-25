package com.arboy.bakul

import com.arboy.bakul.util.FinanceUtil
import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceUtilTest {

    @Test
    fun formatsRupiahWithIndonesianSeparators() {
        assertEquals("Rp 0", FinanceUtil.formatRupiah(0))
        assertEquals("Rp 4.275.000", FinanceUtil.formatRupiah(4_275_000))
        assertEquals("-Rp 25.000", FinanceUtil.formatRupiah(-25_000))
    }

    @Test
    fun handlesAmountsAboveIntRange() {
        assertEquals("Rp 5.000.000.000", FinanceUtil.formatRupiah("5000000000"))
    }

    @Test
    fun parsesAmountsWithSeparatorsAndSign() {
        assertEquals(1_500_000L, FinanceUtil.parseAmount("1.500.000"))
        assertEquals(-2_000L, FinanceUtil.parseAmount("-2000"))
        assertEquals(0L, FinanceUtil.parseAmount(""))
        assertEquals(0L, FinanceUtil.parseAmount(null))
    }

    @Test
    fun incomeAddsAndExpenseSubtracts() {
        assertEquals(10_000L, FinanceUtil.balanceEffect("Uang Masuk", "10000"))
        assertEquals(-10_000L, FinanceUtil.balanceEffect("Uang Keluar", "10000"))
    }

    @Test
    fun englishChangesSeparatorsButKeepsRupiah() {
        FinanceUtil.useLanguage(FinanceUtil.ENGLISH)
        try {
            assertEquals("Rp 4,275,000", FinanceUtil.formatRupiah(4_275_000))
            assertEquals(1_500_000L, FinanceUtil.parseAmount("1,500,000"))
        } finally {
            FinanceUtil.useLanguage(FinanceUtil.INDONESIAN)
        }
    }
}
