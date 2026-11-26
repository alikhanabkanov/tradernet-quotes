package com.abkanov.quotes.ui.quotes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import java.math.BigDecimal

class HighlightTrackerTest {

    private val tracker = HighlightTracker()

    @Test
    fun `first value does not flash`() {
        assertNull(tracker.track("A", BigDecimal("1.0")))
    }

    @Test
    fun `flashes up and down`() {
        tracker.track("A", BigDecimal("1.0"))
        assertEquals(Direction.Up, tracker.track("A", BigDecimal("1.5"))?.direction)
        assertEquals(Direction.Down, tracker.track("A", BigDecimal("1.2"))?.direction)
    }

    @Test
    fun `same value keeps last flash, new move restarts it`() {
        tracker.track("A", BigDecimal("1.0"))
        val first = tracker.track("A", BigDecimal("2.0"))
        assertSame(first, tracker.track("A", BigDecimal("2.00")))
        assertSame(first, tracker.track("A", null))
        assertNotEquals(first?.id, tracker.track("A", BigDecimal("3.0"))?.id)
    }

    @Test
    fun `tickers are independent`() {
        tracker.track("A", BigDecimal("1"))
        tracker.track("B", BigDecimal("1"))
        tracker.track("A", BigDecimal("2"))
        assertNull(tracker.track("B", BigDecimal("1")))
    }

    @Test
    fun `flash remembers when it started`() {
        var now = 5_000_000_000L
        val tracker = HighlightTracker { now }
        tracker.track("A", BigDecimal("1"))
        val flash = tracker.track("A", BigDecimal("2"))!!

        assertEquals(0L, flash.elapsedMillis(now))
        now += 1_500_000_000L
        assertEquals(1_500L, flash.elapsedMillis(now))
        assertSame(flash, tracker.track("A", BigDecimal("2")))
    }
}
