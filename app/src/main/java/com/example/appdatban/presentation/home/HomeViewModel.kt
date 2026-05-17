package com.example.appdatban.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.domain.Resource
import com.example.appdatban.domain.usecase.GetRestaurantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val restaurants: List<Restaurant> = emptyList(),
    val error: String? = null,
    val selectedDistrict: String? = null,
    val keyword: String = ""
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRestaurantsUseCase: GetRestaurantsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadRestaurants()
    }

    fun onDistrictSelected(district: String?) {
        _uiState.value = _uiState.value.copy(selectedDistrict = district)
        loadRestaurants()
    }

    fun onKeywordChanged(keyword: String) {
        _uiState.value = _uiState.value.copy(keyword = keyword)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadRestaurants()
        }
    }

    fun loadRestaurants() {
        val s = _uiState.value
        viewModelScope.launch {
            getRestaurantsUseCase(s.selectedDistrict, s.keyword.takeIf { it.isNotBlank() })
                .collect { result ->
                    _uiState.value = when (result) {
                        is Resource.Loading -> _uiState.value.copy(isLoading = true, error = null)
                        is Resource.Success -> _uiState.value.copy(
                            isLoading = false,
                            restaurants = result.data,
                            error = null
                        )
                        is Resource.Error -> _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
        }
    }
}
