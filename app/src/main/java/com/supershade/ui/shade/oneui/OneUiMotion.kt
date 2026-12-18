package com.supershade.ui.shade.oneui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Fades a block up into its place, [index] beats after the panel opens (capped, so a long list never
 * crawls). With [enabled] false it is simply there, which is what a block that has already been shown
 * should do when a list scrolls it back into view.
 */
fun Modifier.oneUiEntrance(index: Int, enabled: Boolean = true): Modifier = composed {
    var shown by remember { mutableStateOf(!enabled) }
    LaunchedEffect(Unit) {
        if (!shown) {
            delay(index.coerceIn(0, 8) * 45L)
            shown = true
        }
    }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(320), label = "oneUiEntranceAlpha")
    val lift by animateFloatAsState(
        if (shown) 0f else 1f,
        spring(dampingRatio = 0.85f, stiffness = 320f),
        label = "oneUiEntranceLift",
    )
    graphicsLayer {
        this.alpha = alpha
        translationY = lift * 16.dp.toPx()
    }
}

/**
 * Click and long-click with a springy squeeze while the finger is down, as One UI's own buttons do.
 * There is no ripple: the squeeze is the feedback.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.oneUiPress(onClick: () -> Unit, onLongClick: (() -> Unit)? = null): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f,
        spring(dampingRatio = 0.55f, stiffness = 520f),
        label = "oneUiPressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.combinedClickable(
        interactionSource = source,
        indication = null,
        onClick = onClick,
        onLongClick = onLongClick,
    )
}
