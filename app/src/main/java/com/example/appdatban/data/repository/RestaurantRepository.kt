package com.example.appdatban.data.repository

import com.example.appdatban.data.local.RestaurantDao
import com.example.appdatban.data.local.toEntity
import com.example.appdatban.data.local.toModel
import com.example.appdatban.data.model.Booking
import com.example.appdatban.data.model.BookingResponse
import com.example.appdatban.data.model.RestaurantAvailabilityResponse
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.model.UserBooking
import com.example.appdatban.data.remote.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestaurantRepository @Inject constructor(
    private val api: ApiService,
    private val dao: RestaurantDao
) {
    suspend fun getRestaurants(district: String? = null, keyword: String? = null): List<Restaurant> {
        return try {
            val remote = api.getRestaurants(district, keyword)
            // chỉ ghi cache khi load đầy đủ (không filter) để tránh xoá dữ liệu khác
            if (district == null && keyword.isNullOrBlank()) {
                dao.clear()
                dao.upsertAll(remote.map { it.toEntity() })
            }
            remote
        } catch (e: Exception) {
            val cached = dao.search(district, keyword?.takeIf { it.isNotBlank() })
            if (cached.isNotEmpty()) cached.map { it.toModel() } else throw e
        }
    }

    suspend fun getRestaurantById(id: Int): Restaurant {
        return try {
            val remote = api.getRestaurantById(id)
            dao.upsertAll(listOf(remote.toEntity()))
            remote
        } catch (e: Exception) {
            dao.getById(id)?.toModel() ?: throw e
        }
    }

    suspend fun createBooking(booking: Booking): BookingResponse =
        api.createBooking(booking)

    suspend fun getRestaurantAvailability(
        restaurantId: Int,
        bookingDate: String,
        bookingTime: String,
        partySize: Int
    ): RestaurantAvailabilityResponse = api.getRestaurantAvailability(
        restaurantId = restaurantId,
        bookingDate = bookingDate,
        bookingTime = bookingTime,
        partySize = partySize
    )

    suspend fun getMyBookings(userId: Int): List<UserBooking> =
        api.getMyBookings(userId)

    suspend fun cancelBooking(bookingId: Int, userId: Int): BookingResponse =
        api.cancelBooking(mapOf("action" to "cancel", "booking_id" to bookingId, "user_id" to userId))

    suspend fun updateBooking(
        bookingId: Int,
        userId: Int,
        bookingDate: String,
        bookingTime: String,
        partySize: Int,
        note: String?
    ): BookingResponse = api.cancelBooking(
        mapOf(
            "action" to "update",
            "booking_id" to bookingId,
            "user_id" to userId,
            "booking_date" to bookingDate,
            "booking_time" to bookingTime,
            "party_size" to partySize,
            "note" to note
        )
    )
}
