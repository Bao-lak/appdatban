package com.example.appdatban.presentation.home

import app.cash.turbine.test
import com.example.appdatban.MainCoroutineRule
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.repository.RestaurantRepository
import com.example.appdatban.domain.usecase.GetRestaurantsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainRule = MainCoroutineRule()

    private val sample = listOf(
        Restaurant(1, "Madame Lan", "4 Bạch Đằng", "Hải Châu", "https://x.jpg", 4.6)
    )

    @Test
    fun `loadRestaurants populates state with data on success`() = runTest {
        val repo = mockk<RestaurantRepository>()
        coEvery { repo.getRestaurants(null, null) } returns sample
        val vm = HomeViewModel(GetRestaurantsUseCase(repo))

        advanceUntilIdle()

        vm.uiState.test {
            val state = awaitItem()
            assertEquals(sample, state.restaurants)
            assertFalse(state.isLoading)
            assertNull(state.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `loadRestaurants sets error message on failure`() = runTest {
        val repo = mockk<RestaurantRepository>()
        coEvery { repo.getRestaurants(any(), any()) } throws IOException("network down")
        val vm = HomeViewModel(GetRestaurantsUseCase(repo))

        advanceUntilIdle()

        vm.uiState.test {
            val state = awaitItem()
            assertEquals("network down", state.error)
            assertFalse(state.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onDistrictSelected reloads with district filter`() = runTest {
        val repo = mockk<RestaurantRepository>()
        coEvery { repo.getRestaurants(null, null) } returns sample
        coEvery { repo.getRestaurants("Sơn Trà", null) } returns emptyList()
        val vm = HomeViewModel(GetRestaurantsUseCase(repo))
        advanceUntilIdle()

        vm.onDistrictSelected("Sơn Trà")
        advanceUntilIdle()

        vm.uiState.test {
            val state = awaitItem()
            assertEquals("Sơn Trà", state.selectedDistrict)
            assertEquals(emptyList<Restaurant>(), state.restaurants)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
