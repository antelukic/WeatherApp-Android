package com.lukic.weatherapp.core.network.ktor

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Builds the app's [HttpClient]; shared by production DI and tests (with a mock engine). */
internal fun createHttpClient(engine: HttpClientEngine, json: Json, enableLogging: Boolean): HttpClient =
    HttpClient(engine) {
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout) {
            requestTimeoutMillis = REQUEST_TIMEOUT_MS
            connectTimeoutMillis = CONNECT_TIMEOUT_MS
        }
        if (enableLogging) {
            install(Logging) {
                level = LogLevel.INFO
                logger = object : Logger {
                    override fun log(message: String) {
                        // Never write the API key to logcat.
                        Log.d(LOG_TAG, message.replace(API_KEY_REGEX, "appid=***"))
                    }
                }
            }
        }
    }

private const val LOG_TAG = "WeatherHttp"
private const val REQUEST_TIMEOUT_MS = 15_000L
private const val CONNECT_TIMEOUT_MS = 10_000L
private val API_KEY_REGEX = Regex("appid=[^&\\s]+")
