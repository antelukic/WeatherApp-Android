package com.lukic.weatherapp.feature.widget

import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.ui.R as UiR
import com.lukic.weatherapp.core.ui.countryDisplayName
import com.lukic.weatherapp.core.ui.iconRes
import com.lukic.weatherapp.core.ui.labelRes
import com.lukic.weatherapp.core.ui.weather.weatherCardArtwork
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/** The whole widget: the weather, or why there's none. A tap opens the app with [openApp]. */
@Composable
internal fun WeatherWidgetContent(weather: WidgetWeather, openApp: Intent?) {
    val modifier = GlanceModifier
        .fillMaxSize()
        .appWidgetBackground()
        .cornerRadius(R.dimen.widget_corner_radius)
        .let { if (openApp != null) it.clickable(actionStartActivity(openApp)) else it }
    when (weather) {
        is WidgetWeather.Ready -> ReadyWidget(weather, modifier)
        WidgetWeather.NoLocation -> MessageWidget(R.string.widget_no_location, modifier)
        WidgetWeather.NoLocationAccess -> MessageWidget(R.string.widget_no_location_access, modifier)
    }
}

@Composable
private fun ReadyWidget(weather: WidgetWeather.Ready, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val size = LocalSize.current
    val layout = WidgetLayout.of(size)
    val current = weather.current
    val unit = weather.units.temperature
    val place = current.place(context)
    val condition = context.getString(current.condition.labelRes)
    val high = weather.today?.high?.degrees(context, unit)
    val low = weather.today?.low?.degrees(context, unit)
    val range = if (high != null && low != null) context.getString(R.string.widget_high_low, high, low) else null
    // "Zagreb, 6°C, Clear, High 9°, low 1°": the compact range spelled out for screen readers.
    val spokenRange = if (high != null && low != null) {
        context.getString(UiR.string.weather_forecast_high_low_description, high, low)
    } else {
        null
    }
    val description = listOfNotNull(place, current.temperature.full(context, unit), condition, spokenRange)
        .joinToString(", ")

    Box(modifier = modifier.semantics { contentDescription = description }) {
        Artwork(weather, size)
        Column(modifier = GlanceModifier.fillMaxSize().padding(PADDING)) {
            WhiteText(place, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            weather.updatedAt?.let { updatedAt ->
                WhiteText(
                    text = context.getString(
                        R.string.widget_updated_at,
                        rememberTimeFormatter(current.utcOffset).format(updatedAt),
                    ),
                    fontSize = 12.sp,
                    alpha = SECONDARY_ALPHA,
                )
            }
            Spacer(GlanceModifier.defaultWeight())
            WhiteText(
                text = current.temperature.degrees(context, unit),
                fontSize = if (layout == WidgetLayout.Small) 44.sp else 52.sp,
            )
            if (layout != WidgetLayout.Small) {
                WhiteText(condition, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                range?.let { WhiteText(it, fontSize = 13.sp, alpha = SECONDARY_ALPHA) }
            }
            if (layout == WidgetLayout.Large && weather.hours.isNotEmpty()) {
                Spacer(GlanceModifier.height(12.dp))
                HoursRow(weather.hours, unit, current.utcOffset)
            }
        }
    }
}

/** The hero card's artwork, drawn once for the widget's size. */
@Composable
private fun Artwork(weather: WidgetWeather.Ready, size: DpSize) {
    val context = LocalContext.current
    val condition = weather.current.condition
    val isDay = weather.current.isDay
    val density = context.resources.displayMetrics.density
    val memoryCap = remember { widgetMemoryCapBytes(context) }
    val scale = artworkScale(size, density, memoryCap)
    val width = (size.width.value * scale).roundToInt().coerceAtLeast(1)
    val height = (size.height.value * scale).roundToInt().coerceAtLeast(1)
    val cornerRadius = context.resources.getDimension(R.dimen.widget_corner_radius) / density * scale
    val bitmap = remember(condition, isDay, width, height, cornerRadius) {
        weatherCardArtwork(condition, isDay, width, height, cornerRadius)
    }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        modifier = GlanceModifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
private fun HoursRow(hours: List<HourlyForecast>, unit: TemperatureUnit, utcOffset: ZoneOffset) {
    val context = LocalContext.current
    val formatter = rememberHourFormatter(utcOffset)
    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        hours.forEach { hour ->
            Column(
                modifier = GlanceModifier.defaultWeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WhiteText(formatter.format(hour.time), fontSize = 12.sp, alpha = SECONDARY_ALPHA, center = true)
                Image(
                    provider = ImageProvider(hour.condition.iconRes(hour.isDay)),
                    contentDescription = context.getString(hour.condition.labelRes),
                    modifier = GlanceModifier.size(22.dp).padding(vertical = 2.dp),
                    colorFilter = ColorFilter.tint(ColorProvider(Color.White)),
                )
                WhiteText(hour.temperature.degrees(context, unit), fontSize = 14.sp, center = true)
            }
        }
    }
}

/** Why there's no weather, over the card's plain gradient. */
@Composable
private fun MessageWidget(@StringRes message: Int, modifier: GlanceModifier = GlanceModifier) {
    Box(
        modifier = modifier.background(ImageProvider(R.drawable.widget_background)).padding(PADDING),
        contentAlignment = Alignment.Center,
    ) {
        WhiteText(LocalContext.current.getString(message), fontSize = 14.sp, center = true, maxLines = MESSAGE_LINES)
    }
}

@Composable
private fun WhiteText(
    text: String,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    alpha: Float = 1f,
    center: Boolean = false,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        maxLines = maxLines,
        style = TextStyle(
            color = ColorProvider(Color.White.copy(alpha = alpha)),
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
        ),
    )
}

/** The place's name alone, to fit the small size; the country when the provider gives no name. */
private fun CurrentWeather.place(context: Context): String = locationName.takeIf(String::isNotBlank)
    ?: countryCode?.let(::countryDisplayName)
    ?: context.getString(UiR.string.weather_place_unknown)

/** "21°". */
private fun Temperature.degrees(context: Context, unit: TemperatureUnit): String =
    context.getString(UiR.string.unit_degrees, valueIn(unit).roundToInt())

/** "21°C", for screen readers. */
private fun Temperature.full(context: Context, unit: TemperatureUnit): String = context.getString(
    when (unit) {
        TemperatureUnit.Celsius -> UiR.string.unit_celsius
        TemperatureUnit.Fahrenheit -> UiR.string.unit_fahrenheit
    },
    valueIn(unit).roundToInt(),
)

/** Hours in the location's time, following the 12/24-hour setting: "15:00" or "3 PM". */
@Composable
private fun rememberHourFormatter(utcOffset: ZoneOffset) = rememberFormatter(utcOffset, skeleton12Hour = "ha")

/** Times in the location's time, following the 12/24-hour setting: "14:05" or "2:05 PM". */
@Composable
private fun rememberTimeFormatter(utcOffset: ZoneOffset) = rememberFormatter(utcOffset, skeleton12Hour = "hma")

/**
 * A time formatter in the location's time. In 24-hour time hours and times both read as hours and minutes ("15:00",
 * "14:05"); only the 12-hour forms differ, as [skeleton12Hour].
 */
@Composable
private fun rememberFormatter(utcOffset: ZoneOffset, skeleton12Hour: String): DateTimeFormatter {
    val context = LocalContext.current
    val locale = context.resources.configuration.locales[0]
    val skeleton = if (DateFormat.is24HourFormat(context)) SKELETON_24_HOUR else skeleton12Hour
    // Finding the locale's pattern for a skeleton is slow, so it's done once per widget update.
    return remember(locale, skeleton, utcOffset) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).withZone(utcOffset)
    }
}

private val PADDING = 16.dp

/** Hours and minutes, in the locale's 24-hour form. */
private const val SKELETON_24_HOUR = "Hm"
private const val SECONDARY_ALPHA = .8f

/** Enough for a message in the small size with the largest font. */
private const val MESSAGE_LINES = 4
