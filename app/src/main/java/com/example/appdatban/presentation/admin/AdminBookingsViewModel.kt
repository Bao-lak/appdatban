package com.example.appdatban.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.model.AdminBooking
import com.example.appdatban.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminBookingsUiState(
    val isLoading: Boolean = false,
    val bookings: List<AdminBooking> = emptyList(),
    val statusFilter: String? = null,
    val error: String? = null,
    val actionMessage: String? = null
)

@HiltViewModel
class AdminBookingsViewModel @Inject constructor(
    private val repo: AdminRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(AdminBookingsUiState())
    val ui: StateFlow<AdminBookingsUiState> = _ui.asStateFlow()

    init { load(null) }

    fun load(status: String?) {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(isLoading = true, statusFilter = status, error = null)
            val res = repo.listBookings(status)
            _ui.value = res.fold(
                onSuccess = { _ui.value.copy(isLoading = false, bookings = it) },
                onFailure = { e ->
                    val errorMsg = e.localizedMessage ?: "Lỗi không xác định"
                    android.util.Log.e("AdminBookingsViewModel", "Load failed: $errorMsg", e)
                    _ui.value.copy(isLoading = false, error = errorMsg)
                }
            )
        }
    }

    fun act(bookingId: Int, action: String) {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(error = null, actionMessage = null)
            val resp = repo.action(bookingId, action)
            if (resp.success) {
                _ui.value = _ui.value.copy(actionMessage = resp.message ?: "Đã cập nhật trạng thái")
                load(_ui.value.statusFilter)
            } else {
                _ui.value = _ui.value.copy(error = resp.message ?: "Cập nhật trạng thái thất bại")
            }
        }
    }

    fun consumeAction() {
        _ui.value = _ui.value.copy(actionMessage = null)
    }
}
