package com.example.appdatban.data.model

import com.google.gson.annotations.SerializedName

data class AdminRestaurant(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("district") val district: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("tables_count") val tablesCount: Int,
    @SerializedName("status") val status: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("open_time") val openTime: String? = null,
    @SerializedName("close_time") val closeTime: String? = null
)

data class AdminRestaurantsListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<AdminRestaurant> = emptyList(),
    @SerializedName("message") val message: String? = null
)

data class AdminRestaurantActionRequest(
    @SerializedName("action") val action: String,
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("name") val name: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("district") val district: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("tables_count") val tablesCount: Int? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("open_time") val openTime: String? = null,
    @SerializedName("close_time") val closeTime: String? = null,
    @SerializedName("status") val status: String? = null
)

data class AdminRestaurantActionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("restaurant_id") val restaurantId: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null
)

