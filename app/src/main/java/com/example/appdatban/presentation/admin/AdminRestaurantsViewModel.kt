package com.example.appdatban.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.model.AdminRestaurant
import com.example.appdatban.data.repository.AdminRepository
import com.example.appdatban.data.local.SessionDebugger
import com.example.appdatban.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.first

data class AdminRestaurantsUiState(
    val isLoading: Boolean = false,
    val isMutating: Boolean = false,
    val restaurants: List<AdminRestaurant> = emptyList(),
    val statusFilter: String? = null,
    val error: String? = null,
    val actionMessage: String? = null
)

@HiltViewModel
class AdminRestaurantsViewModel @Inject constructor(
    private val repo: AdminRepository,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _ui = MutableStateFlow(AdminRestaurantsUiState())
    val ui: StateFlow<AdminRestaurantsUiState> = _ui.asStateFlow()

    init {
        // Wait briefly for a valid admin session before loading to avoid sending empty token
        viewModelScope.launch {
            SessionDebugger.logCurrentSession(prefs)

            val session = withTimeoutOrNull(1500) {
                // Wait until a non-null session with token is emitted. This will immediately return
                // if session already exists, or time out after 1.5s otherwise.
                prefs.sessionFlow.first { s -> s?.token?.isNotBlank() == true && s.isAdmin }
            }

            if (session == null) {
                // No admin session available in time: show helpful error and don't call load()
                android.util.Log.e("AdminRestaurantsViewModel", "No admin session available; aborting initial load")
                _ui.value = _ui.value.copy(error = "Thiếu hoặc sai token\nGợi ý: Hãy đăng xuất rồi đăng nhập lại")
            } else {
                load(null)
            }
        }
    }

    fun load(status: String?) {
        viewModelScope.launch {
            // Debug current session before loading
            SessionDebugger.logCurrentSession(prefs)
            
            _ui.value = _ui.value.copy(isLoading = true, statusFilter = status, error = null)
            val res = repo.listRestaurants(status)
            _ui.value = res.fold(
                onSuccess = { 
                    _ui.value.copy(isLoading = false, restaurants = it)
                },
                onFailure = { e ->
                    val errorMsg = e.localizedMessage ?: "Lỗi không xác định"
                    android.util.Log.e("AdminRestaurantsViewModel", "Load failed: $errorMsg", e)
                    _ui.value.copy(isLoading = false, error = errorMsg)
                }
            )
        }
    }

    fun updateRestaurant(restaurantId: Int, req: AdminAddRestaurantRequest) {
        validate(req)?.let {
            _ui.value = _ui.value.copy(error = it)
            return
        }
        viewModelScope.launch {
            _ui.value = _ui.value.copy(isMutating = true, error = null)
            val resp = repo.updateRestaurant(restaurantId, req)
            if (resp.success) {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    actionMessage = resp.message ?: "Đã cập nhật nhà hàng"
                )
                load(_ui.value.statusFilter)
            } else {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    error = resp.message ?: "Cập nhật nhà hàng thất bại"
                )
            }
        }
    }

    fun deleteRestaurant(restaurantId: Int) {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(isMutating = true, error = null)
            val resp = repo.deleteRestaurant(restaurantId)
            if (resp.success) {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    actionMessage = resp.message ?: "Đã xoá nhà hàng"
                )
                load(_ui.value.statusFilter)
            } else {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    error = resp.message ?: "Xoá nhà hàng thất bại"
                )
            }
        }
    }

    fun toggleStatus(restaurantId: Int, currentStatus: String) {
        val next = if (currentStatus == "active") "inactive" else "active"
        viewModelScope.launch {
            _ui.value = _ui.value.copy(isMutating = true, error = null)
            val resp = repo.setRestaurantStatus(restaurantId, next)
            if (resp.success) {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    actionMessage = resp.message ?: "Đã cập nhật trạng thái"
                )
                load(_ui.value.statusFilter)
            } else {
                _ui.value = _ui.value.copy(
                    isMutating = false,
                    error = resp.message ?: "Cập nhật trạng thái thất bại"
                )
            }
        }
    }

    fun consumeAction() {
        _ui.value = _ui.value.copy(actionMessage = null)
    }

    private fun validate(req: AdminAddRestaurantRequest): String? {
        if (req.name.isBlank() || req.address.isBlank() || req.district.isBlank() || req.imageUrl.isBlank()) {
            return "Vui lòng điền tên, địa chỉ, quận và URL ảnh"
        }
        if (req.tablesCount !in 1..30) {
            return "Số lượng bàn phải từ 1 đến 30"
        }
        return null
    }
}
