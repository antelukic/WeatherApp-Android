package com.lukic.weatherapp.feature.widget

import androidx.lifecycle.ProcessLifecycleOwner
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * The widget's content, following the position the app last got, its cached weather and the chosen units. Also looked
 * at again whenever the app comes and goes: location access may have changed with no new weather to download.
 */
internal class WidgetWeatherSource @Inject constructor(
    private val hasLocationPermission: HasLocationPermissionUseCase,
    private val observeLastKnownLocation: ObserveLastKnownLocationUseCase,
    private val observeWeather: ObserveWeatherUseCase,
    private val observeUnitPreferences: ObserveUnitPreferencesUseCase,
    private val clock: Clock,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(): Flow<WidgetWeather> = combine(
        observeLastKnownLocation().flatMapLatest { coordinates ->
            coordinates?.let { observeWeather(it) } ?: flowOf(null)
        },
        observeUnitPreferences(),
        ProcessLifecycleOwner.get().lifecycle.currentStateFlow,
    ) { weather, units, _ ->
        widgetWeather(hasLocationPermission(), weather, units, clock.instant())
    }.distinctUntilChanged()
}
