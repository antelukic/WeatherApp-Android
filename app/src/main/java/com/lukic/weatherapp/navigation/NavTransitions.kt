package com.lukic.weatherapp.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.lukic.weatherapp.core.ui.transition.LocalNavAnimatedVisibilityScope

/*
 * Screen transitions: an opened screen slides in from the right over the current one, which moves a quarter of
 * the way to the left (parallax); going back is the mirror image. The back gesture plays the back slide following
 * the finger. The directions are the same in right-to-left languages.
 */

/** Opening a screen: it slides in from the right, the current one moves partly off to the left. */
internal fun <T : Any> slideForward(
    spec: FiniteAnimationSpec<IntOffset>,
): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    slideInHorizontally(spec) { width -> width } togetherWith
        slideOutHorizontally(spec) { width -> -width / PARALLAX_DIVISOR }
}

/** Going back: the screen slides out to the right, the one below moves back in from the left. */
internal fun <T : Any> slideBack(
    spec: FiniteAnimationSpec<IntOffset>,
): AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform = {
    slideInHorizontally(spec) { width -> -width / PARALLAX_DIVISOR } togetherWith
        slideOutHorizontally(spec) { width -> width }
}

/**
 * The back slide for the back gesture, from either edge. The gesture's progress seeks through it, so it moves
 * linearly: the screen stays under the finger (a spring would cover most of the way in the first part of the swipe).
 */
internal fun <T : Any> predictiveSlideBack(): AnimatedContentTransitionScope<Scene<T>>.(Int) -> ContentTransform {
    val slide = slideBack<T>(tween(PREDICTIVE_BACK_MILLIS, easing = LinearEasing))
    return { _ -> slide() }
}

/**
 * Hands each screen its enter and exit animation (see [LocalNavAnimatedVisibilityScope]), so feature screens can
 * share elements without depending on the navigation library.
 */
@Composable
internal fun <T : Any> rememberNavAnimatedVisibilityScopeDecorator(): NavEntryDecorator<T> = remember {
    NavEntryDecorator { entry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides LocalNavAnimatedContentScope.current) {
            entry.Content()
        }
    }
}

/** How far the screen underneath moves: a quarter of the width. */
private const val PARALLAX_DIVISOR = 4

/** Also how long the slide takes to finish once the finger lets go. */
private const val PREDICTIVE_BACK_MILLIS = 300
