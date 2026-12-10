package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.location.Coordinates
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class LastLocationDataSourceImpl @Inject constructor(private val dataStore: DataStore<LastLocationData>) :
    LastLocationDataSource {

    override val lastLocation: Flow<Coordinates?> =
        dataStore.dataOrDefault(LastLocationData()).map { it.coordinates() }.distinctUntilChanged()

    override suspend fun setLastLocation(coordinates: Coordinates) {
        dataStore.updateDataOrKeep {
            LastLocationData(latitude = coordinates.latitude, longitude = coordinates.longitude)
        }
    }
}
