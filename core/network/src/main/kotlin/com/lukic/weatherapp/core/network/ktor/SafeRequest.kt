package com.lukic.weatherapp.core.network.ktor

import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

/**
 * Performs a GET request and converts every outcome into a [DataResult], so no
 * networking exception escapes the network layer. Coroutine cancellation is rethrown.
 */
internal suspend inline fun <reified T> HttpClient.safeGet(
    url: String,
    crossinline block: HttpRequestBuilder.() -> Unit = {},
): DataResult<T, NetworkError> {
    val response = try {
        get(url) { block() }
    } catch (e: CancellationException) {
        throw e
    } catch (
        @Suppress("TooGenericExceptionCaught") e: Exception,
    ) {
        return DataResult.Failure(e.toNetworkError())
    }
    return response.toDataResult()
}

internal suspend inline fun <reified T> HttpResponse.toDataResult(): DataResult<T, NetworkError> {
    if (!status.isSuccess()) return DataResult.Failure(status.toNetworkError())
    return try {
        DataResult.Success(body<T>())
    } catch (e: CancellationException) {
        throw e
    } catch (
        @Suppress("TooGenericExceptionCaught", "SwallowedException") e: Exception,
    ) {
        DataResult.Failure(NetworkError.Serialization)
    }
}

internal fun Throwable.toNetworkError(): NetworkError = when (this) {
    is HttpRequestTimeoutException, is ConnectTimeoutException, is SocketTimeoutException -> NetworkError.Timeout
    is IOException -> NetworkError.NoInternet
    else -> NetworkError.Unknown
}

internal fun HttpStatusCode.toNetworkError(): NetworkError = when (value) {
    HttpStatusCode.Unauthorized.value -> NetworkError.Unauthorized
    HttpStatusCode.NotFound.value -> NetworkError.NotFound
    HttpStatusCode.TooManyRequests.value -> NetworkError.TooManyRequests
    in CLIENT_ERRORS -> NetworkError.Client(value)
    in SERVER_ERRORS -> NetworkError.Server(value)
    else -> NetworkError.Unknown
}

private val CLIENT_ERRORS = 400..499

private val SERVER_ERRORS = 500..599
