// The artwork is a drawing: positions and sizes are fractions of the card, read best where they are used.
@file:Suppress("MagicNumber")

package com.lukic.weatherapp.core.ui.weather

import android.graphics.Bitmap
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import androidx.core.graphics.createBitmap
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first

/** The text color on [WeatherCardAtmosphere]; its gradient is dark enough for white text in every condition. */
internal val WeatherCardContentColor = Color.White

/** A soft shadow for text on [WeatherCardAtmosphere], so it stays readable over the sun, clouds and rain. */
@Composable
internal fun rememberWeatherCardTextShadow(): Shadow {
    val density = LocalDensity.current
    return remember(density) {
        with(density) {
            Shadow(color = TEXT_SHADOW_COLOR, offset = Offset(0f, 1.dp.toPx()), blurRadius = 8.dp.toPx())
        }
    }
}

/**
 * Weather artwork drawn behind the hero card's content: a day or night gradient with the [condition] on its right
 * half; rain, snow, fog and wind cross the whole card. The motion loops slowly while the card is on screen, follows
 * the system's animation speed and stops while animations are turned off. Clip it to the card's shape.
 */
@Composable
internal fun WeatherCardAtmosphere(condition: WeatherCondition, isDay: Boolean, modifier: Modifier = Modifier) {
    val animates = condition.isAnimated(isDay)
    var onScreen by remember { mutableStateOf(false) }
    val phase = remember { mutableFloatStateOf(0f) }
    if (animates && onScreen) {
        // Runs only while the card is on screen, and carries on from where it paused.
        LaunchedEffect(Unit) { loop(phase) }
    }
    Spacer(
        modifier
            .onVisibilityChanged(minFractionVisible = MIN_VISIBLE_FRACTION) { onScreen = it }
            // Its own layer: each frame redraws only the artwork, not the card's text or the screen around it.
            .graphicsLayer()
            .drawWithCache {
                val atmosphere = Atmosphere(condition, isDay, size)
                // The phase is read only while drawing, so the animation never recomposes the card.
                onDrawBehind { with(atmosphere) { draw(phase.floatValue) } }
            },
    )
}

/**
 * The hero card's artwork as a still image of [width] by [height] pixels with rounded corners of [cornerRadius]
 * pixels, for places that can't draw it live, such as home screen widgets. Safe to call off the main thread.
 */
fun weatherCardArtwork(
    condition: WeatherCondition,
    isDay: Boolean,
    width: Int,
    height: Int,
    cornerRadius: Float,
): Bitmap {
    val bitmap = createBitmap(width, height)
    val size = Size(width.toFloat(), height.toFloat())
    val atmosphere = Atmosphere(condition, isDay, size)
    val corners = Path().apply { addRoundRect(RoundRect(size.toRect(), CornerRadius(cornerRadius))) }
    // The density only matters for dp values, and the artwork has none: it's drawn in fractions of its size.
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap.asImageBitmap()), size) {
        clipPath(corners) { with(atmosphere) { draw(STILL_PHASE) } }
    }
    return bitmap
}

/** Everything the artwork draws, prepared once per size and condition. */
private class Atmosphere(private val condition: WeatherCondition, isDay: Boolean, size: Size) {
    private val colors = AtmosphereColors.of(isDay)
    private val gradient = Brush.verticalGradient(listOf(colors.top, colors.bottom))
    private val sky = Sky.of(condition, isDay, size, colors)

    // One shape per cloud, so its transparency doesn't double up where its parts overlap.
    private val clouds = condition.clouds(colors.accent).map { it.path(size) to it.color }
    private val art = ConditionArt.of(condition, colors, size)

    fun DrawScope.draw(phase: Float) {
        drawRect(gradient)
        sky?.let { drawSky(it, phase) }
        clouds.fastForEach { (path, color) -> drawPath(path, color) }
        drawCondition(condition, colors, phase, art)
    }
}

/**
 * Moves [phase] from 0 to 1 once per loop, forever, picking up from its current value. Follows the system's animation
 * speed as it changes: slower or faster with its scale, and still while animations are turned off (a scale of 0).
 */
private suspend fun loop(phase: MutableFloatState) {
    val durationScale = currentCoroutineContext()[MotionDurationScale]
    val scale = { durationScale?.scaleFactor ?: 1f }
    var lastFrame = -1L
    while (true) {
        if (scale() == 0f) {
            // No frames while still; carries on once animations are turned back on.
            snapshotFlow(scale).first { it != 0f }
            lastFrame = -1L
        }
        withInfiniteAnimationFrameMillis { frame ->
            // Read once: animations can be turned off between the check above and this frame.
            val frameScale = scale()
            if (lastFrame >= 0 && frameScale > 0f) {
                val progress = (frame - lastFrame) / (LOOP_MILLIS * frameScale)
                phase.floatValue = (phase.floatValue + progress) % 1f
            }
            lastFrame = frame
        }
    }
}

/** Whether anything moves: cloudy and hazy skies and the moon stand still. */
private fun WeatherCondition.isAnimated(isDay: Boolean) = when (this) {
    WeatherCondition.Cloudy, WeatherCondition.Haze -> false
    WeatherCondition.Clear, WeatherCondition.PartlyCloudy -> isDay
    else -> true
}

private data class AtmosphereColors(val top: Color, val bottom: Color, val accent: Color) {
    companion object {
        fun of(isDay: Boolean) = if (isDay) DAY else NIGHT

        private val DAY = AtmosphereColors(Color(0xFF1678E8), Color(0xFF126BE0), Color(0xFFA8D5FF))
        private val NIGHT = AtmosphereColors(Color(0xFF155CC4), Color(0xFF104CA8), Color(0xFFB7D7FF))
    }
}

/** The sun or moon behind the clouds, with what it needs to draw prepared once per size. */
private class Sky(
    val isDay: Boolean,
    val center: Offset,
    val radius: Float,
    /** The glow's outer edge, before the sun's pulse. */
    val glowRadius: Float,
    val glow: Brush,
    /** The crescent, at night. */
    val moon: Path?,
) {
    companion object {
        fun of(condition: WeatherCondition, isDay: Boolean, size: Size, colors: AtmosphereColors): Sky? {
            val (center, radius, glowColor) = when (condition) {
                WeatherCondition.Clear ->
                    Triple(Offset(size.width * .77f, size.height * .48f), size.height * .19f, Color.White)

                WeatherCondition.PartlyCloudy ->
                    Triple(Offset(size.width * .79f, size.height * .40f), size.height * .15f, colors.accent)

                else -> return null
            }
            val glowRadius = radius * if (isDay) 1.65f else 1.55f
            val color = glowColor.copy(alpha = if (isDay) .30f else .26f)
            // Full color up to the disc's edge, fading out by the glow's edge.
            val glow = Brush.radialGradient(
                0f to color,
                radius / glowRadius to color,
                1f to color.copy(alpha = 0f),
                center = center,
                radius = glowRadius,
            )
            val moon = if (isDay) null else crescent(center, radius)
            return Sky(isDay, center, radius, glowRadius, glow, moon)
        }

        /** A disc with an offset disc cut away, so the glow behind shows through the cut. */
        private fun crescent(center: Offset, radius: Float): Path = Path.combine(
            PathOperation.Difference,
            Path().apply { addOval(Rect(center, radius)) },
            Path().apply { addOval(Rect(center + Offset(radius * .42f, -radius * .27f), radius * .88f)) },
        )
    }
}

/** A cloud at a fraction of the card's width ([x]) and height ([y]), sized as a fraction of its height. */
private data class Cloud(val x: Float, val y: Float, val radius: Float, val color: Color) {
    fun path(size: Size) = Path().apply {
        val cx = size.width * x
        val cy = size.height * y
        val r = size.height * radius
        addOval(circle(Offset(cx - r * .48f, cy + r * .12f), r * .48f))
        addOval(circle(Offset(cx, cy - r * .10f), r * .62f))
        addOval(circle(Offset(cx + r * .52f, cy + r * .12f), r * .45f))
        addRoundRect(
            RoundRect(
                rect = Rect(Offset(cx - r * .78f, cy + r * .08f), Size(r * 1.56f, r * .48f)),
                cornerRadius = CornerRadius(r * .22f),
            ),
        )
    }

    private fun circle(center: Offset, radius: Float) = Rect(center, radius)
}

private fun WeatherCondition.clouds(accent: Color): List<Cloud> {
    val white = Color.White
    return when (this) {
        WeatherCondition.Clear, WeatherCondition.Haze, WeatherCondition.Unknown -> emptyList()

        WeatherCondition.PartlyCloudy -> listOf(Cloud(.77f, .55f, .22f, white.copy(alpha = .80f)))

        WeatherCondition.Cloudy -> listOf(
            Cloud(.72f, .48f, .27f, white.copy(alpha = .66f)),
            Cloud(.86f, .60f, .17f, accent.copy(alpha = .62f)),
        )

        WeatherCondition.Drizzle, WeatherCondition.Rain -> listOf(Cloud(.76f, .40f, .24f, white.copy(alpha = .72f)))

        WeatherCondition.Thunderstorm -> listOf(Cloud(.76f, .35f, .26f, white.copy(alpha = .70f)))

        WeatherCondition.Snow, WeatherCondition.Sleet -> listOf(Cloud(.76f, .36f, .24f, white.copy(alpha = .68f)))

        WeatherCondition.Fog -> listOf(Cloud(.76f, .37f, .20f, white.copy(alpha = .34f)))

        WeatherCondition.Squall -> listOf(Cloud(.77f, .38f, .23f, white.copy(alpha = .68f)))

        WeatherCondition.Tornado -> listOf(Cloud(.76f, .27f, .23f, white.copy(alpha = .64f)))
    }
}

/** Rain, snow, lightning, wind and the rest, in front of the clouds. */
@Suppress("CyclomaticComplexMethod", "LongMethod") // One branch per condition.
private fun DrawScope.drawCondition(
    condition: WeatherCondition,
    colors: AtmosphereColors,
    phase: Float,
    art: ConditionArt,
) {
    val w = size.width
    val h = size.height
    val white = Color.White
    val accent = colors.accent
    when (condition) {
        // Only the sky and clouds.
        WeatherCondition.Clear, WeatherCondition.PartlyCloudy, WeatherCondition.Cloudy -> Unit

        WeatherCondition.Drizzle, WeatherCondition.Rain -> art.rain?.let { drawRain(phase, it) }

        WeatherCondition.Thunderstorm -> {
            art.rain?.let { drawRain(phase, it) }
            art.bolt?.let { drawPath(it, BOLT_COLOR) }
        }

        WeatherCondition.Snow -> drawSnow(phase, count = art.spread(SNOWFLAKES))

        WeatherCondition.Sleet -> {
            art.rain?.let { drawRain(phase, it) }
            drawSnow((phase + .45f) % 1f, count = art.spread(SLEET_FLAKES))
        }

        WeatherCondition.Fog -> {
            repeat(FOG_LINES) { i ->
                val y = h * (.52f + i * .105f)
                // Each bank drifts left across the whole card, coming back in from the right.
                val start = w * (1f - ((phase + i * .27f) % 1f) * (1f + FOG_LENGTH))
                drawLine(
                    color = accent.copy(alpha = .24f),
                    start = Offset(start, y),
                    end = Offset(start + w * FOG_LENGTH, y),
                    strokeWidth = h * .018f,
                    cap = StrokeCap.Round,
                )
            }
        }

        WeatherCondition.Haze -> {
            drawCircle(HAZE_SUN_COLOR.copy(alpha = .60f), h * .13f, Offset(w * .78f, h * .45f))
            repeat(HAZE_LINES) { i ->
                val y = h * (.60f + i * .08f)
                drawLine(
                    color = white.copy(alpha = .20f),
                    start = Offset(w * .58f, y),
                    end = Offset(w * .96f, y),
                    strokeWidth = h * .025f,
                    cap = StrokeCap.Round,
                )
            }
        }

        WeatherCondition.Squall -> {
            art.rain?.let { drawRain(phase, it) }
            repeat(SQUALL_GUSTS) { i ->
                val y = h * (.58f + i * .10f)
                val x = w * (((phase + i * .27f) % 1f) * 1.12f)
                drawLine(
                    color = white.copy(alpha = .32f),
                    start = Offset(x, y),
                    end = Offset(x - w * .12f, y + h * .04f),
                    strokeWidth = h * .012f,
                    cap = StrokeCap.Round,
                )
            }
        }

        WeatherCondition.Tornado -> {
            val funnel = art.funnel ?: return
            val sway = sin(phase * FULL_TURN) * w * .025f
            funnel.rewind()
            funnel.moveTo(w * .68f, h * .39f)
            funnel.lineTo(w * .85f, h * .39f)
            funnel.lineTo(w * .79f + sway, h * .73f)
            funnel.lineTo(w * .76f + sway, h * .73f)
            funnel.close()
            drawPath(funnel, accent.copy(alpha = .45f))
            drawArc(
                color = white.copy(alpha = .55f),
                startAngle = 5f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(w * .68f + sway, h * .67f),
                size = Size(w * .19f, h * .07f),
                style = art.stroke,
            )
        }

        WeatherCondition.Unknown -> {
            // Quiet, neutral motion keeps an unknown condition from looking broken.
            repeat(UNKNOWN_DOTS) { i ->
                val x = w * (.06f + i * (.88f / (UNKNOWN_DOTS - 1)))
                val y = h * (.34f + ((phase + i * .13f) % 1f) * .43f)
                drawCircle(accent.copy(alpha = .35f), h * .012f, Offset(x, y))
            }
        }
    }
}

private fun boltPath(size: Size) = Path().apply {
    val w = size.width
    val h = size.height
    moveTo(w * .75f, h * .48f)
    lineTo(w * .69f, h * .64f)
    lineTo(w * .75f, h * .64f)
    lineTo(w * .71f, h * .79f)
    lineTo(w * .82f, h * .59f)
    lineTo(w * .76f, h * .59f)
    close()
}

private fun DrawScope.drawSky(sky: Sky, phase: Float) {
    val center = sky.center
    val radius = sky.radius
    if (sky.isDay) {
        // The prepared glow, scaled for the pulse instead of making a new one every frame.
        scale(1f + .035f * sin(phase * FULL_TURN), pivot = center) {
            drawCircle(sky.glow, sky.glowRadius, center)
        }
        drawCircle(SUN_COLOR, radius, center)
        repeat(SUN_RAYS) { i ->
            val angle = i * (FULL_TURN / SUN_RAYS) + phase * .12f
            val direction = Offset(cos(angle), sin(angle))
            drawLine(
                color = SUN_RAY_COLOR,
                start = center + direction * (radius * 1.25f),
                end = center + direction * (radius * 1.48f),
                strokeWidth = radius * .07f,
                cap = StrokeCap.Round,
            )
        }
    } else {
        drawCircle(sky.glow, sky.glowRadius, center)
        sky.moon?.let { drawPath(it, MOON_COLOR) }
        repeat(STARS) { i ->
            val star = center + Offset(radius * (1.15f + (i % 3) * .40f), radius * (-.9f + i * .43f))
            drawCircle(if (i % 2 == 0) BRIGHT_STAR else FAINT_STAR, radius * .035f, star)
        }
    }
}

private class RainStyle(val count: Int, val color: Color, val slant: Float)

/**
 * What a condition draws in front of the clouds, prepared once per size: the rain, the bolt and the tornado's shapes.
 * Wider cards get more drops and flakes, so a tablet's card is as rainy as a phone's.
 */
private class ConditionArt(
    val rain: RainStyle?,
    val bolt: Path?,
    /** Rebuilt every frame as the tornado sways; kept here so its memory is reused. */
    val funnel: Path?,
    val stroke: Stroke,
    private val density: Float,
) {
    /** [count] particles for a phone-shaped card, more on wider ones. */
    fun spread(count: Int): Int = (count * density).toInt()

    companion object {
        fun of(condition: WeatherCondition, colors: AtmosphereColors, size: Size): ConditionArt {
            val density = (size.width / size.height / PHONE_CARD_ASPECT).coerceIn(1f, MAX_PARTICLE_SPREAD)
            val accent = colors.accent
            fun rain(count: Int, alpha: Float, slant: Float) =
                RainStyle((count * density).toInt(), accent.copy(alpha = alpha), slant)
            val rain = when (condition) {
                WeatherCondition.Drizzle -> rain(count = 10, alpha = .24f, slant = .10f)
                WeatherCondition.Rain -> rain(count = 18, alpha = .40f, slant = .10f)
                WeatherCondition.Thunderstorm -> rain(count = 18, alpha = .42f, slant = .13f)
                WeatherCondition.Sleet -> rain(count = 9, alpha = .34f, slant = .08f)
                WeatherCondition.Squall -> rain(count = 20, alpha = .42f, slant = .38f)
                else -> null
            }
            return ConditionArt(
                rain = rain,
                bolt = if (condition == WeatherCondition.Thunderstorm) boltPath(size) else null,
                funnel = if (condition == WeatherCondition.Tornado) Path() else null,
                stroke = Stroke(width = size.height * .012f, cap = StrokeCap.Round),
                density = density,
            )
        }
    }
}

private fun DrawScope.drawRain(phase: Float, style: RainStyle) {
    val w = size.width
    val h = size.height
    val length = h * if (style.count < DENSE_RAIN) .045f else .065f
    repeat(style.count) { i ->
        // Each drop has its own place across and its own start height, so they fall scattered, not in a line.
        val x = w * (.02f + across(i) * .96f)
        val y = h * ((down(i) + phase * 1.5f) % 1f)
        drawLine(
            color = style.color,
            start = Offset(x, y),
            end = Offset(x - w * style.slant * .08f, y + length),
            strokeWidth = h * .012f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawSnow(phase: Float, count: Int) {
    val w = size.width
    val h = size.height
    repeat(count) { i ->
        val start = down(i)
        val x = w * (.02f + across(i) * .96f) + sin((phase + start) * FULL_TURN) * w * .012f
        val y = h * ((start + phase * .65f) % 1f)
        val radius = h * (.009f + (i % 3) * .0025f)
        drawCircle(SNOW_COLOR, radius, Offset(x, y))
    }
}

private const val LOOP_MILLIS = 7_200

/** Where in the loop a still image is taken: drops and flakes spread over the card, the sun's rays at rest. */
private const val STILL_PHASE = 0f

/** Animates once any of the card shows; a card scrolled or paged fully off screen pauses. */
private const val MIN_VISIBLE_FRACTION = .01f
private const val FULL_TURN = 2f * PI.toFloat()
private const val SUN_RAYS = 8
private const val STARS = 5
private const val FOG_LINES = 4
private const val HAZE_LINES = 3
private const val SQUALL_GUSTS = 3

/** A fog bank's length, as a fraction of the card's width. */
private const val FOG_LENGTH = .45f
private const val UNKNOWN_DOTS = 8
private const val DENSE_RAIN = 12

/*
 * Particle places, 0 to 1 across and down: the R2 sequence, which spreads any number of points evenly over an area
 * without lines or clumps, so every count of drops or flakes looks scattered.
 */
private fun across(index: Int) = (.5f + index * R2_ACROSS) % 1f

private fun down(index: Int) = (.5f + index * R2_DOWN) % 1f

private const val R2_ACROSS = 0.7548777f
private const val R2_DOWN = 0.5698403f

/** Width over height of the card on a phone; wider cards get proportionally more particles. */
private const val PHONE_CARD_ASPECT = 1.7f
private const val MAX_PARTICLE_SPREAD = 2.5f
private const val SNOWFLAKES = 18
private const val SLEET_FLAKES = 9

private val SUN_COLOR = Color(0xFFFFE89A)
private val SUN_RAY_COLOR = SUN_COLOR.copy(alpha = .65f)
private val BRIGHT_STAR = Color.White.copy(alpha = .75f)
private val FAINT_STAR = Color.White.copy(alpha = .42f)
private val MOON_COLOR = Color(0xFFE7F2FF)
private val BOLT_COLOR = Color(0xFFFFE58A).copy(alpha = .9f)
private val SNOW_COLOR = Color.White.copy(alpha = .72f)
private val TEXT_SHADOW_COLOR = Color(0xFF06275C).copy(alpha = .45f)
private val HAZE_SUN_COLOR = Color(0xFFFFE6A6)
