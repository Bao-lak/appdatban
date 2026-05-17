package com.example.appdatban.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.repository.RestaurantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = false,
    val restaurant: Restaurant? = null,
    val error: String? = null,
    val isFavorite: Boolean = false
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: RestaurantRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.favoritesFlow.collectLatest { favorites ->
                _uiState.value = _uiState.value.copy(isFavorite = favorites.contains(_uiState.value.restaurant?.id ?: -1))
            }
        }
    }

    fun load(restaurantId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val data = repository.getRestaurantById(restaurantId)
                _uiState.value = _uiState.value.copy(restaurant = data, isLoading = false, error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.localizedMessage ?: "Không tải được nhà hàng", isLoading = false)
            }
        }
    }

    fun toggleFavorite() {
        val restaurantId = _uiState.value.restaurant?.id ?: return
        viewModelScope.launch {
            val newState = userPreferences.toggleFavorite(restaurantId)
            _uiState.value = _uiState.value.copy(isFavorite = newState)
        }
    }
}
