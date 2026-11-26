package com.abkanov.quotes.ui.quotes

import androidx.compose.runtime.Immutable
import com.abkanov.quotes.data.ConnectionState
import com.abkanov.quotes.data.Quote
import com.abkanov.quotes.data.logoUrl

enum class QuoteList { Default, TopRussia }

enum class Trend { Up, Down, Flat }

@Immutable
data class QuoteRowUi(
    val ticker: String,
    val logoUrl: String,
    /** `MCX | Сбербанк России ПАО ао` */
    val subtitle: String,
    /** `+3.37%` */
    val percent: String,
    val trend: Trend,
    /** `237.49 ( +7.31 )` */
    val price: String,
    val flash: Flash?,
)

@Immutable
sealed interface QuotesContent {
    data object Loading : QuotesContent
    data object Error : QuotesContent
    data class Rows(val rows: List<QuoteRowUi>) : QuotesContent
}

@Immutable
data class QuotesUiState(
    val list: QuoteList = QuoteList.Default,
    val content: QuotesContent = QuotesContent.Loading,
    val connection: ConnectionState = ConnectionState.Connecting,
)

private const val PLACEHOLDER = "—"

fun Quote.toRowUi(flash: Flash?): QuoteRowUi {
    val percentValue = changePercent
    val trend = when (percentValue?.signum()) {
        1 -> Trend.Up
        -1 -> Trend.Down
        else -> Trend.Flat
    }
    val price = lastPrice?.let { last ->
        val priceText = QuoteFormatter.price(last, minStep)
        val changeText = change?.let { QuoteFormatter.signedPrice(it, minStep) }
        if (changeText == null) priceText else "$priceText ( $changeText )"
    } ?: PLACEHOLDER

    return QuoteRowUi(
        ticker = ticker,
        logoUrl = logoUrl(ticker),
        subtitle = listOfNotNull(exchange, name).joinToString(" | "),
        percent = percentValue?.let(QuoteFormatter::percent) ?: PLACEHOLDER,
        trend = trend,
        price = price,
        flash = flash,
    )
}
