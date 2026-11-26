package com.abkanov.quotes.ui.quotes

import java.math.BigDecimal

enum class Direction { Up, Down }

/**
 * A single flash of the percent badge. [id] grows with every new change,
 * so two consecutive moves in the same direction still restart the animation.
 * [startedAtNanos] lets the UI skip or shorten a flash when a row is composed
 * after it started (for example when it scrolls back into view).
 */
data class Flash(val direction: Direction, val id: Long, val startedAtNanos: Long) {
    fun elapsedMillis(nowNanos: Long = System.nanoTime()): Long = (nowNanos - startedAtNanos) / 1_000_000
}

/**
 * Remembers the previous `pcp` of every ticker and decides whether its badge should flash.
 * The very first value (the snapshot right after subscribing) never flashes.
 */
class HighlightTracker(private val clockNanos: () -> Long = System::nanoTime) {

    private val previous = HashMap<String, BigDecimal>()
    private val lastFlash = HashMap<String, Flash>()
    private var nextId = 0L

    fun track(ticker: String, value: BigDecimal?): Flash? {
        if (value == null) return lastFlash[ticker]
        val old = previous.put(ticker, value)
        if (old != null) {
            val diff = value.compareTo(old)
            if (diff != 0) {
                val direction = if (diff > 0) Direction.Up else Direction.Down
                lastFlash[ticker] = Flash(direction, ++nextId, clockNanos())
            }
        }
        return lastFlash[ticker]
    }
}
