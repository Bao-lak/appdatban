package com.example.appdatban.domain.usecase

import app.cash.turbine.test
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.repository.RestaurantRepository
import com.example.appdatban.domain.Resource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GetRestaurantsUseCaseTest {

    private val sample = listOf(
        Restaurant(1, "Madame Lan", "4 Bạch Đằng", "Hải Châu", "https://x.jpg", 4.6),
        Restaurant(2, "Bé Mặn", "Sơn Trà", "Sơn Trà", "https://y.jpg", 4.4)
    )

    @Test
    fun `emits Loading then Success when repository returns data`() = runTest {
        val repo = mockk<RestaurantRepository>()
        coEvery { repo.getRestaurants(null, null) } returns sample
        val useCase = GetRestaurantsUseCase(repo)

        useCase().test {
            assertEquals(Resource.Loading, awaitItem())
            assertEquals(Resource.Success(sample), awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `emits Loading then Error when repository throws`() = runTest {
        val repo = mockk<RestaurantRepository>()
        coEvery { repo.getRestaurants(any(), any()) } throws IOException("offline")
        val useCase = GetRestaurantsUseCase(repo)

        useCase("Hải Châu").test {
            assertEquals(Resource.Loading, awaitItem())
            val item = awaitItem()
            assertTrue(item is Resource.Error)
            assertEquals("offline", (item as Resource.Error).message)
            awaitComplete()
        }
    }
}
