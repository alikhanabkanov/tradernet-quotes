package com.abkanov.quotes.data

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import javax.inject.Inject
import kotlin.math.min

enum class ConnectionState { Connecting, Connected }

data class QuotesSnapshot(
    val quotes: List<Quote>,
    val connection: ConnectionState,
)

/**
 * Keeps the latest merged state of every subscribed ticker and reconnects
 * with exponential backoff when the socket drops. Quotes received before the
 * drop stay on screen while reconnecting.
 */
class QuotesRepository @Inject constructor(
    private val source: QuotesSource,
) {

    fun observe(tickers: List<String>): Flow<QuotesSnapshot> = flow {
        val quotes = LinkedHashMap<String, Quote>()
        tickers.forEach { quotes[it] = Quote(it) }
        var connection = ConnectionState.Connecting
        var attempt = 0
        emit(QuotesSnapshot(quotes.values.toList(), connection))

        while (currentCoroutineContext().isActive) {
            source.connect(tickers)
                .catch { /* connection failed or dropped: reconnect below */ }
                .collect { event ->
                    when (event) {
                        SocketEvent.Connected -> {
                            connection = ConnectionState.Connected
                            attempt = 0
                        }
                        is SocketEvent.Update -> {
                            val current = quotes[event.update.ticker] ?: return@collect
                            quotes[event.update.ticker] = current.merge(event.update)
                        }
                    }
                    emit(QuotesSnapshot(quotes.values.toList(), connection))
                }

            if (connection != ConnectionState.Connecting) {
                connection = ConnectionState.Connecting
                emit(QuotesSnapshot(quotes.values.toList(), connection))
            }
            delay(backoffMillis(attempt++))
        }
    }

    internal companion object {
        private const val BASE_DELAY_MS = 1_000L
        private const val MAX_DELAY_MS = 30_000L

        fun backoffMillis(attempt: Int): Long =
            min(MAX_DELAY_MS, BASE_DELAY_MS shl min(attempt, 5))
    }
}
