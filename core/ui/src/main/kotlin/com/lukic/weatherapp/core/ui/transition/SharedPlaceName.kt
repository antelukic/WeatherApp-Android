package com.lukic.weatherapp.core.ui.transition

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.lukic.weatherapp.core.model.location.Coordinates

/**
 * The app's shared transition scope, set around its navigation so a screen can share elements with the screen it
 * opens or returns to. `null` outside the app's navigation (previews, screenshot and UI tests).
 */
val LocalSharedTransitionScope = staticCompositionLocalOf<SharedTransitionScope?> { null }

/** The enter and exit animation of the screen this content is on; `null` outside the app's navigation. */
val LocalNavAnimatedVisibilityScope = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Makes this place name fly to and from the place's name on the screen being opened or returned to, e.g. from a
 * search result to the city screen's heading. The two texts may differ ("Vienna" → "Vienna, Austria") and in size:
 * each is scaled into the moving bounds while one fades into the other. Does nothing outside the app's navigation.
 */
@Composable
fun Modifier.sharedPlaceName(coordinates: Coordinates): Modifier {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
    if (sharedTransitionScope == null || animatedVisibilityScope == null) return this
    return with(sharedTransitionScope) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(key = PlaceNameKey(coordinates)),
            animatedVisibilityScope = animatedVisibilityScope,
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.CenterStart),
        )
    }
}

/** One place's name; places are told apart by their coordinates, as several can share a name. */
private data class PlaceNameKey(val coordinates: Coordinates)
