package com.lukic.weatherapp.core.network

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.KtorWeatherNetworkDataSource
import com.lukic.weatherapp.core.network.ktor.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KtorWeatherNetworkDataSourceTest {

    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val requests = mutableListOf<HttpRequestData>()

    private fun dataSource(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        KtorWeatherNetworkDataSource(
            httpClient = createHttpClient(
                engine = MockEngine { request ->
                    requests += request
                    handler(request)
                },
                json = Json { ignoreUnknownKeys = true },
                enableLogging = false,
            ),
            apiKey = "test-key",
        )

    @Test
    fun `current weather is requested with coordinates and api key and parsed`() = runTest {
        val result = dataSource { respondJson(CURRENT_WEATHER_JSON) }.getCurrentWeather(coordinates)

        val request = requests.single()
        assertEquals("api.openweathermap.org", request.url.host)
        assertEquals("/data/2.5/weather", request.url.encodedPath)
        assertEquals("43.51", request.url.parameters["lat"])
        assertEquals("16.44", request.url.parameters["lon"])
        assertEquals("test-key", request.url.parameters["appid"])

        val weather = (result as DataResult.Success).data
        assertEquals("Split", weather.name)
        assertEquals(802, weather.conditions.single().id)
        assertEquals(294.15, weather.main.temperature, 0.0)
        assertEquals("HR", weather.sys.country)
        assertEquals(7200, weather.utcOffsetSeconds)
    }

    @Test
    fun `uv index is requested without the api key`() = runTest {
        val result = dataSource { respondJson("""{"ok":true,"now":{"time":"2026-06-15T12:00:00Z","uvi":5.4}}""") }
            .getUvIndex(coordinates)

        assertEquals("currentuvindex.com", requests.single().url.host)
        assertEquals(null, requests.single().url.parameters["appid"])
        assertEquals(5.4, (result as DataResult.Success).data.now.uvi, 0.0)
    }

    @Test
    fun `http status codes map to typed errors`() = runTest {
        val expectations = mapOf(
            HttpStatusCode.Unauthorized to NetworkError.Unauthorized,
            HttpStatusCode.NotFound to NetworkError.NotFound,
            HttpStatusCode.TooManyRequests to NetworkError.TooManyRequests,
            HttpStatusCode.BadRequest to NetworkError.Client(400),
            HttpStatusCode.ServiceUnavailable to NetworkError.Server(503),
        )
        expectations.forEach { (status, expected) ->
            val result = dataSource { respondError(status) }.getCurrentWeather(coordinates)
            assertEquals(DataResult.Failure(expected), result)
        }
    }

    @Test
    fun `malformed body maps to serialization error`() = runTest {
        val result = dataSource { respondJson("""{"unexpected":true}""") }.getCurrentWeather(coordinates)

        assertEquals(DataResult.Failure(NetworkError.Serialization), result)
    }

    @Test
    fun `connection failure maps to no internet`() = runTest {
        val result = dataSource { throw IOException("Unable to resolve host") }.getCurrentWeather(coordinates)

        assertEquals(DataResult.Failure(NetworkError.NoInternet), result)
    }

    @Test
    fun `unexpected exception maps to unknown`() = runTest {
        val result = dataSource { error("boom") }.getCurrentWeather(coordinates)

        assertTrue((result as DataResult.Failure).error is NetworkError.Unknown)
    }

    private fun MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private companion object {
        val CURRENT_WEATHER_JSON = """
            {
              "coord": {"lon": 16.44, "lat": 43.51},
              "weather": [{"id": 802, "main": "Clouds", "description": "scattered clouds", "icon": "03d"}],
              "base": "stations",
              "main": {"temp": 294.15, "feels_like": 293.15, "temp_min": 289.15, "temp_max": 297.15,
                       "pressure": 1013, "humidity": 64},
              "visibility": 10000,
              "wind": {"speed": 4.0, "deg": 320},
              "dt": 1781517600,
              "sys": {"country": "HR", "sunrise": 1781493000, "sunset": 1781548000},
              "timezone": 7200,
              "name": "Split",
              "cod": 200
            }
        """.trimIndent()
    }
}
