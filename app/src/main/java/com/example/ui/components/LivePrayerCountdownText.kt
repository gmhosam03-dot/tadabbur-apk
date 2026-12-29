package com.example.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.flow.StateFlow

/**
 * Isolated leaf composable so the 1-second prayer countdown tick ONLY recomposes
 * this single Text node rather than the entire screen or root scaffold.
 * Invokes [onReachedZero] once per target timestamp so the next prayer rolls over immediately.
 */
@Composable
fun LivePrayerCountdownText(
    targetTimeMillis: Long,
    nowMillisFlow: StateFlow<Long>,
    style: TextStyle,
    color: Color,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    onReachedZero: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val nowMillis by nowMillisFlow.collectAsStateWithLifecycle()
    val rawRemaining = targetTimeMillis - nowMillis
    val remaining = rawRemaining.coerceAtLeast(0L)

    LaunchedEffect(targetTimeMillis, rawRemaining <= 0L) {
        if (rawRemaining <= 0L) {
            onReachedZero?.invoke()
        }
    }

    Text(
        text = PrayerTimeCalculator.formatCountdownAr(remaining),
        style = style,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier
    )
}
