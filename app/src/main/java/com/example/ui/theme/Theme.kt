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

private val LightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = WarningTint,
    onPrimaryContainer = TextInk,
    secondary = ObsidianDark,
    onSecondary = GoldLight,
    secondaryContainer = Color(0xFFEDE7DA),
    onSecondaryContainer = TextInk,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = TextInk,
    surface = SurfaceWhite,
    onSurface = TextInk,
    surfaceVariant = InputSurface,
    onSurfaceVariant = TextMuted,
    outline = BorderWarm,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerTint,
    onErrorContainer = DangerText
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianDark,
    primaryContainer = CardDark,
    onPrimaryContainer = GoldLight,
    secondary = GoldLight,
    onSecondary = ObsidianDark,
    secondaryContainer = Color(0xFF28221B),
    onSecondaryContainer = Color(0xFFE7E2D8),
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    background = ObsidianDark,
    onBackground = Color(0xFFF4F1EA),
    surface = CardDark,
    onSurface = Color(0xFFF4F1EA),
    surfaceVariant = Color(0xFF24201A),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = DarkBorder,
    error = DangerRed,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFCA5A5)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AlMathaqTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
