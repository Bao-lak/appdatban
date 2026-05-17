package com.example.appdatban.data.repository

import com.example.appdatban.data.local.UserPreferences
import com.example.appdatban.data.local.UserSession
import com.example.appdatban.data.model.AuthResponse
import com.example.appdatban.data.model.LoginRequest
import com.example.appdatban.data.model.RegisterRequest
import com.example.appdatban.data.remote.ApiService
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences
) {
    val sessionFlow = prefs.sessionFlow

    suspend fun login(email: String, password: String): AuthResponse {
        val resp = runCatching { api.login(LoginRequest(email, password)) }
            .getOrElse { e -> errorResponse(e) }
        if (resp.success) persist(resp)
        return resp
    }

    suspend fun register(fullName: String, email: String, phone: String?, password: String): AuthResponse {
        val resp = runCatching { api.register(RegisterRequest(fullName, email, phone, password)) }
            .getOrElse { e -> errorResponse(e) }
        if (resp.success) persist(resp)
        return resp
    }

    suspend fun logout() {
        prefs.clear()
    }

    private suspend fun persist(resp: AuthResponse) {
        android.util.Log.d("AuthRepository", "Persisting session: userId=${resp.userId}, token=${resp.token?.take(10)}..., role=${resp.role}")
        prefs.save(
            UserSession(
                userId = resp.userId ?: return,
                fullName = resp.fullName.orEmpty(),
                email = resp.email.orEmpty(),
                token = resp.token.orEmpty(),
                role = resp.role ?: "user"
            )
        )
        // Give DataStore a bit more time to persist the data on slow devices
        kotlinx.coroutines.delay(350)
        // Verify saved
        val saved = prefs.sessionFlow.firstOrNull()
        android.util.Log.d("AuthRepository", "Verified saved session: userId=${saved?.userId}, token=${saved?.token?.take(10)}..., role=${saved?.role}")
        if (saved?.token.isNullOrEmpty()) {
            android.util.Log.e("AuthRepository", "❌ Token was NOT saved! Original: ${resp.token?.take(10)}...")
        }
    }

    private fun errorResponse(e: Throwable): AuthResponse {
        val msg = when (e) {
            is HttpException -> e.response()?.errorBody()?.string()
                ?.let { runCatching { com.google.gson.Gson().fromJson(it, AuthResponse::class.java) }.getOrNull()?.message }
                ?: e.message()
            is IOException -> "Không kết nối được tới backend. Kiểm tra IP, Wi‑Fi và đảm bảo server PHP đang chạy."
            else -> e.localizedMessage ?: "Lỗi kết nối"
        }
        return AuthResponse(success = false, message = msg)
    }
}
