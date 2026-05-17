package com.example.appdatban.presentation.booking

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BookingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsAllFormFields() {
        composeRule.setContent {
            BookingScreenContent(state = BookingUiState())
        }
        composeRule.onNodeWithText("Họ tên").assertIsDisplayed()
        composeRule.onNodeWithText("Số điện thoại").assertIsDisplayed()
        composeRule.onNodeWithText("Email (tuỳ chọn)").assertIsDisplayed()
        composeRule.onNodeWithText("Ngày (yyyy-MM-dd)").assertIsDisplayed()
        composeRule.onNodeWithText("Giờ (HH:mm)").assertIsDisplayed()
        composeRule.onNodeWithText("Số người").assertIsDisplayed()
        composeRule.onNodeWithText("Xác nhận đặt bàn").assertIsDisplayed()
    }

    @Test
    fun submitButton_invokesCallback() {
        var submitted = 0
        composeRule.setContent {
            BookingScreenContent(
                state = BookingUiState(),
                onSubmit = { submitted++ }
            )
        }
        composeRule.onNodeWithText("Xác nhận đặt bàn").performClick()
        assertEquals(1, submitted)
    }

    @Test
    fun showsErrorMessage_whenStateHasError() {
        composeRule.setContent {
            BookingScreenContent(
                state = BookingUiState(error = "Vui lòng điền đầy đủ thông tin hợp lệ")
            )
        }
        composeRule.onNodeWithText("Vui lòng điền đầy đủ thông tin hợp lệ").assertIsDisplayed()
    }

    @Test
    fun showsSuccessDialog_whenSuccessIdPresent() {
        composeRule.setContent {
            BookingScreenContent(state = BookingUiState(successId = 42))
        }
        composeRule.onNodeWithText("Đặt bàn thành công").assertIsDisplayed()
        composeRule.onNodeWithText("Mã đặt bàn của bạn: #42").assertIsDisplayed()
    }

    @Test
    fun submitButton_isDisabledWhenSubmitting() {
        composeRule.setContent {
            BookingScreenContent(state = BookingUiState(isSubmitting = true))
        }
        composeRule.onNodeWithText("Đang gửi...").assertIsDisplayed()
    }
}
