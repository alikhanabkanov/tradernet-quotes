package com.abkanov.quotes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Colors of the quotes table, close to the Tradernet app. */
@Immutable
data class QuoteColors(
    val up: Color,
    val down: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val divider: Color,
    val chevron: Color,
    val onFlash: Color,
)

private val LightQuoteColors = QuoteColors(
    up = Color(0xFF72BF44),
    down = Color(0xFFFF2D55),
    primaryText = Color(0xFF222222),
    secondaryText = Color(0xFF8E8E93),
    divider = Color(0xFFE5E5EA),
    chevron = Color(0xFFC7C7CC),
    onFlash = Color.White,
)

private val DarkQuoteColors = QuoteColors(
    up = Color(0xFF7ED957),
    down = Color(0xFFFF4D6A),
    primaryText = Color(0xFFF2F2F7),
    secondaryText = Color(0xFF98989F),
    divider = Color(0xFF2C2C2E),
    chevron = Color(0xFF5A5A5F),
    onFlash = Color.White,
)

val LocalQuoteColors = staticCompositionLocalOf { LightQuoteColors }

@Composable
fun QuotesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(background = Color.Black, surface = Color.Black)
    } else {
        lightColorScheme(background = Color.White, surface = Color.White)
    }
    CompositionLocalProvider(
        LocalQuoteColors provides if (darkTheme) DarkQuoteColors else LightQuoteColors,
    ) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
