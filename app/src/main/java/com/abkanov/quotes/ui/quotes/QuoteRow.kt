package com.abkanov.quotes.ui.quotes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.abkanov.quotes.ui.theme.LocalQuoteColors
import com.abkanov.quotes.ui.theme.QuotesTheme
import kotlinx.coroutines.delay
import java.util.concurrent.ConcurrentHashMap

private const val FLASH_HOLD_MS = 400L
private const val FLASH_FADE_MS = 600L

@Composable
fun QuoteRow(row: QuoteRowUi, modifier: Modifier = Modifier) {
    val colors = LocalQuoteColors.current
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TickerLogo(row.logoUrl)
                    Text(
                        text = row.ticker,
                        fontSize = 17.sp,
                        color = colors.primaryText,
                        maxLines = 1,
                    )
                }
                Text(
                    text = row.subtitle,
                    fontSize = 11.sp,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                PercentBadge(row.percent, row.trend, row.flash)
                Text(
                    text = row.price,
                    fontSize = 11.sp,
                    color = colors.primaryText,
                    maxLines = 1,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.chevron,
                modifier = Modifier.size(20.dp),
            )
        }
        HorizontalDivider(modifier = Modifier.padding(start = 16.dp), color = colors.divider)
    }
}

/**
 * Percent change. Text is green/red by sign; on every change the badge background
 * flashes green (value went up) or red (value went down) and fades out.
 *
 * The animated value is read only in the draw phase (`drawBehind` and the text's
 * [ColorProducer]), so a running flash redraws the badge without recomposing it.
 * A flash that is already over is not replayed when the row scrolls back into view.
 */
@Composable
private fun PercentBadge(text: String, trend: Trend, flash: Flash?) {
    val colors = LocalQuoteColors.current
    val flashAlpha = remember { Animatable(0f) }

    LaunchedEffect(flash?.id) {
        if (flash == null) return@LaunchedEffect
        val elapsed = flash.elapsedMillis()
        if (elapsed >= FLASH_HOLD_MS + FLASH_FADE_MS) {
            flashAlpha.snapTo(0f)
            return@LaunchedEffect
        }
        if (elapsed < FLASH_HOLD_MS) {
            flashAlpha.snapTo(1f)
            delay(FLASH_HOLD_MS - elapsed)
            flashAlpha.animateTo(0f, tween(FLASH_FADE_MS.toInt(), easing = LinearEasing))
        } else {
            val fadeLeft = FLASH_HOLD_MS + FLASH_FADE_MS - elapsed
            flashAlpha.snapTo(fadeLeft.toFloat() / FLASH_FADE_MS)
            flashAlpha.animateTo(0f, tween(fadeLeft.toInt(), easing = LinearEasing))
        }
    }

    val trendColor = when (trend) {
        Trend.Up -> colors.up
        Trend.Down -> colors.down
        Trend.Flat -> colors.primaryText
    }
    val flashColor = when (flash?.direction) {
        Direction.Up -> colors.up
        Direction.Down -> colors.down
        null -> Color.Transparent
    }
    val onFlash = colors.onFlash

    BasicText(
        text = text,
        style = TextStyle(fontSize = 17.sp),
        maxLines = 1,
        color = { lerp(trendColor, onFlash, flashAlpha.value) },
        modifier = Modifier
            .drawBehind {
                val alpha = flashAlpha.value
                if (alpha > 0f) {
                    drawRoundRect(
                        color = flashColor,
                        alpha = alpha,
                        cornerRadius = CornerRadius(BADGE_CORNER.toPx()),
                    )
                }
            }
            .padding(horizontal = 4.dp),
    )
}

/**
 * Tradernet returns a 1x1 image for tickers without a logo; in that case
 * (and on errors) the slot collapses and the ticker is aligned to the left edge.
 *
 * Whether a ticker has a logo is remembered for the whole process, so a row that
 * scrolls back into view reserves the slot right away instead of shifting a frame later.
 */
@Composable
private fun TickerLogo(url: String) {
    val known = LogoAvailability[url]
    if (known == false) return

    val context = LocalContext.current
    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .size(LOGO_REQUEST_PX)
            .build()
    }
    val painter = rememberAsyncImagePainter(request)
    val state = painter.state
    val loaded = when (state) {
        is AsyncImagePainter.State.Success -> state.result.drawable.intrinsicWidth > 1
        is AsyncImagePainter.State.Error -> false
        else -> null
    }
    if (loaded != null && loaded != known) {
        SideEffect { LogoAvailability[url] = loaded }
    }

    if (loaded ?: known == true) {
        Image(painter = painter, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
    }
}

private object LogoAvailability {
    private val known = ConcurrentHashMap<String, Boolean>()
    operator fun get(url: String): Boolean? = known[url]
    operator fun set(url: String, hasLogo: Boolean) {
        known[url] = hasLogo
    }
}

private val BADGE_CORNER = 4.dp
private const val LOGO_REQUEST_PX = 64

@Preview(showBackground = true)
@Composable
private fun QuoteRowPreview() {
    QuotesTheme(darkTheme = false) {
        Column {
            QuoteRow(
                QuoteRowUi(
                    ticker = "SBER",
                    logoUrl = "",
                    subtitle = "MCX | Сбербанк России ПАО ао",
                    percent = "+3.18%",
                    trend = Trend.Up,
                    price = "237.49 ( +7.31 )",
                    flash = null,
                ),
            )
            QuoteRow(
                QuoteRowUi(
                    ticker = "MRKS",
                    logoUrl = "",
                    subtitle = "MCX | МРСК Сибири",
                    percent = "-0.22%",
                    trend = Trend.Down,
                    price = "0.227 5 ( -0.000 5 )",
                    flash = null,
                ),
            )
        }
    }
}
