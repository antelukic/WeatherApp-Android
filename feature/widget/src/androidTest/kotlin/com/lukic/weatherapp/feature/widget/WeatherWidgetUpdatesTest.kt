package com.lukic.weatherapp.feature.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import java.time.Clock
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherWidgetUpdatesTest {

    private val lastKnownLocation = MutableStateFlow<Coordinates?>(null)
    private val scope = TestScope()
    private lateinit var updates: WeatherWidgetUpdatesImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        val locations = FakeLocationRepository(lastKnownLocation)
        updates = WeatherWidgetUpdatesImpl(
            context = context,
            source = WidgetWeatherSource(
                hasLocationPermission = HasLocationPermissionUseCase(locations),
                observeLastKnownLocation = ObserveLastKnownLocationUseCase(locations),
                observeWeather = ObserveWeatherUseCase(NoWeatherRepository),
                observeUnitPreferences = ObserveUnitPreferencesUseCase(MetricUnitsRepository),
                clock = Clock.systemUTC(),
            ),
            scheduler = WidgetRefreshScheduler(WorkManager.getInstance(context)),
            scope = scope,
        )
    }

    @Test
    fun start_followsTheWeatherForAsLongAsItsScopeLives() {
        updates.start()
        scope.testScheduler.runCurrent()
        assertEquals(1, lastKnownLocation.subscriptionCount.value)

        scope.cancel()
        scope.testScheduler.runCurrent()

        assertEquals(0, lastKnownLocation.subscriptionCount.value)
    }

    private class FakeLocationRepository(override val lastKnownLocation: Flow<Coordinates?>) : LocationRepository {
        override suspend fun getCurrentLocation() = error("Not used by the widget")

        override fun hasLocationPermission() = true
    }

    private object NoWeatherRepository : WeatherRepository {
        override fun observeCurrentWeather(coordinates: Coordinates) = emptyFlow<Nothing>()

        override fun observeForecast(coordinates: Coordinates) = emptyFlow<Nothing>()

        override suspend fun refreshWeather(coordinates: Coordinates, force: Boolean) = error("Not used by the widget")
    }

    private object MetricUnitsRepository : UnitPreferencesRepository {
        override val unitPreferences = MutableStateFlow(UnitPreferences.Metric)

        override val unitSettings: Flow<UnitSettings> = emptyFlow()

        override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) = Unit
    }
}
