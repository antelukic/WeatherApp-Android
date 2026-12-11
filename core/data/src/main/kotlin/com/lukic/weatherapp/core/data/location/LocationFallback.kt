package com.lukic.weatherapp.core.data.location

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError

/**
 * Looks up the location with [precise], and with [approximate] if that request is refused while the app still has
 * location access: Google Play services from before 2021 refuse a high-accuracy request from apps that only hold
 * approximate access, where newer versions answer it with an approximate position.
 *
 * A refusal is a [SecurityException] from [locate]; with access gone it means the permission was revoked.
 */
internal suspend fun <Request> locateFallingBackToApproximate(
    precise: Request,
    approximate: Request,
    hasLocationPermission: () -> Boolean,
    locate: suspend (Request) -> Coordinates?,
): DataResult<Coordinates, LocationError> = try {
    locate(precise).asResult()
} catch (
    @Suppress("SwallowedException") e: SecurityException,
) {
    if (hasLocationPermission()) {
        locateOrDenied(approximate, locate)
    } else {
        DataResult.Failure(LocationError.PermissionDenied)
    }
}

private suspend fun <Request> locateOrDenied(
    request: Request,
    locate: suspend (Request) -> Coordinates?,
): DataResult<Coordinates, LocationError> = try {
    locate(request).asResult()
} catch (
    @Suppress("SwallowedException") e: SecurityException,
) {
    DataResult.Failure(LocationError.PermissionDenied)
}

private fun Coordinates?.asResult(): DataResult<Coordinates, LocationError> =
    this?.let { DataResult.Success(it) } ?: DataResult.Failure(LocationError.Unavailable)
