package com.abkanov.quotes.ui.quotes

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class QuoteFormatterTest {

    private fun d(value: String) = BigDecimal(value)
    private val s = ' '

    @Test
    fun `rounds price to min step`() {
        assertEquals("287.19", QuoteFormatter.price(d("287.1934"), d("0.01")))
        assertEquals("0.210${s}76", QuoteFormatter.price(d("0.210761"), d("0.00002")))
        assertEquals("1.513${s}0", QuoteFormatter.price(d("1.51298"), d("0.0005")))
        assertEquals("105.5", QuoteFormatter.price(d("105.44"), d("0.5")))
        assertEquals("1${s}245", QuoteFormatter.price(d("1247"), d("5")))
        assertEquals("1${s}250", QuoteFormatter.price(d("1248"), d("5")))
    }

    @Test
    fun `groups integer part`() {
        assertEquals("7${s}082.30", QuoteFormatter.price(d("7082.3"), d("0.01")))
        assertEquals("201.73", QuoteFormatter.price(d("201.73"), d("0.01")))
    }

    @Test
    fun `falls back to two decimals without min step`() {
        assertEquals("12.35", QuoteFormatter.price(d("12.345"), null))
        assertEquals("12.35", QuoteFormatter.price(d("12.345"), d("0")))
    }

    @Test
    fun `signed change`() {
        assertEquals("+0.006${s}88", QuoteFormatter.signedPrice(d("0.00688"), d("0.00002")))
        assertEquals("-0.000${s}5", QuoteFormatter.signedPrice(d("-0.0005"), d("0.0005")))
        assertEquals("0.00", QuoteFormatter.signedPrice(d("0.001"), d("0.01")))
    }

    @Test
    fun `percent`() {
        assertEquals("+3.37%", QuoteFormatter.percent(d("3.37")))
        assertEquals("-0.22%", QuoteFormatter.percent(d("-0.22")))
        assertEquals("0.00%", QuoteFormatter.percent(d("0")))
        assertEquals("+0.10%", QuoteFormatter.percent(d("0.1")))
    }
}
