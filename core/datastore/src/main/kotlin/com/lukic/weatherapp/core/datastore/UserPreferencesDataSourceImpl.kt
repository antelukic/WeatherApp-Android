package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.units.ChosenUnits
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class UserPreferencesDataSourceImpl @Inject constructor(
    private val dataStore: DataStore<UserPreferencesData>,
) : UserPreferencesDataSource {

    override val chosenUnits: Flow<ChosenUnits> = dataStore.dataOrDefault(UserPreferencesData())
        .map { it.chosenUnits() }
        .distinctUntilChanged()

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) {
        dataStore.updateDataOrKeep { data -> data.withChosenUnits(transform(data.chosenUnits())) }
    }
}
