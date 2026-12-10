package com.lukic.weatherapp.core.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * [block] for a callback that gets a value (e.g. the picked city), run only while [lifecycleOwner] is resumed, like
 * `androidx.lifecycle.compose.dropUnlessResumed`. A screen is below resumed while it slides in or out, so a
 * quick second tap during the slide doesn't open the next screen twice.
 */
@Composable
fun <T> dropUnlessResumed(
    lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current,
    block: (T) -> Unit,
): (T) -> Unit = { value ->
    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) block(value)
}
