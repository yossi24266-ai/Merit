package com.metrolist.shared.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.asGlowColor
import com.metrolist.shared.ui.theme.meritGlass
import com.metrolist.shared.ui.theme.meritGlowBrush
import com.metrolist.shared.ui.theme.meritGlowShadow

/**
 * Merit's player controls: a large glowing gradient play orb that breathes while music plays,
 * flanked by frosted glass skip buttons.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MeritPlayerControls(
    isPlaying: Boolean,
    isLoading: Boolean,
    showLoadingIndicator: Boolean,
    playText: String,
    pauseText: String,
    previousText: String,
    nextText: String,
    onSkipPrevious: (() -> Unit)?,
    onTogglePlay: () -> Unit,
    onSkipNext: (() -> Unit)?,
    sideContentColor: Color,
    playSize: Dp,
    modifier: Modifier = Modifier,
    playPauseFocusRequester: FocusRequester? = null,
) {
    val haptics = rememberMetrolistHaptics()
    val colorScheme = MaterialTheme.colorScheme
    val sideSize = playSize * 0.72f
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "meritPlayScale",
    )
    val halo = rememberInfiniteTransition(label = "meritPlayHalo")
    val haloProgress by halo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "meritPlayHaloProgress",
    )
    val haloColor = colorScheme.secondary

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(playSize * 0.34f, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MeritSkipButton(
            icon = MetrolistIcons.Rounded.SkipPrevious,
            label = previousText,
            onClick = onSkipPrevious,
            size = sideSize,
            contentColor = sideContentColor,
        )

        Box(
            modifier =
                Modifier
                    .size(playSize)
                    .drawBehind {
                        // A ring that grows and fades out from the orb while music plays.
                        if (isPlaying) {
                            val base = size.minDimension / 2f
                            val radius = base * (1f + 0.4f * haloProgress)
                            drawCircle(
                                color = haloColor.copy(alpha = 0.55f * (1f - haloProgress)),
                                radius = radius,
                                style = Stroke(width = base * 0.06f * (1.4f - haloProgress)),
                            )
                        }
                    }.graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    }.meritGlowShadow(CircleShape, colorScheme.primary.asGlowColor(), 28.dp)
                    .background(meritGlowBrush(colorScheme), CircleShape)
                    .then(playPauseFocusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(
                        interactionSource = playInteraction,
                        indication = ripple(bounded = true, color = Color.White),
                        role = Role.Button,
                    ) {
                        haptics.toggle(!isPlaying)
                        onTogglePlay()
                    }.semantics { contentDescription = if (isPlaying) pauseText else playText },
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading && showLoadingIndicator) {
                LoadingIndicator(modifier = Modifier.size(playSize * 0.45f), color = Color.White)
            } else {
                AnimatedContent(
                    targetState = isPlaying,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.6f) + fadeIn()) togetherWith (scaleOut(targetScale = 0.6f) + fadeOut())
                    },
                    label = "meritPlayIcon",
                ) { playing ->
                    Icon(
                        imageVector = if (playing) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(playSize * 0.46f),
                    )
                }
            }
        }

        MeritSkipButton(
            icon = MetrolistIcons.Rounded.SkipNext,
            label = nextText,
            onClick = onSkipNext,
            size = sideSize,
            contentColor = sideContentColor,
        )
    }
}

@Composable
private fun MeritSkipButton(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)?,
    size: Dp,
    contentColor: Color,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "meritSkipScale",
    )
    Box(
        modifier =
            Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.meritGlass(CircleShape, MaterialTheme.colorScheme, opacity = 0.45f)
                .pointerHoverIcon(PointerIcon.Hand)
                .clickable(
                    enabled = onClick != null,
                    interactionSource = interaction,
                    indication = ripple(),
                    role = Role.Button,
                ) { onClick?.invoke() }
                .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (onClick != null) contentColor else contentColor.copy(alpha = 0.38f),
            modifier = Modifier.size(size * 0.46f),
        )
    }
}
