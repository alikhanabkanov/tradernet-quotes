package com.abkanov.quotes.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class QuoteMessageParserTest {

    @Test
    fun `parses full snapshot`() {
        val frame = """["q",{"c":"SBER","ltr":"MCX","name":"Сбербанк России ПАО ао","name2":"Sberbank",""" +
            """"ltp":287.19,"chg":0.3,"pcp":0.1,"min_step":0.01,"init":1},"wstm=2026-11-23T08%3A12%3A00.612Z"]"""

        val update = QuoteMessageParser.parse(frame)

        assertEquals(
            QuoteUpdate(
                ticker = "SBER",
                name = "Сбербанк России ПАО ао",
                exchange = "MCX",
                lastPrice = BigDecimal("287.19"),
                change = BigDecimal("0.3"),
                changePercent = BigDecimal("0.1"),
                minStep = BigDecimal("0.01"),
            ),
            update,
        )
    }

    @Test
    fun `parses partial delta`() {
        val frame = """["q",{"c":"GAZP","ltp":105.44,"chg":-2.85,"pcp":-2.63,"init":0}]"""

        val update = QuoteMessageParser.parse(frame)

        assertEquals(
            QuoteUpdate(
                ticker = "GAZP",
                lastPrice = BigDecimal("105.44"),
                change = BigDecimal("-2.85"),
                changePercent = BigDecimal("-2.63"),
            ),
            update,
        )
    }

    @Test
    fun `falls back to english name and ignores blank values`() {
        val update = QuoteMessageParser.parse("""["q",{"c":"X","name":"","name2":"Foo","ltr":" "}]""")

        assertEquals("Foo", update?.name)
        assertNull(update?.exchange)
    }

    @Test
    fun `keeps decimal precision`() {
        val update = QuoteMessageParser.parse("""["q",{"c":"FEES","ltp":0.21076,"min_step":0.00002}]""")

        assertEquals(BigDecimal("0.21076"), update?.lastPrice)
        assertEquals(BigDecimal("0.00002"), update?.minStep)
    }

    @Test
    fun `ignores other events and garbage`() {
        assertNull(QuoteMessageParser.parse("""["userData",{"mode":"demo"}]"""))
        assertNull(QuoteMessageParser.parse("""["q",{"ltp":1}]"""))
        assertNull(QuoteMessageParser.parse("not json"))
        assertNull(QuoteMessageParser.parse("{}"))
    }
}
