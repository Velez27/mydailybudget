package com.mydailybudget.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/**
 * Wraps list content with a one-time fade+slide entrance, staggered by [index].
 * Only animates on first composition (e.g. initial data load), not on every recomposition.
 */
@Composable
fun AnimatedListItem(
    index: Int,
    content: @Composable () -> Unit
) {
    val visibleState = remember { MutableTransitionState(false) }
    LaunchedEffect(Unit) { visibleState.targetState = true }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = fadeIn(
            animationSpec = tween(durationMillis = 250, delayMillis = (index.coerceAtMost(8)) * 40)
        ) + slideInVertically(
            animationSpec = tween(durationMillis = 250, delayMillis = (index.coerceAtMost(8)) * 40),
            initialOffsetY = { it / 4 }
        )
    ) {
        content()
    }
}
