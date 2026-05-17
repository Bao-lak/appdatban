package com.example.appdatban.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.model.UserBooking
import com.example.appdatban.data.repository.RestaurantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class BookingHistoryUiState(
    val isLoading: Boolean = false,
    val bookings: List<UserBooking> = emptyList(),
    val error: String? = null,
    val cancellingId: Int? = null,
    val message: String? = null
)

@HiltViewModel
class BookingHistoryViewModel @Inject constructor(
    private val repository: RestaurantRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingHistoryUiState())
    val uiState: StateFlow<BookingHistoryUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val userId = userPreferences.sessionFlow.firstOrNull()?.userId
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false, error = "Bạn chưa đăng nhập"
                    )
                    return@launch
                }
                val data = repository.getMyBookings(userId)
                _uiState.value = _uiState.value.copy(isLoading = false, bookings = data)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Không tải được lịch sử"
                )
            }
        }
    }

    fun cancel(bookingId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cancellingId = bookingId, message = null)
            try {
                val userId = userPreferences.sessionFlow.firstOrNull()?.userId
                if (userId == null) {
                    _uiState.value = _uiState.value.copy(cancellingId = null, error = "Bạn chưa đăng nhập")
                    return@launch
                }
                val resp = repository.cancelBooking(bookingId, userId)
                if (resp.success) {
                    _uiState.value = _uiState.value.copy(
                        cancellingId = null,
                        bookings = _uiState.value.bookings.map {
                            if (it.id == bookingId) it.copy(status = "cancelled") else it
                        },
                        message = resp.message ?: "Đã huỷ booking"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        cancellingId = null,
                        error = resp.message ?: "Huỷ thất bại"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    cancellingId = null,
                    error = e.localizedMessage ?: "Lỗi kết nối"
                )
            }
        }
    }

    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
