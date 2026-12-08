package dev.arnoldsemase.calculator.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import dev.arnoldsemase.calculator.data.ThemeMode

/** Ember brand tokens. */
@Immutable
class ArnoldColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val outline: Color,
    val text: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    /** Coral variant safe to use for small text on this theme's surfaces. */
    val accentText: Color,
    val onAccent: Color,
) {
    /** Surface tinted with the coral accent; used for operator keys and selected states. */
    fun accentTint(amount: Float = 0.16f): Color = lerp(surface, accent, amount)
}

val DarkColors = ArnoldColors(
    isDark = true,
    background = Color(0xFF101013),
    surface = Color(0xFF1B1B20),
    surfaceHigh = Color(0xFF27272D),
    outline = Color(0xFF3A3A42),
    text = Color(0xFFF8F7FA),
    textSecondary = Color(0xFFB5B2BC),
    accent = Color(0xFFC8103B),
    accentSecondary = Color(0xFFE92950),
    accentText = Color(0xFFFF7189),
    onAccent = Color.White,
)

val LightColors = ArnoldColors(
    isDark = false,
    background = Color(0xFFF8F6F7),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF0EDF0),
    outline = Color(0xFFDAD4DB),
    text = Color(0xFF1B1820),
    textSecondary = Color(0xFF615B66),
    accent = Color(0xFFC8103B),
    accentSecondary = Color(0xFFE92950),
    accentText = Color(0xFFB70D35),
    onAccent = Color.White,
)

val LocalArnoldColors = staticCompositionLocalOf { DarkColors }

object Arnold {
    val colors: ArnoldColors
        @Composable @ReadOnlyComposable get() = LocalArnoldColors.current
}

@Composable
fun ArnoldTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val c = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.background, onBackground = c.text,
            surface = c.surface, onSurface = c.text, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.textSecondary,
            outline = c.outline,
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent, background = c.background, onBackground = c.text,
            surface = c.surface, onSurface = c.text, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.textSecondary,
            outline = c.outline,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalArnoldColors provides c) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
