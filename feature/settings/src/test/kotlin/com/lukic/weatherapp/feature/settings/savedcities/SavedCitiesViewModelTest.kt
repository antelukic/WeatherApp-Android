package com.lukic.weatherapp.feature.settings.savedcities

import com.lukic.weatherapp.core.domain.usecase.MoveSavedCityUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.RemoveSavedCityUseCase
import com.lukic.weatherapp.core.domain.usecase.RestoreSavedCityUseCase
import com.lukic.weatherapp.core.testing.FakeSavedCityRepository
import com.lukic.weatherapp.core.testing.MainDispatcherRule
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.split
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.vienna
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.zagreb
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class SavedCitiesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeSavedCityRepository().apply { savedCities.value = listOf(vienna, split, zagreb) }

    // Created inside each test, after MainDispatcherRule installed the test Main dispatcher.
    private fun TestScope.viewModel() = SavedCitiesViewModel(
        observeSavedCities = ObserveSavedCitiesUseCase(repository),
        removeSavedCity = RemoveSavedCityUseCase(repository),
        restoreSavedCity = RestoreSavedCityUseCase(repository),
        moveSavedCity = MoveSavedCityUseCase(repository),
    ).also { viewModel ->
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun `shows the saved cities in order`() = runTest {
        assertEquals(SavedCitiesUiState.Success(listOf(vienna, split, zagreb)), viewModel().uiState.value)
    }

    @Test
    fun `removing a city stores it and offers to undo`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SavedCitiesAction.Remove(split))

        assertEquals(listOf(vienna, zagreb), repository.savedCities.value)
        assertEquals(
            SavedCitiesUiState.Success(listOf(vienna, zagreb), removed = RemovedCity(split, index = 1)),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `undo puts the city back at its old place`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SavedCitiesAction.Remove(split))

        viewModel.onAction(SavedCitiesAction.Undo)

        assertEquals(SavedCitiesUiState.Success(listOf(vienna, split, zagreb)), viewModel.uiState.value)
    }

    @Test
    fun `only the last removal can be undone`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SavedCitiesAction.Remove(vienna))
        viewModel.onAction(SavedCitiesAction.Remove(zagreb))

        viewModel.onAction(SavedCitiesAction.Undo)
        viewModel.onAction(SavedCitiesAction.Undo)

        assertEquals(listOf(split, zagreb), repository.savedCities.value)
    }

    @Test
    fun `a dismissed undo can't be used any more`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SavedCitiesAction.Remove(split))

        viewModel.onAction(SavedCitiesAction.DismissUndo)
        viewModel.onAction(SavedCitiesAction.Undo)

        assertEquals(SavedCitiesUiState.Success(listOf(vienna, zagreb)), viewModel.uiState.value)
    }

    @Test
    fun `moving a city stores the new order`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SavedCitiesAction.Move(zagreb, toIndex = 0))

        assertEquals(SavedCitiesUiState.Success(listOf(zagreb, vienna, split)), viewModel.uiState.value)
    }
}
