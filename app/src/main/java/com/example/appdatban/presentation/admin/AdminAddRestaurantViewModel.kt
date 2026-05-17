package com.example.appdatban.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddRestaurantUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null,
    val isUploadingImage: Boolean = false,
    val selectedImageUrl: String? = null
)

@HiltViewModel
class AdminAddRestaurantViewModel @Inject constructor(
    private val repo: AdminRepository
) : ViewModel() {

    private val _ui = MutableStateFlow(AddRestaurantUiState())
    val ui: StateFlow<AddRestaurantUiState> = _ui.asStateFlow()

    fun submit(req: AdminAddRestaurantRequest) {
        if (req.name.isBlank() || req.address.isBlank() ||
            req.district.isBlank() || req.imageUrl.isBlank()) {
            _ui.value = AddRestaurantUiState(error = "Vui lòng điền tên, địa chỉ, quận và URL ảnh")
            return
        }
        if (req.tablesCount !in 1..30) {
            _ui.value = AddRestaurantUiState(error = "Số lượng bàn phải từ 1 đến 30")
            return
        }
        viewModelScope.launch {
            _ui.value = AddRestaurantUiState(isLoading = true)
            val resp = repo.addRestaurant(req)
            _ui.value = AddRestaurantUiState(
                success = resp.success,
                error = if (!resp.success) resp.message ?: "Thêm nhà hàng thất bại" else null,
                selectedImageUrl = if (resp.success) null else _ui.value.selectedImageUrl
            )
        }
    }

    fun uploadImage(filePath: String) {
        viewModelScope.launch {
            _ui.value = _ui.value.copy(isUploadingImage = true, error = null)
            val res = repo.uploadImage(filePath)
            res.fold(
                onSuccess = { imageUrl ->
                    _ui.value = _ui.value.copy(
                        isUploadingImage = false,
                        selectedImageUrl = imageUrl
                    )
                },
                onFailure = { e ->
                    _ui.value = _ui.value.copy(
                        isUploadingImage = false,
                        error = e.localizedMessage ?: "Upload ảnh thất bại"
                    )
                }
            )
        }
    }

    fun reset() {
        _ui.value = AddRestaurantUiState(selectedImageUrl = null)
    }
}
