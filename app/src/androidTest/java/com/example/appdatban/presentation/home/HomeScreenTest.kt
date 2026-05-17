package com.example.appdatban.presentation.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.appdatban.data.model.Restaurant
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sample = listOf(
        Restaurant(1, "Madame Lan", "4 Bạch Đằng", "Hải Châu", "https://x.jpg", 4.6),
        Restaurant(2, "Bé Mặn", "Mỹ Khê", "Sơn Trà", "https://y.jpg", 4.4)
    )

    @Test
    fun showsRestaurantList_whenStateHasData() {
        composeRule.setContent {
            HomeScreenContent(state = HomeUiState(restaurants = sample))
        }
        composeRule.onNodeWithText("Madame Lan").assertIsDisplayed()
        composeRule.onNodeWithText("Bé Mặn").assertIsDisplayed()
    }

    @Test
    fun showsEmptyMessage_whenListIsEmpty() {
        composeRule.setContent {
            HomeScreenContent(state = HomeUiState(restaurants = emptyList()))
        }
        composeRule.onNodeWithText("Chưa có nhà hàng nào.").assertIsDisplayed()
    }

    @Test
    fun showsErrorAndRetry_whenErrorPresent() {
        var retried = 0
        composeRule.setContent {
            HomeScreenContent(
                state = HomeUiState(error = "Mất kết nối"),
                onRetry = { retried++ }
            )
        }
        composeRule.onNodeWithText("Mất kết nối").assertIsDisplayed()
        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(1, retried)
    }

    @Test
    fun typingKeyword_invokesCallback() {
        var typed = ""
        composeRule.setContent {
            HomeScreenContent(
                state = HomeUiState(restaurants = sample),
                onKeywordChange = { typed = it }
            )
        }
        composeRule.onNodeWithText("Tìm theo tên nhà hàng...").performTextInput("Madame")
        assertEquals("Madame", typed)
    }
}
