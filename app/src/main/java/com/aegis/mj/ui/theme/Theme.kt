package com.aegis.mj.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val MJColorScheme = darkColorScheme(
    primary = MJPrimary,
    onPrimary = MJBackground,
    secondary = MJSecondary,
    onSecondary = MJBackground,
    tertiary = MJAmber,
    onTertiary = MJBackground,
    background = MJBackground,
    onBackground = MJOnBackground,
    surface = MJSurface,
    onSurface = MJOnBackground,
    surfaceVariant = MJSurfaceRaised,
    onSurfaceVariant = MJOnSurfaceMuted,
    outline = MJOutline,
    error = MJDanger,
    onError = MJBackground,
)

private val MJTypography = Typography().let { base ->
    base.copy(
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Light, letterSpacing = 6.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = 1.sp),
        labelSmall = base.labelSmall.copy(letterSpacing = 1.2.sp),
    )
}

/** Monospace is used for anything read as raw device data, so values stay column-aligned. */
val MJDataStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 13.sp,
    letterSpacing = 0.sp,
)

/** MJ is dark-only by design: it is used at night, in cars, and on a lock screen. */
@Composable
fun MJTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MJColorScheme,
        typography = MJTypography,
        content = content,
    )
}
