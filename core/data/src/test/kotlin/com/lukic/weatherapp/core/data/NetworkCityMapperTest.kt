package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.mapper.asExternalModel
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.network.model.NetworkCity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkCityMapperTest {

    private val vienna = NetworkCity(
        name = "Vienna",
        localNames = mapOf("de" to "Wien", "hr" to "Beč", "fr" to " "),
        latitude = 48.21,
        longitude = 16.37,
        country = "AT",
        state = null,
    )

    @Test
    fun `uses the name in the requested language`() {
        val city = vienna.asExternalModel(language = "hr")

        assertEquals("Beč", city.name)
        assertEquals("AT", city.countryCode)
        assertEquals(Coordinates(latitude = 48.21, longitude = 16.37), city.coordinates)
    }

    @Test
    fun `falls back to the default name when the language is missing or blank`() {
        assertEquals("Vienna", vienna.asExternalModel(language = "ja").name)
        assertEquals("Vienna", vienna.asExternalModel(language = "fr").name)
    }

    @Test
    fun `blank state and country map to null`() {
        val city = vienna.copy(state = " ", country = "").asExternalModel(language = "en")

        assertNull(city.state)
        assertNull(city.countryCode)
    }
}
