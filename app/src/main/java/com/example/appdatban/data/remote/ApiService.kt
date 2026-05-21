package com.example.appdatban.data.remote

import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.model.AdminAddRestaurantResponse
import com.example.appdatban.data.model.AdminBookingActionResponse
import com.example.appdatban.data.model.AdminBookingsListResponse
import com.example.appdatban.data.model.AdminRestaurantActionRequest
import com.example.appdatban.data.model.AdminRestaurantActionResponse
import com.example.appdatban.data.model.AdminRestaurantsListResponse
import com.example.appdatban.data.model.AuthResponse
import com.example.appdatban.data.model.Booking
import com.example.appdatban.data.model.BookingResponse
import com.example.appdatban.data.model.LoginRequest
import com.example.appdatban.data.model.RegisterRequest
import com.example.appdatban.data.model.RestaurantAvailabilityResponse
import com.example.appdatban.data.model.Restaurant
import com.example.appdatban.data.model.UserBooking
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.Query
import okhttp3.MultipartBody
import com.google.gson.annotations.SerializedName

interface ApiService {

    @GET("restaurants.php")
    suspend fun getRestaurants(
        @Query("district") district: String? = null,
        @Query("q") keyword: String? = null
    ): List<Restaurant>

    @GET("restaurant_detail.php")
    suspend fun getRestaurantById(
        @Query("id") id: Int
    ): Restaurant

    @GET("restaurant_availability.php")
    suspend fun getRestaurantAvailability(
        @Query("restaurant_id") restaurantId: Int,
        @Query("booking_date") bookingDate: String,
        @Query("booking_time") bookingTime: String,
        @Query("party_size") partySize: Int
    ): RestaurantAvailabilityResponse

    @POST("bookings.php")
    suspend fun createBooking(
        @Body booking: Booking
    ): BookingResponse

    @GET("my_bookings.php")
    suspend fun getMyBookings(
        @Query("user_id") userId: Int
    ): List<UserBooking>

    @POST("booking_action.php")
    suspend fun cancelBooking(
        @Body action: Map<String, @JvmSuppressWildcards Any?>
    ): BookingResponse

    @POST("register.php")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("login.php")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("admin_add_restaurant.php")
    suspend fun adminAddRestaurant(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Body body: AdminAddRestaurantRequest
    ): AdminAddRestaurantResponse

    @GET("admin_bookings.php")
    suspend fun adminListBookings(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Query("status") status: String? = null
    ): AdminBookingsListResponse

    @POST("admin_booking_action.php")
    suspend fun adminBookingAction(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Body body: Map<String, @JvmSuppressWildcards Any?>
    ): AdminBookingActionResponse

    @GET("admin_restaurants.php")
    suspend fun adminListRestaurants(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Query("status") status: String? = null
    ): AdminRestaurantsListResponse

    @POST("admin_restaurant_action.php")
    suspend fun adminRestaurantAction(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Body body: AdminRestaurantActionRequest
    ): AdminRestaurantActionResponse

    @Multipart
    @POST("admin_upload_image.php")
    suspend fun uploadRestaurantImage(
        @Header("Authorization") auth: String,
        @Query("token") token: String? = null,
        @Part image: MultipartBody.Part
    ): ImageUploadResponse
}

data class ImageUploadResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("message") val message: String? = null
)

