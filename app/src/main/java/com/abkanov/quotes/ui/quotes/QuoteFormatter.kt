package com.abkanov.quotes.ui.quotes

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Formats numbers the way Tradernet does: `0.210 76`, `7 082.30`, `+3.37%`.
 * Prices and price changes are rounded to the security's `min_step`.
 */
object QuoteFormatter {

    private const val GROUP_SEPARATOR = ' ' // thin space
    private const val DEFAULT_SCALE = 2

    fun price(value: BigDecimal, minStep: BigDecimal?): String {
        val rounded = roundToStep(value, minStep)
        val sign = if (rounded.signum() < 0) "-" else ""
        return sign + group(rounded.abs().toPlainString())
    }

    fun signedPrice(value: BigDecimal, minStep: BigDecimal?): String {
        val rounded = roundToStep(value, minStep)
        val sign = when (rounded.signum()) {
            1 -> "+"
            -1 -> "-"
            else -> ""
        }
        return sign + group(rounded.abs().toPlainString())
    }

    fun percent(value: BigDecimal): String {
        val rounded = value.setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)
        val sign = if (rounded.signum() > 0) "+" else ""
        return "$sign${rounded.toPlainString()}%"
    }

    /** Rounds to the nearest multiple of [minStep] keeping the step's number of decimals. */
    fun roundToStep(value: BigDecimal, minStep: BigDecimal?): BigDecimal {
        if (minStep == null || minStep.signum() <= 0) {
            return value.setScale(DEFAULT_SCALE, RoundingMode.HALF_UP)
        }
        val scale = minStep.stripTrailingZeros().scale().coerceAtLeast(0)
        return value.divide(minStep, 0, RoundingMode.HALF_UP)
            .multiply(minStep)
            .setScale(scale, RoundingMode.HALF_UP)
    }

    /** `7082.30` -> `7 082.30`, `0.21076` -> `0.210 76`. Expects a non-negative plain string. */
    private fun group(plain: String): String {
        val dot = plain.indexOf('.')
        val integer = if (dot < 0) plain else plain.substring(0, dot)
        val fraction = if (dot < 0) "" else plain.substring(dot + 1)

        val groupedInteger = integer.reversed().chunked(3).joinToString(GROUP_SEPARATOR.toString()).reversed()
        if (fraction.isEmpty()) return groupedInteger
        val groupedFraction = if (fraction.length > 3) {
            fraction.chunked(3).joinToString(GROUP_SEPARATOR.toString())
        } else {
            fraction
        }
        return "$groupedInteger.$groupedFraction"
    }
}
