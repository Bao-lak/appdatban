package com.example.appdatban.data.model

import com.google.gson.annotations.SerializedName

data class Restaurant(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("district") val district: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("tables_count") val tablesCount: Int = 0,
    @SerializedName("description") val description: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("open_time") val openTime: String? = null,
    @SerializedName("close_time") val closeTime: String? = null
)
