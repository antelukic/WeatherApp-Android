package com.lukic.weatherapp.feature.widget

import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.compose.ui.unit.DpSize
import kotlin.math.sqrt

/**
 * Pixels per dp to draw the artwork at for a widget of [size]. At most the screen's [density] and twice the dp size
 * (the artwork is soft shapes, so more is wasted), and small enough that the artwork for both orientations takes at
 * most half of the [memoryCapBytes] the launcher allows a widget's images.
 */
internal fun artworkScale(size: DpSize, density: Float, memoryCapBytes: Long): Float {
    val area = size.width.value.coerceAtLeast(1f) * size.height.value.coerceAtLeast(1f)
    val budgetPerImage = memoryCapBytes * ARTWORK_SHARE_OF_CAP / ARTWORK_IMAGES
    val fitsBudget = sqrt(budgetPerImage / (area * BYTES_PER_PIXEL)).toFloat()
    return minOf(density, MAX_ARTWORK_SCALE, fitsBudget)
}

/**
 * The bitmap memory a widget update may use: 6 bytes per screen pixel (Android works it out once, at boot, from the
 * screen's real size). Estimated from the current window, so after unfolding a foldable it can be larger than
 * Android's; [artworkScale] keeps well under it for that reason.
 */
internal fun widgetMemoryCapBytes(context: Context): Long {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bounds = context.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.bounds
        if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
            return CAP_BYTES_PER_SCREEN_PIXEL * bounds.width() * bounds.height()
        }
    }
    val metrics = context.resources.displayMetrics
    return CAP_BYTES_PER_SCREEN_PIXEL * metrics.widthPixels * metrics.heightPixels
}

private const val CAP_BYTES_PER_SCREEN_PIXEL = 6L

/** ARGB_8888: the artwork's rounded corners are transparent. */
private const val BYTES_PER_PIXEL = 4.0

/** One for each orientation the launcher may show the widget in. */
private const val ARTWORK_IMAGES = 2

private const val ARTWORK_SHARE_OF_CAP = .5
private const val MAX_ARTWORK_SCALE = 2f
