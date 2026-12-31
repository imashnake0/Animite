package com.imashnake.animite.core.ui.ext

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.ktx.blend
import com.materialkolor.rememberDynamicColorScheme

fun ColorScheme.modify(useDarkTheme: Boolean, isAmoled: Boolean): ColorScheme {
    when {
        useDarkTheme -> copy(surfaceContainerHighest = surfaceContainerHighest.blend(background, 0.5f))
        else -> copy(background = background.blend(primary, 0.05f))
    }
    if (isAmoled) {
        val amoledColor = if (useDarkTheme) Color.Black else Color.White
        val onAmoledColor = if (useDarkTheme) Color.White else Color.Black
        return copy(
            background = amoledColor,
            onBackground = onAmoledColor,
            surface = amoledColor,
            onSurface = onAmoledColor,
        )
    }
    return this
}

/**
 * Remembers a new Material3 [ColorScheme] based on the given color, or falls back to the default
 * color scheme.
 *
 * @param color The color to create and remember a color scheme for.
 * @param fallbackColorScheme The color scheme to fall back to if [color] is null.
 * @param useDarkTheme Whether the new color scheme is to be used in dark mode.
 */
@Composable
fun rememberColorSchemeFor(
    color: Int?,
    isAmoled: Boolean,
    fallbackColorScheme: ColorScheme = MaterialTheme.colorScheme,
    useDarkTheme: Boolean = isSystemInDarkTheme()
) = color?.let {
    rememberDynamicColorScheme(
        seedColor = Color(it),
        isDark = useDarkTheme,
        isAmoled = isAmoled,
        style = PaletteStyle.Vibrant,
    ).modify(useDarkTheme, isAmoled)
} ?: fallbackColorScheme
