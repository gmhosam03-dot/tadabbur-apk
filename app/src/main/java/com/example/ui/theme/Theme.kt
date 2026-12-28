package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val TadabborLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = CreamSurface,
    primaryContainer = EmeraldTintLight,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldPrimary,
    onSecondary = EmeraldDarkBg,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = EmeraldDeep,
    tertiary = EmeraldSoft,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextOnCream,
    surface = CreamSurface,
    onSurface = TextOnCream,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = TextOnCreamMuted,
    outline = CreamOutline,
    outlineVariant = Color(0xFFE4DCC8),
    error = ErrorLight,
    onError = Color.White
)

private val TadabborDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = EmeraldDarkBg,
    primaryContainer = EmeraldMid,
    onPrimaryContainer = TextOnDark,
    secondary = GoldBright,
    onSecondary = EmeraldDarkBg,
    secondaryContainer = GoldMutedDark,
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldSoft,
    onTertiary = TextOnDark,
    background = EmeraldDarkBg,
    onBackground = TextOnDark,
    surface = EmeraldDarkSurface,
    onSurface = TextOnDark,
    surfaceVariant = EmeraldDarkSurfaceHigh,
    onSurfaceVariant = TextOnDarkMuted,
    outline = Color(0xFF285948),
    outlineVariant = Color(0xFF1A4235),
    error = ErrorDark,
    onError = EmeraldDarkBg
)

val TadabborShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TadabborTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TadabborDarkColorScheme else TadabborLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TadabborTypography,
            shapes = TadabborShapes,
            content = content
        )
    }
}
