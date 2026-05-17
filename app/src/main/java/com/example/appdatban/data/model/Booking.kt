package com.example.appdatban.data.model

import com.google.gson.annotations.SerializedName

data class Booking(
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("customer_name") val customerName: String,
    @SerializedName("customer_phone") val customerPhone: String,
    @SerializedName("customer_email") val customerEmail: String? = null,
    @SerializedName("booking_date") val bookingDate: String, // yyyy-MM-dd
    @SerializedName("booking_time") val bookingTime: String, // HH:mm
    @SerializedName("party_size") val partySize: Int,
    @SerializedName("note") val note: String? = null
)

data class BookingResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("booking_id") val bookingId: Int? = null,
    @SerializedName("message") val message: String? = null
)

data class UserBooking(
    @SerializedName("id") val id: Int,
    @SerializedName("restaurant_id") val restaurantId: Int,
    @SerializedName("restaurant_name") val restaurantName: String,
    @SerializedName("booking_date") val bookingDate: String,
    @SerializedName("booking_time") val bookingTime: String,
    @SerializedName("party_size") val partySize: Int,
    @SerializedName("status") val status: String,
    @SerializedName("note") val note: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
