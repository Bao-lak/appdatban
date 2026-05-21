package com.example.appdatban.data.repository

import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.model.AdminAddRestaurantRequest
import com.example.appdatban.data.model.AdminAddRestaurantResponse
import com.example.appdatban.data.model.AdminBooking
import com.example.appdatban.data.model.AdminBookingActionResponse
import com.example.appdatban.data.model.AdminRestaurant
import com.example.appdatban.data.model.AdminRestaurantActionRequest
import com.example.appdatban.data.model.AdminRestaurantActionResponse
import com.example.appdatban.data.remote.ApiService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import java.io.File
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import kotlinx.coroutines.withTimeoutOrNull

@Singleton
class AdminRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences
) {

    private suspend fun authHeader(): String {
        // Wait a short time for DataStore to emit a persisted session after login.
        val waitedSession = withTimeoutOrNull(1200) {
            prefs.sessionFlow.first { session -> !session?.token.isNullOrBlank() }
        }

        // Fallback to current snapshot if timeout expires (keeps behavior safe when logged out).
        val session = waitedSession ?: prefs.sessionFlow.firstOrNull()
        val token = session?.token.orEmpty()

        if (token.isBlank()) {
            android.util.Log.e("AdminRepository", "❌ Token is empty after wait. Session: $session")
            throw IllegalStateException("Bạn đã bị đăng xuất. Vui lòng đăng nhập lại.")
        } else {
            android.util.Log.d("AdminRepository", "✅ Using token: ${token.take(10)}... for user ${session?.userId}")
        }
        return "Bearer $token"
    }

    // Expose raw token value (without Bearer) for query param fallback
    private suspend fun rawToken(): String {
        val waitedSession = withTimeoutOrNull(1200) {
            prefs.sessionFlow.first { session -> !session?.token.isNullOrBlank() }
        }
        val session = waitedSession ?: prefs.sessionFlow.firstOrNull()
        val token = session?.token.orEmpty()
        if (token.isBlank()) {
            throw IllegalStateException("Bạn đã bị đăng xuất. Vui lòng đăng nhập lại.")
        }
        return token
    }

    suspend fun addRestaurant(req: AdminAddRestaurantRequest): AdminAddRestaurantResponse {
        return runCatching { api.adminAddRestaurant(authHeader(), rawToken(), req) }
            .getOrElse { e -> AdminAddRestaurantResponse(false, message = errorMessage(e)) }
    }

    suspend fun listBookings(status: String?): Result<List<AdminBooking>> {
        return runCatching<List<AdminBooking>> {
            val response = api.adminListBookings(authHeader(), rawToken(), status)
            if (!response.success) {
                throw IllegalStateException(response.message ?: "Không thể lấy danh sách đơn đặt bàn")
            }
            response.data
        }.recoverCatching { e ->
            throw IllegalStateException(errorMessage(e))
        }
    }

    suspend fun action(bookingId: Int, action: String): AdminBookingActionResponse {
        val body = mapOf("booking_id" to bookingId, "action" to action)
        return runCatching { api.adminBookingAction(authHeader(), rawToken(), body) }
            .getOrElse { e -> AdminBookingActionResponse(false, message = errorMessage(e)) }
    }

    suspend fun listRestaurants(status: String?): Result<List<AdminRestaurant>> {
        // Try once, and if we detect an auth/token-related failure (likely a transient
        // race where DataStore wasn't ready), wait briefly and retry one more time.
        return runCatching<List<AdminRestaurant>> {
            val response = api.adminListRestaurants(authHeader(), rawToken(), status)
            if (!response.success) {
                throw IllegalStateException(response.message ?: "Không thể lấy danh sách nhà hàng")
            }
            response.data
        }.recoverCatching { e ->
            val msg = errorMessage(e)
            // If the error message or exception looks like an auth failure, retry once.
            val isAuthError = msg.contains("Thiếu hoặc sai token") || msg.contains("Token") || (e is HttpException && e.code() == 401)
            if (isAuthError) {
                try {
                    kotlinx.coroutines.delay(300)
                    val response2 = api.adminListRestaurants(authHeader(), rawToken(), status)
                    if (!response2.success) throw IllegalStateException(response2.message ?: "Không thể lấy danh sách nhà hàng")
                    return@recoverCatching response2.data
                } catch (e2: Throwable) {
                    throw IllegalStateException(errorMessage(e2))
                }
            }
            throw IllegalStateException(msg)
        }
    }

    suspend fun updateRestaurant(restaurantId: Int, req: AdminAddRestaurantRequest): AdminRestaurantActionResponse {
        val body = AdminRestaurantActionRequest(
            action = "update",
            restaurantId = restaurantId,
            name = req.name,
            address = req.address,
            district = req.district,
            imageUrl = req.imageUrl,
            tablesCount = req.tablesCount,
            description = req.description,
            phone = req.phone,
            openTime = req.openTime,
            closeTime = req.closeTime
        )
        return runCatching { api.adminRestaurantAction(authHeader(), rawToken(), body) }
            .getOrElse { e -> AdminRestaurantActionResponse(false, message = errorMessage(e)) }
    }

    suspend fun deleteRestaurant(restaurantId: Int): AdminRestaurantActionResponse {
        val body = AdminRestaurantActionRequest(action = "delete", restaurantId = restaurantId)
        return runCatching { api.adminRestaurantAction(authHeader(), rawToken(), body) }
            .getOrElse { e -> AdminRestaurantActionResponse(false, message = errorMessage(e)) }
    }

    suspend fun setRestaurantStatus(restaurantId: Int, status: String): AdminRestaurantActionResponse {
        val body = AdminRestaurantActionRequest(action = "status", restaurantId = restaurantId, status = status)
        return runCatching { api.adminRestaurantAction(authHeader(), rawToken(), body) }
            .getOrElse { e -> AdminRestaurantActionResponse(false, message = errorMessage(e)) }
    }

    suspend fun uploadImage(imageFilePath: String): Result<String> {
        return runCatching {
            val file = File(imageFilePath)
            if (!file.exists()) {
                throw IllegalArgumentException("File không tồn tại: $imageFilePath")
            }

            val requestBody = file.asRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData("image", file.name, requestBody)

            val tokenRaw = try { rawToken() } catch (e: Throwable) { null }
            val resp = api.uploadRestaurantImage(authHeader(), tokenRaw, part)
            if (!resp.success) {
                throw IllegalStateException(resp.message ?: "Upload ảnh thất bại")
            }
            resp.imageUrl ?: throw IllegalStateException("Không nhận được URL ảnh từ server")
        }.recoverCatching { e ->
            val msg = errorMessage(e)
            // If the error message or exception looks like an auth failure, retry once after delay.
            val isAuthError = msg.contains("Token") || msg.contains("đăng xuất") || (e is HttpException && e.code() == 401)
            if (isAuthError) {
                try {
                    kotlinx.coroutines.delay(500)
                    val file = File(imageFilePath)
                    val requestBody = file.asRequestBody("image/jpeg".toMediaType())
                    val part = MultipartBody.Part.createFormData("image", file.name, requestBody)
                    val resp = api.uploadRestaurantImage(authHeader(), try { rawToken() } catch (e: Throwable) { null }, part)
                    if (!resp.success) {
                        throw IllegalStateException(resp.message ?: "Upload ảnh thất bại")
                    }
                    return@recoverCatching resp.imageUrl ?: throw IllegalStateException("Không nhận được URL ảnh từ server")
                } catch (e2: Throwable) {
                    throw IllegalStateException(errorMessage(e2))
                }
            }
            throw IllegalStateException(msg)
        }
    }

    private fun errorMessage(e: Throwable): String = when (e) {
        is HttpException -> e.response()?.errorBody()?.string()
            ?.let { runCatching { com.google.gson.Gson().fromJson(it, Map::class.java)["message"]?.toString() }.getOrNull() }
            ?: e.message()
        else -> e.localizedMessage ?: "Lỗi kết nối"
    }
}
