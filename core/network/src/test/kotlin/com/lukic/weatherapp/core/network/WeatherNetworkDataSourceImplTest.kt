package com.lukic.weatherapp.core.network

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSourceImpl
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

class WeatherNetworkDataSourceImplTest {

    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val requests = mutableListOf<HttpRequestData>()

    private fun dataSource(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        WeatherNetworkDataSourceImpl(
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
    fun `forecast is requested with coordinates and api key and parsed`() = runTest {
        val result = dataSource { respondJson(FORECAST_JSON) }.getForecast(coordinates)

        val request = requests.single()
        assertEquals("api.openweathermap.org", request.url.host)
        assertEquals("/data/2.5/forecast", request.url.encodedPath)
        assertEquals("43.51", request.url.parameters["lat"])
        assertEquals("16.44", request.url.parameters["lon"])
        assertEquals("test-key", request.url.parameters["appid"])

        val forecast = (result as DataResult.Success).data
        assertEquals(7200, forecast.city.utcOffsetSeconds)
        assertEquals(2, forecast.entries.size)
        val rainy = forecast.entries.first()
        assertEquals(1781524800, rainy.timeEpochSeconds)
        assertEquals(291.4, rainy.main.temperature, 0.0)
        assertEquals(500, rainy.conditions.single().id)
        assertEquals(0.32, rainy.precipitationProbability, 0.0)
        assertEquals("d", rainy.sys?.partOfDay)
        assertEquals(6.2, rainy.wind?.speed ?: 0.0, 0.0)
        assertEquals(14.5, rainy.wind?.gust ?: 0.0, 0.0)
    }

    @Test
    fun `forecast entry without pop or sys uses defaults`() = runTest {
        val result = dataSource { respondJson(FORECAST_JSON) }.getForecast(coordinates)

        val dry = (result as DataResult.Success).data.entries.last()
        assertEquals(0.0, dry.precipitationProbability, 0.0)
        assertEquals(null, dry.sys)
        assertEquals(null, dry.wind)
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
    fun `uv index includes the hourly readings after now`() = runTest {
        val json = """{"ok":true,"now":{"time":"2026-06-15T12:00:00Z","uvi":5.4},""" +
            """"forecast":[{"time":"2026-06-15T13:00:00Z","uvi":6.1},{"time":"2026-06-15T14:00:00Z","uvi":5.8}]}"""
        val result = dataSource { respondJson(json) }.getUvIndex(coordinates)

        val uv = (result as DataResult.Success).data
        assertEquals("2026-06-15T12:00:00Z", uv.now.time)
        assertEquals(listOf(6.1, 5.8), uv.forecast.map { it.uvi })
        assertEquals("2026-06-15T13:00:00Z", uv.forecast.first().time)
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

    @Test
    fun `the place is requested by reverse geocoding with coordinates and api key and parsed`() = runTest {
        val json = """
            [{"name": "City of Zagreb", "local_names": {"hr": "Grad Zagreb", "en": "City of Zagreb"},
              "lat": 45.8130, "lon": 15.9774, "country": "HR"}]
        """.trimIndent()

        val result = dataSource { respondJson(json) }.getPlace(coordinates)

        val request = requests.single()
        assertEquals("api.openweathermap.org", request.url.host)
        assertEquals("/geo/1.0/reverse", request.url.encodedPath)
        assertEquals("43.51", request.url.parameters["lat"])
        assertEquals("16.44", request.url.parameters["lon"])
        assertEquals("1", request.url.parameters["limit"])
        assertEquals("test-key", request.url.parameters["appid"])

        val place = (result as DataResult.Success).data.single()
        assertEquals("City of Zagreb", place.name)
        assertEquals("Grad Zagreb", place.localNames["hr"])
        assertEquals("HR", place.country)
    }

    @Test
    fun `no place at the coordinates is an empty list`() = runTest {
        assertEquals(DataResult.Success(emptyList<Any>()), dataSource { respondJson("[]") }.getPlace(coordinates))
    }

    private fun MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private companion object {
        val FORECAST_JSON = """
            {
              "cod": "200",
              "cnt": 2,
              "list": [
                {"dt": 1781524800, "main": {"temp": 291.4, "feels_like": 290.9, "humidity": 70},
                 "weather": [{"id": 500, "main": "Rain", "description": "light rain", "icon": "10d"}],
                 "wind": {"speed": 6.2, "deg": 240, "gust": 14.5},
                 "pop": 0.32, "sys": {"pod": "d"}, "dt_txt": "2026-06-15 12:00:00"},
                {"dt": 1781535600, "main": {"temp": 289.0},
                 "weather": [{"id": 800, "main": "Clear", "description": "clear sky", "icon": "01n"}]}
              ],
              "city": {"id": 3190261, "name": "Split", "country": "HR", "timezone": 7200}
            }
        """.trimIndent()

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
