package com.lukic.weatherapp.core.network

import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.CityNetworkDataSourceImpl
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
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CityNetworkDataSourceImplTest {

    private val requests = mutableListOf<HttpRequestData>()

    private fun dataSource(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        CityNetworkDataSourceImpl(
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
    fun `search is requested with query, limit and api key and parsed`() = runTest {
        val result = dataSource { respondJson(CITIES_JSON) }.searchCities("Vienna")

        val request = requests.single()
        assertEquals("api.openweathermap.org", request.url.host)
        assertEquals("/geo/1.0/direct", request.url.encodedPath)
        assertEquals("Vienna", request.url.parameters["q"])
        assertEquals("5", request.url.parameters["limit"])
        assertEquals("test-key", request.url.parameters["appid"])

        val (austria, virginia) = (result as DataResult.Success).data
        assertEquals("Vienna", austria.name)
        assertEquals("Beč", austria.localNames["hr"])
        assertEquals(48.2083537, austria.latitude, 0.0)
        assertEquals("AT", austria.country)
        assertEquals(null, austria.state)
        assertEquals(emptyMap<String, String>(), virginia.localNames)
        assertEquals("Virginia", virginia.state)
    }

    @Test
    fun `no matches is an empty list`() = runTest {
        val result = dataSource { respondJson("[]") }.searchCities("zzqqxx")

        assertEquals(DataResult.Success(emptyList<Any>()), result)
    }

    @Test
    fun `http errors map to typed errors`() = runTest {
        val result = dataSource { respondError(HttpStatusCode.TooManyRequests) }.searchCities("Vienna")

        assertEquals(DataResult.Failure(NetworkError.TooManyRequests), result)
    }

    private fun MockRequestHandleScope.respondJson(body: String) = respond(
        content = body,
        status = HttpStatusCode.OK,
        headers = headersOf(HttpHeaders.ContentType, "application/json"),
    )

    private companion object {
        val CITIES_JSON = """
            [
              {"name": "Vienna", "local_names": {"de": "Wien", "hr": "Beč"}, "lat": 48.2083537, "lon": 16.3725042,
               "country": "AT"},
              {"name": "Vienna", "lat": 38.9013729, "lon": -77.2651762, "country": "US", "state": "Virginia"}
            ]
        """.trimIndent()
    }
}
