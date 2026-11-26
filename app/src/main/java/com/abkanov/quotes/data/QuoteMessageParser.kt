package com.abkanov.quotes.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.math.BigDecimal

/**
 * Parses socket frames of the form `["q", { "c": "SBER", "ltp": 287.19, ... }, "wstm=..."]`.
 * Other events (`userData`, errors, etc.) are ignored.
 *
 * Numbers are read as [BigDecimal] from their textual representation so that prices
 * like 0.02088 are not distorted by floating point.
 */
object QuoteMessageParser {

    private const val QUOTE_EVENT = "q"

    fun parse(frame: String): QuoteUpdate? {
        val root = runCatching { Json.parseToJsonElement(frame) }.getOrNull() as? JsonArray ?: return null
        val event = (root.getOrNull(0) as? JsonPrimitive)?.contentOrNull
        if (event != QUOTE_EVENT) return null
        val body = root.getOrNull(1) as? JsonObject ?: return null
        val ticker = body.string("c") ?: return null

        return QuoteUpdate(
            ticker = ticker,
            name = body.string("name") ?: body.string("name2"),
            exchange = body.string("ltr"),
            lastPrice = body.decimal("ltp"),
            change = body.decimal("chg"),
            changePercent = body.decimal("pcp"),
            minStep = body.decimal("min_step"),
        )
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

    private fun JsonObject.decimal(key: String): BigDecimal? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toBigDecimalOrNull()
}
