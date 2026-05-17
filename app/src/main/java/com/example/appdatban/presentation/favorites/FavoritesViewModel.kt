package com.example.appdatban.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.repository.RestaurantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val isLoading: Boolean = false,
    val restaurants: List<Restaurant> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val prefs: UserPreferences,
    private val repository: RestaurantRepository
) : ViewModel() {

    val favorites: StateFlow<Set<Int>> = prefs.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.favoritesFlow.collectLatest { favoriteIds ->
                if (favoriteIds.isNotEmpty()) {
                    loadFavorites(favoriteIds)
                } else {
                    _uiState.value = FavoritesUiState()
                }
            }
        }
    }

    private fun loadFavorites(favoriteIds: Set<Int>) {
        viewModelScope.launch {
            _uiState.value = FavoritesUiState(isLoading = true)
            try {
                val allRestaurants = repository.getRestaurants()
                val favorites = allRestaurants.filter { it.id in favoriteIds }
                _uiState.value = FavoritesUiState(restaurants = favorites)
            } catch (e: Exception) {
                _uiState.value = FavoritesUiState(error = e.localizedMessage ?: "Lỗi tải dữ liệu")
            }
        }
    }

    fun toggle(restaurantId: Int) {
        viewModelScope.launch { prefs.toggleFavorite(restaurantId) }
    }

}

