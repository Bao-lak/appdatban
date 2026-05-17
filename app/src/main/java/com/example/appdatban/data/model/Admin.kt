package com.example.appdatban.data.model

import com.google.gson.annotations.SerializedName

data class AdminAddRestaurantRequest(
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("district") val district: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("tables_count") val tablesCount: Int,
    @SerializedName("description") val description: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("open_time") val openTime: String? = null,
    @SerializedName("close_time") val closeTime: String? = null
)

data class AdminAddRestaurantResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("restaurant_id") val restaurantId: Int? = null,
    @SerializedName("message") val message: String? = null
)

data class AdminBooking(
    @SerializedName("id") val id: Int,
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("restaurant_name") val restaurantName: String,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("customer_phone") val customerPhone: String,
    @SerializedName("customer_email") val customerEmail: String? = null,
    @SerializedName("booking_date") val bookingDate: String,
    @SerializedName("booking_time") val bookingTime: String,
    @SerializedName("party_size") val partySize: Int,
    @SerializedName("status") val status: String,
    @SerializedName("note") val note: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AdminBookingActionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("booking_id") val bookingId: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("message") val message: String? = null
)

data class AdminBookingsListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<AdminBooking> = emptyList(),
    @SerializedName("message") val message: String? = null
)

