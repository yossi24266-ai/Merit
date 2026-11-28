/*
 * Merit, based on the Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.CustomThemeColors
import com.metrolist.shared.ui.theme.MeritThemeDefaults
import com.metrolist.shared.ui.theme.argbToThemeColor
import com.metrolist.shared.ui.theme.customThemeColorScheme
import com.metrolist.shared.ui.theme.isReadable
import com.metrolist.shared.ui.theme.toHsv
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private enum class ThemeColorSlot {
    PRIMARY,
    SECONDARY,
    TERTIARY,
}

private data class HsvColor(
    val hue: Float,
    val saturation: Float,
    val value: Float,
) {
    fun toColor(): Color = Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
}

private data class ThemePreset(
    val label: StringResource,
    val colors: CustomThemeColors,
)

private fun Color.toHsvColor(): HsvColor {
    val hsv = toHsv()
    val hue = hsv[0].takeIf { it.isFinite() } ?: 0f
    val saturation = hsv[1].takeIf { it.isFinite() } ?: 0f
    val value = hsv[2].takeIf { it.isFinite() } ?: 0f
    return HsvColor(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
}

private fun CustomThemeColors.colorFor(slot: ThemeColorSlot): Color =
    when (slot) {
        ThemeColorSlot.PRIMARY -> primary
        ThemeColorSlot.SECONDARY -> secondary
        ThemeColorSlot.TERTIARY -> tertiary
    }

private fun CustomThemeColors.withColor(
    slot: ThemeColorSlot,
    color: Color,
): CustomThemeColors =
    when (slot) {
        ThemeColorSlot.PRIMARY -> copy(primary = color)
        ThemeColorSlot.SECONDARY -> copy(secondary = color)
        ThemeColorSlot.TERTIARY -> copy(tertiary = color)
    }

private fun ThemeColorSlot.label(): StringResource =
    when (this) {
        ThemeColorSlot.PRIMARY -> Res.string.custom_theme_primary
        ThemeColorSlot.SECONDARY -> Res.string.custom_theme_secondary
        ThemeColorSlot.TERTIARY -> Res.string.custom_theme_tertiary
    }

private fun presetColors(
    primary: Long,
    secondary: Long,
    tertiary: Long,
    surfaceTint: Int,
) = CustomThemeColors(
    primary = argbToThemeColor(primary),
    secondary = argbToThemeColor(secondary),
    tertiary = argbToThemeColor(tertiary),
    surfaceTint = surfaceTint,
)

private fun meritThemePresets(): List<ThemePreset> =
    listOf(
        ThemePreset(Res.string.theme_preset_merit, MeritThemeDefaults.colors),
        ThemePreset(Res.string.theme_preset_aurora, presetColors(0xFF10B981L, 0xFF22D3EEL, 0xFFA3E635L, 35)),
        ThemePreset(Res.string.theme_preset_sunset, presetColors(0xFFF97316L, 0xFFEC4899L, 0xFFFACC15L, 35)),
        ThemePreset(Res.string.theme_preset_ocean, presetColors(0xFF3B82F6L, 0xFF06B6D4L, 0xFF818CF8L, 40)),
        ThemePreset(Res.string.theme_preset_sakura, presetColors(0xFFEC4899L, 0xFFA78BFAL, 0xFFF9A8D4L, 35)),
        ThemePreset(Res.string.theme_preset_ember, presetColors(0xFFEF4444L, 0xFFF59E0BL, 0xFFFB7185L, 30)),
        ThemePreset(Res.string.theme_preset_midnight, presetColors(0xFF6366F1L, 0xFF8B5CF6L, 0xFF38BDF8L, 55)),
        ThemePreset(Res.string.theme_preset_neon, presetColors(0xFFD946EFL, 0xFF22D3EEL, 0xFFA3E635L, 45)),
        ThemePreset(Res.string.theme_preset_graphite, presetColors(0xFF64748BL, 0xFF94A3B8L, 0xFFCBD5E1L, 10)),
    )

private val DynamicThemePreviewColors =
    listOf(Color(0xFFEF5350), Color(0xFFFFCA28), Color(0xFF66BB6A), Color(0xFF42A5F5), Color(0xFFAB47BC))

private fun Color.toThemeHex(): String {
    if (red.isNaN() || green.isNaN() || blue.isNaN()) return "000000"
    val redComponent = (red.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    val greenComponent = (green.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    val blueComponent = (blue.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    return "$redComponent$greenComponent$blueComponent".uppercase()
}

private fun parseThemeHex(hex: String): Color? = hex.takeIf { it.length == 6 }?.toLongOrNull(16)?.let { argbToThemeColor(0xFF000000L or it) }

/** A 72 x 32 swatch for the colour theme choice list; null colours mean the dynamic theme. */
@Composable
internal fun ColorThemePreview(
    colors: CustomThemeColors?,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    if (colors == null) {
        Box(
            modifier
                .width(72.dp)
                .height(32.dp)
                .clip(shape)
                .background(Brush.horizontalGradient(DynamicThemePreviewColors)),
        )
    } else {
        Row(modifier.width(72.dp).height(32.dp).clip(shape)) {
            Box(Modifier.weight(2f).fillMaxHeight().background(colors.primary))
            Box(Modifier.weight(1f).fillMaxHeight().background(colors.secondary))
            Box(Modifier.weight(1f).fillMaxHeight().background(colors.tertiary))
        }
    }
}

/**
 * Merit's Custom theme builder: presets, a colour editor for the primary, accent and highlight
 * colours, a background tint control and a live preview. Edits stay local until Apply, so dragging
 * a slider never re-themes the whole app on every frame.
 */
@Composable
internal fun CustomThemeBuilder(
    applied: CustomThemeColors,
    onApply: (CustomThemeColors) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val presets = remember { meritThemePresets() }
    var draft by remember(applied) { mutableStateOf(applied) }
    var slot by remember { mutableStateOf(ThemeColorSlot.PRIMARY) }
    var hsv by remember(applied, slot) { mutableStateOf(draft.colorFor(slot).toHsvColor()) }

    fun updateDraft(colors: CustomThemeColors) {
        draft = colors
        hsv = colors.colorFor(slot).toHsvColor()
    }

    fun updateHsv(next: HsvColor) {
        hsv = next
        draft = draft.withColor(slot, next.toColor())
    }

    fun hideKeyboard() {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val previewScheme = remember(draft, isDark) { customThemeColorScheme(draft, isDark) }
    val readable = remember(draft) { draft.isReadable() }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(Res.string.custom_theme_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(Res.string.custom_theme_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        CustomThemePreviewCard(previewScheme)

        Text(
            stringResource(Res.string.custom_theme_presets),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            presets.forEach { preset ->
                ThemePresetSwatch(
                    label = stringResource(preset.label),
                    colors = preset.colors,
                    selected = preset.colors == draft,
                    onClick = {
                        updateDraft(preset.colors)
                        hideKeyboard()
                    },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ThemeColorSlot.entries.forEach { entry ->
                ThemeColorSlotChip(
                    label = stringResource(entry.label()),
                    color = draft.colorFor(entry),
                    selected = entry == slot,
                    onClick = {
                        slot = entry
                        hideKeyboard()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val hueBrush =
            remember {
                Brush.horizontalGradient((0..6).map { step -> Color.hsv(step * 60f, 1f, 1f) })
            }
        ColorChannelSlider(
            label = stringResource(Res.string.custom_theme_hue),
            valueLabel = "${hsv.hue.roundToInt()}°",
            value = hsv.hue,
            range = 0f..360f,
            trackBrush = hueBrush,
            onValueChange = { updateHsv(hsv.copy(hue = it)) },
        )
        ColorChannelSlider(
            label = stringResource(Res.string.custom_theme_saturation),
            valueLabel = "${(hsv.saturation * 100).roundToInt()}%",
            value = hsv.saturation,
            range = 0f..1f,
            trackBrush =
                Brush.horizontalGradient(
                    listOf(
                        Color.hsv(hsv.hue.coerceIn(0f, 360f), 0f, hsv.value.coerceIn(0f, 1f)),
                        Color.hsv(hsv.hue.coerceIn(0f, 360f), 1f, hsv.value.coerceIn(0f, 1f)),
                    ),
                ),
            onValueChange = { updateHsv(hsv.copy(saturation = it)) },
        )
        ColorChannelSlider(
            label = stringResource(Res.string.custom_theme_brightness),
            valueLabel = "${(hsv.value * 100).roundToInt()}%",
            value = hsv.value,
            range = 0f..1f,
            trackBrush =
                Brush.horizontalGradient(
                    listOf(Color.Black, Color.hsv(hsv.hue.coerceIn(0f, 360f), hsv.saturation.coerceIn(0f, 1f), 1f)),
                ),
            onValueChange = { updateHsv(hsv.copy(value = it)) },
        )

        val currentHex = draft.colorFor(slot).toThemeHex()
        var hexInput by remember(currentHex) { mutableStateOf(currentHex) }
        OutlinedTextField(
            value = hexInput,
            onValueChange = { input ->
                val normalized =
                    input
                        .filter { character -> character in '0'..'9' || character.lowercaseChar() in 'a'..'f' }
                        .take(6)
                        .uppercase()
                hexInput = normalized
                parseThemeHex(normalized)?.let { color -> updateDraft(draft.withColor(slot, color)) }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.settings_color_hex)) },
            prefix = { Text("#") },
            leadingIcon = {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(draft.colorFor(slot))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { hideKeyboard() }),
        )

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(Res.string.custom_theme_surface_tint),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${draft.surfaceTint}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                stringResource(Res.string.custom_theme_surface_tint_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = draft.surfaceTint.toFloat(),
                onValueChange = { draft = draft.copy(surfaceTint = it.roundToInt().coerceIn(0, 100)) },
                valueRange = 0f..100f,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (!readable) {
            Text(
                stringResource(Res.string.custom_theme_unreadable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = {
                    updateDraft(MeritThemeDefaults.colors)
                    hideKeyboard()
                },
            ) {
                Text(stringResource(Res.string.custom_theme_reset))
            }
            Button(
                onClick = {
                    hideKeyboard()
                    onApply(draft)
                },
                enabled = draft != applied,
            ) {
                Text(stringResource(Res.string.custom_theme_apply))
            }
        }
    }
}

@Composable
private fun CustomThemePreviewCard(scheme: ColorScheme) {
    MaterialTheme(
        colorScheme = scheme,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
    ) {
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(colors.primary, colors.secondary, colors.tertiary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.MusicNote,
                            contentDescription = null,
                            tint = colors.onPrimary,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(Res.string.custom_theme_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(Res.string.custom_theme_preview_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = colors.primaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = MetrolistIcons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHighest),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.62f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PreviewPill(stringResource(Res.string.custom_theme_primary), colors.primary, colors.onPrimary)
                    PreviewPill(stringResource(Res.string.custom_theme_secondary), colors.secondaryContainer, colors.onSecondaryContainer)
                    PreviewPill(stringResource(Res.string.custom_theme_tertiary), colors.tertiaryContainer, colors.onTertiaryContainer)
                }
            }
        }
    }
}

@Composable
private fun PreviewPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(shape = CircleShape, color = containerColor) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun ThemePresetSwatch(
    label: String,
    colors: CustomThemeColors,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.width(60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            onClick = onClick,
            modifier =
                Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = label
                        this.selected = selected
                    },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            border =
                BorderStroke(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                ),
        ) {
            Canvas(Modifier.fillMaxSize().padding(if (selected) 6.dp else 4.dp)) {
                drawArc(colors.primary, 180f, 180f, useCenter = true)
                drawArc(colors.secondary, 90f, 90f, useCenter = true)
                drawArc(colors.tertiary, 0f, 90f, useCenter = true)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ThemeColorSlotChip(
    label: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { this.selected = selected },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color =
                    if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ColorChannelSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    trackBrush: Brush,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text(valueLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(trackBrush),
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
