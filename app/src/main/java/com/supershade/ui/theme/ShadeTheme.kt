package com.supershade.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

sealed class ShadeTheme {
    data object OneUI : ShadeTheme()
    data object Pixel : ShadeTheme()
    data object PureMaterial : ShadeTheme()
    data object Nothing : ShadeTheme()
    data object Cyberpunk : ShadeTheme()
}

/**
 * Cascade is One UI only. The Pixel, Material, Nothing and Cyberpunk styles are still in the code but
 * switched off here: set this to true to bring them (and their picker in settings) back.
 */
object CascadeStyles {
    const val OTHER_STYLES_ENABLED = false
}

enum class DarkThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
    AMOLED
}

val LocalShadeTheme = staticCompositionLocalOf<ShadeTheme> { ShadeTheme.OneUI }
