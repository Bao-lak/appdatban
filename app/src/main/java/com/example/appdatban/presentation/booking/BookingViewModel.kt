package com.example.appdatban.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.model.Booking
import com.example.appdatban.data.model.RestaurantAvailabilityResponse
import com.example.appdatban.data.repository.RestaurantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class BookingFormState(
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val bookingDate: String = "",   // yyyy-MM-dd
    val bookingTime: String = "",   // HH:mm
    val partySize: String = "2",
    val note: String = ""
)

data class BookingUiState(
    val form: BookingFormState = BookingFormState(),
    val isSubmitting: Boolean = false,
    val successId: Int? = null,
    val error: String? = null,
    val isLoadingSeatMap: Boolean = false,
    val seatMap: RestaurantAvailabilityResponse? = null
)

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repository: RestaurantRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState())
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun update(transform: (BookingFormState) -> BookingFormState) {
        _uiState.value = _uiState.value.copy(
            form = transform(_uiState.value.form),
            error = null,
            seatMap = null
        )
    }

    @Suppress("unused")
    fun loadSeatMap(restaurantId: Int) {
        val f = _uiState.value.form
        val size = f.partySize.toIntOrNull()
        if (f.bookingDate.isBlank() || f.bookingTime.isBlank() || size == null || size <= 0) {
            _uiState.value = _uiState.value.copy(error = "Vui lòng chọn ngày, giờ và số lượng khách hợp lệ")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingSeatMap = true, error = null)
            try {
                val resp = repository.getRestaurantAvailability(
                    restaurantId = restaurantId,
                    bookingDate = f.bookingDate,
                    bookingTime = f.bookingTime,
                    partySize = size
                )
                _uiState.value = _uiState.value.copy(
                    isLoadingSeatMap = false,
                    seatMap = resp
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingSeatMap = false,
                    error = e.localizedMessage ?: "Không thể tải sơ đồ bàn"
                )
            }
        }
    }

    fun submit(restaurantId: Int) {
        val f = _uiState.value.form
        val size = f.partySize.toIntOrNull()
        val invalid = f.customerName.isBlank() || f.customerPhone.isBlank() ||
                f.bookingDate.isBlank() || f.bookingTime.isBlank() || size == null || size <= 0
        if (invalid) {
            _uiState.value = _uiState.value.copy(error = "Vui lòng điền đầy đủ thông tin hợp lệ")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, error = null)
            try {
                val userId = userPreferences.sessionFlow.firstOrNull()?.userId
                val resp = repository.createBooking(
                    Booking(
                        userId = userId,
                        restaurantId = restaurantId,
                        customerName = f.customerName.trim(),
                        customerPhone = f.customerPhone.trim(),
                        customerEmail = f.customerEmail.takeIf { it.isNotBlank() },
                        bookingDate = f.bookingDate,
                        bookingTime = f.bookingTime,
                        partySize = size,
                        note = f.note.takeIf { it.isNotBlank() }
                    )
                )
                if (resp.success) {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, successId = resp.bookingId ?: -1)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        error = resp.message ?: "Đặt bàn thất bại"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    error = e.localizedMessage ?: "Lỗi kết nối"
                )
            }
        }
    }
}
