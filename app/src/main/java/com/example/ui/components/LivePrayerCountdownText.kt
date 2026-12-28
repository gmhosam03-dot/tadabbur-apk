package com.example.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
 */
@Composable
fun LivePrayerCountdownText(
    targetTimeMillis: Long,
    nowMillisFlow: StateFlow<Long>,
    style: TextStyle,
    color: Color,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    modifier: Modifier = Modifier
) {
    val nowMillis by nowMillisFlow.collectAsStateWithLifecycle()
    val remaining = (targetTimeMillis - nowMillis).coerceAtLeast(0L)
    Text(
        text = PrayerTimeCalculator.formatCountdownAr(remaining),
        style = style,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        modifier = modifier
    )
}
