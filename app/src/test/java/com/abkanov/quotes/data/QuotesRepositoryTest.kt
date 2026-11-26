package com.abkanov.quotes.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class QuotesRepositoryTest {

    @Test
    fun `merges deltas into snapshot and keeps ticker order`() = runTest {
        val source = QuotesSource {
            flow {
                emit(SocketEvent.Connected)
                emit(SocketEvent.Update(QuoteUpdate("B", name = "Bee", lastPrice = BigDecimal("10"))))
                emit(SocketEvent.Update(QuoteUpdate("A", lastPrice = BigDecimal("1"))))
                emit(SocketEvent.Update(QuoteUpdate("B", lastPrice = BigDecimal("11"))))
                emit(SocketEvent.Update(QuoteUpdate("UNKNOWN", lastPrice = BigDecimal("5"))))
            }
        }

        val last = QuotesRepository(source).observe(listOf("A", "B")).take(5).toList().last()

        assertEquals(ConnectionState.Connected, last.connection)
        assertEquals(
            listOf(Quote("A", lastPrice = BigDecimal("1")), Quote("B", name = "Bee", lastPrice = BigDecimal("11"))),
            last.quotes,
        )
    }

    @Test
    fun `reconnects with backoff and keeps received quotes`() = runTest {
        var connections = 0
        val source = QuotesSource {
            flow {
                connections++
                emit(SocketEvent.Connected)
                if (connections == 1) {
                    emit(SocketEvent.Update(QuoteUpdate("A", lastPrice = BigDecimal("1"))))
                    throw IOException("dropped")
                }
            }
        }

        val states = QuotesRepository(source).observe(listOf("A")).take(5).toList()

        assertEquals(
            listOf(
                ConnectionState.Connecting, // initial
                ConnectionState.Connected,
                ConnectionState.Connected, // update
                ConnectionState.Connecting, // dropped
                ConnectionState.Connected, // reconnected
            ),
            states.map { it.connection },
        )
        assertEquals(BigDecimal("1"), states.last().quotes.single().lastPrice)
        assertEquals(1_000L, currentTime)
    }

    @Test
    fun `backoff grows exponentially and is capped`() {
        assertEquals(1_000L, QuotesRepository.backoffMillis(0))
        assertEquals(2_000L, QuotesRepository.backoffMillis(1))
        assertEquals(16_000L, QuotesRepository.backoffMillis(4))
        assertEquals(30_000L, QuotesRepository.backoffMillis(10))
    }

    @Test
    fun `builds subscribe frame`() {
        assertEquals(
            """["quotes",["AFLT","AAPL.US"]]""",
            TradernetQuotesSource.subscribeFrame(listOf("AFLT", "AAPL.US")),
        )
    }

    @Test
    fun `parses top securities response`() {
        val body = """{"tickers":["VTBR","SBER","VTBR"],"details":{"VTBR":{"name":"ВТБ"}}}"""
        assertEquals(listOf("VTBR", "SBER"), TopSecuritiesApi.parseTickers(body))
    }
}
