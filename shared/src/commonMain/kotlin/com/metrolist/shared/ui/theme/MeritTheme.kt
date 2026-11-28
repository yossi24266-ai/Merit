/*
 * Merit, based on the Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.material3.dynamicColorScheme
import com.metrolist.shared.settings.ColorThemeSource
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.utils.Logger

/**
 * The three colours and background tint that make up a Merit colour theme.
 *
 * [surfaceTint] is a percentage (0 to 100) of how strongly backgrounds lean toward the primary hue.
 */
@Immutable
data class CustomThemeColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val surfaceTint: Int,
)

object MeritThemeDefaults {
    const val PRIMARY_ARGB = 0xFF8B5CF6L
    const val SECONDARY_ARGB = 0xFF22D3EEL
    const val TERTIARY_ARGB = 0xFF67E8F9L
    const val SURFACE_TINT = 40

    /** Violet primary, cyan accent and aqua highlight: Merit's signature look. */
    val colors =
        CustomThemeColors(
            primary = argbToThemeColor(PRIMARY_ARGB),
            secondary = argbToThemeColor(SECONDARY_ARGB),
            tertiary = argbToThemeColor(TERTIARY_ARGB),
            surfaceTint = SURFACE_TINT,
        )
}

/** Converts a stored 0xAARRGGBB value into an opaque colour. */
fun argbToThemeColor(argb: Long): Color = Color(color = 0xFF000000L or (argb and 0xFFFFFFL))

/** Converts a colour into the opaque 0xFFRRGGBB value the custom theme settings store. */
fun Color.toThemeArgb(): Long = 0xFF000000L or (toArgb().toLong() and 0xFFFFFFL)

/** The user's saved custom theme, sanitised so a bad stored value can never break theming. */
fun Settings.customThemeColors(): CustomThemeColors =
    CustomThemeColors(
        primary = argbToThemeColor(customThemePrimary),
        secondary = argbToThemeColor(customThemeSecondary),
        tertiary = argbToThemeColor(customThemeTertiary),
        surfaceTint = customThemeSurfaceTint.coerceIn(0, 100),
    )

/** Saves [colors] as the custom theme. */
fun Settings.saveCustomThemeColors(colors: CustomThemeColors) {
    customThemePrimary = colors.primary.toThemeArgb()
    customThemeSecondary = colors.secondary.toThemeArgb()
    customThemeTertiary = colors.tertiary.toThemeArgb()
    customThemeSurfaceTint = colors.surfaceTint.coerceIn(0, 100)
}

/**
 * The colours to theme the app with, or null when the original dynamic behaviour
 * (Material You, a seed colour or song artwork) should decide instead.
 */
fun Settings.activeCustomThemeColors(): CustomThemeColors? =
    when (colorTheme) {
        ColorThemeSource.MERIT -> MeritThemeDefaults.colors
        ColorThemeSource.CUSTOM -> customThemeColors()
        ColorThemeSource.DYNAMIC -> null
    }

/** Whether song artwork may recolour the app, which only the dynamic colour theme allows. */
val Settings.songArtworkThemingActive: Boolean
    get() = colorTheme == ColorThemeSource.DYNAMIC && materialYouEnabled && dynamicTheme

/**
 * Builds a Material 3 colour scheme from explicit primary, secondary and tertiary colours.
 *
 * Each colour keeps its own hue and chroma, so a vivid violet stays violet and a cyan stays cyan.
 * Backgrounds use the primary hue at a chroma set by [CustomThemeColors.surfaceTint]. If the
 * result fails Metrolist's legibility checks, the Merit theme is used instead.
 */
fun customThemeColorScheme(
    colors: CustomThemeColors,
    isDark: Boolean,
    contrastLevel: Double = 0.0,
): ColorScheme {
    val contrast = contrastLevel.takeIf { it.isFinite() }?.coerceIn(0.0, 1.0) ?: 0.0
    val scheme = buildCustomColorScheme(colors, isDark, contrast)
    if (colors == MeritThemeDefaults.colors || scheme.isLegible(isDark)) return scheme
    Logger.w("Theme", "Custom theme is illegible; using the Merit theme")
    return buildCustomColorScheme(MeritThemeDefaults.colors, isDark, contrast)
}

/** Whether [colors] produce readable light and dark schemes without falling back to Merit. */
fun CustomThemeColors.isReadable(): Boolean =
    buildCustomColorScheme(this, isDark = false, contrastLevel = 0.0).isLegible(isDark = false) &&
        buildCustomColorScheme(this, isDark = true, contrastLevel = 0.0).isLegible(isDark = true)

private fun buildCustomColorScheme(
    colors: CustomThemeColors,
    isDark: Boolean,
    contrastLevel: Double,
): ColorScheme {
    val primary = colors.primary.opaqueOr(MeritThemeDefaults.colors.primary)
    val secondary = colors.secondary.opaqueOr(MeritThemeDefaults.colors.secondary)
    val tertiary = colors.tertiary.opaqueOr(MeritThemeDefaults.colors.tertiary)
    val tint = colors.surfaceTint.coerceIn(0, 100) / 100.0
    val hue = Hct.fromInt(primary.toArgb()).hue
    val neutral = Color(Hct.from(hue, 2.0 + 14.0 * tint, 50.0).toInt())
    val neutralVariant = Color(Hct.from(hue, 4.0 + 20.0 * tint, 50.0).toInt())
    return dynamicColorScheme(
        seedColor = primary,
        isDark = isDark,
        primary = primary,
        secondary = secondary,
        tertiary = tertiary,
        neutral = neutral,
        neutralVariant = neutralVariant,
        style = PaletteStyle.TonalSpot,
        contrastLevel = contrastLevel,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
    )
}

private fun Color.opaqueOr(fallback: Color): Color =
    if (red.isFinite() && green.isFinite() && blue.isFinite()) copy(alpha = 1f) else fallback

/** Remembers the scheme for the active Merit or custom theme, or null for the dynamic theme. */
@Composable
fun rememberCustomThemeColorScheme(
    colors: CustomThemeColors?,
    isDark: Boolean,
): ColorScheme? =
    remember(colors, isDark) {
        colors?.let { customThemeColorScheme(it, isDark) }
    }
