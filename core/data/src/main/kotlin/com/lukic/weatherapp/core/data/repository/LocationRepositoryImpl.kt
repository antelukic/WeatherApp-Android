package com.lukic.weatherapp.core.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.lukic.weatherapp.core.data.location.isWithinMaxAge
import com.lukic.weatherapp.core.datastore.LastLocationDataSource
import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

internal class LocationRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient,
    private val lastLocationDataSource: LastLocationDataSource,
) : LocationRepository {

    override val lastKnownLocation: Flow<Coordinates?> = lastLocationDataSource.lastLocation

    override suspend fun getCurrentLocation(): DataResult<Coordinates, LocationError> {
        val result = when {
            !hasLocationPermission() -> DataResult.Failure(LocationError.PermissionDenied)
            !isLocationEnabled() -> DataResult.Failure(LocationError.ServicesDisabled)
            else -> requestLocation()
        }
        if (result is DataResult.Success) lastLocationDataSource.setLastLocation(result.data)
        return result
    }

    // The permission is verified by hasLocationPermission() before this is called; SecurityException
    // is still handled in case it is revoked mid-request.
    // Task.await(CancellationTokenSource) cancels the location request together with the coroutine.
    @SuppressLint("MissingPermission")
    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun requestLocation(): DataResult<Coordinates, LocationError> = try {
        val cancellationTokenSource = CancellationTokenSource()
        val location = fusedLocationClient
            .getCurrentLocation(currentLocationRequest, cancellationTokenSource.token)
            .await(cancellationTokenSource)
            ?: fusedLocationClient.lastLocation.await()?.takeIf(::isRecentEnough)
        location
            ?.let { DataResult.Success(Coordinates(latitude = it.latitude, longitude = it.longitude)) }
            ?: DataResult.Failure(LocationError.Unavailable)
    } catch (
        @Suppress("SwallowedException") e: SecurityException,
    ) {
        DataResult.Failure(LocationError.PermissionDenied)
    } catch (
        @Suppress("SwallowedException") e: ApiException,
    ) {
        // e.g. Google Play services missing or out of date.
        DataResult.Failure(LocationError.Unavailable)
    }

    // Only approximate location is declared in the manifest, so it's the only permission that can be granted.
    override fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** A last known location from hours ago could be in another city; better to report it as unavailable. */
    private fun isRecentEnough(location: Location): Boolean = isWithinMaxAge(
        fixElapsedRealtimeNanos = location.elapsedRealtimeNanos,
        nowElapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos(),
        maxAge = LAST_LOCATION_MAX_AGE,
    )

    private fun isLocationEnabled(): Boolean =
        context.getSystemService<LocationManager>()?.let(LocationManagerCompat::isLocationEnabled) == true

    private companion object {
        val currentLocationRequest: CurrentLocationRequest = CurrentLocationRequest.Builder()
            // Balanced priority never turns on GPS, so it finds nothing without Wi-Fi/cell positioning
            // (emulators, Wi-Fi scanning off, poor coverage). The lookup is short and one-shot, and with only
            // the approximate-location permission the result is still coarsened.
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            // A fix up to 5 minutes old is plenty for weather and avoids waking the radio.
            .setMaxUpdateAgeMillis(Duration.ofMinutes(5).toMillis())
            // Never wait indefinitely for a fix; afterwards we fall back to the last known location.
            .setDurationMillis(Duration.ofSeconds(10).toMillis())
            .build()

        /** The last known location (possibly from another app) is only used if it is at most this old. */
        val LAST_LOCATION_MAX_AGE: Duration = Duration.ofHours(1)
    }
}
