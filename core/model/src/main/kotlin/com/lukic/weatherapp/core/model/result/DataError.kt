package com.lukic.weatherapp.core.model.result

/** Marker for every typed error that can be carried by a [DataResult]. */
sealed interface DataError

/** Failures of remote API calls. */
sealed interface NetworkError : DataError {
    /** The device has no usable internet connection. */
    data object NoInternet : NetworkError

    /** The request did not complete in time. */
    data object Timeout : NetworkError

    /** The API key is missing, invalid or revoked (HTTP 401). */
    data object Unauthorized : NetworkError

    /** The requested resource does not exist (HTTP 404). */
    data object NotFound : NetworkError

    /** The API rate limit was exceeded (HTTP 429). */
    data object TooManyRequests : NetworkError

    /** Any other 4xx response. */
    data class Client(val code: Int) : NetworkError

    /** A 5xx response. */
    data class Server(val code: Int) : NetworkError

    /** The response body could not be parsed. */
    data object Serialization : NetworkError

    /** Anything that does not fit the categories above. */
    data object Unknown : NetworkError
}

/** Failures while resolving the device location. */
enum class LocationError : DataError {
    /** The app does not hold a location permission. */
    PermissionDenied,

    /** Location services are switched off on the device. */
    ServicesDisabled,

    /** The device could not determine its location. */
    Unavailable,
}
