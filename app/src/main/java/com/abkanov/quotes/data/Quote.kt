package com.abkanov.quotes.data

import java.math.BigDecimal

/**
 * Current state of a security. Tradernet sends a full snapshot on subscribe and
 * partial deltas afterwards, so every field except the ticker can be missing.
 */
data class Quote(
    val ticker: String,
    val name: String? = null,
    /** Exchange of the last trade (`ltr`). */
    val exchange: String? = null,
    /** Last trade price (`ltp`). */
    val lastPrice: BigDecimal? = null,
    /** Change of the last trade price vs previous close, in points (`chg`). */
    val change: BigDecimal? = null,
    /** Change vs previous close, in percent (`pcp`). */
    val changePercent: BigDecimal? = null,
    /** Minimal price step (`min_step`). */
    val minStep: BigDecimal? = null,
) {
    fun merge(update: QuoteUpdate): Quote = copy(
        name = update.name ?: name,
        exchange = update.exchange ?: exchange,
        lastPrice = update.lastPrice ?: lastPrice,
        change = update.change ?: change,
        changePercent = update.changePercent ?: changePercent,
        minStep = update.minStep ?: minStep,
    )
}

/** One `q` message from the socket. `null` means "the field did not change". */
data class QuoteUpdate(
    val ticker: String,
    val name: String? = null,
    val exchange: String? = null,
    val lastPrice: BigDecimal? = null,
    val change: BigDecimal? = null,
    val changePercent: BigDecimal? = null,
    val minStep: BigDecimal? = null,
)
