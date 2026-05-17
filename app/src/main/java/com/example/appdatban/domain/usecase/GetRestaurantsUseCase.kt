package com.example.appdatban.domain.usecase

import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.repository.RestaurantRepository
import com.example.appdatban.domain.Resource
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetRestaurantsUseCase @Inject constructor(
    private val repository: RestaurantRepository
) {
    operator fun invoke(
        district: String? = null,
        keyword: String? = null
    ): Flow<Resource<List<Restaurant>>> = flow {
        emit(Resource.Loading)
        try {
            val data = repository.getRestaurants(district, keyword)
            emit(Resource.Success(data))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Lỗi không xác định"))
        }
    }
}
