package com.example.appdatban.di

import android.content.Context
import com.example.appdatban.BuildConfig
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.appdatban.data.local.AppDatabase
import com.example.appdatban.data.local.RestaurantDao
import com.example.appdatban.data.remote.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    private const val EMULATOR_BASE_URL = "http://10.0.2.2/backend/"
    private const val GENYMOTION_BASE_URL = "http://10.0.3.2/backend/"

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE restaurants ADD COLUMN tables_count INTEGER NOT NULL DEFAULT 0")
        }
    }

    // Determine base URL at runtime so we can support emulator and a real device on the
    // same LAN. Replace API_BASE_URL in gradle.properties / local Gradle properties if your PC changes address.
    private fun runtimeBaseUrl(): String {
        val fp = android.os.Build.FINGERPRINT ?: ""
        val url = when {
            // Android Studio emulator (default)
            fp.contains("generic", ignoreCase = true) || fp.contains("sdk", ignoreCase = true) -> EMULATOR_BASE_URL
            // Genymotion
            fp.contains("vbox", ignoreCase = true) || fp.contains("genymotion", ignoreCase = true) -> GENYMOTION_BASE_URL
            // Real device / other environment -> use configured LAN IP
            else -> BuildConfig.API_BASE_URL
        }
        return if (url.endsWith("/")) url else "$url/"
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val debugInterceptor = okhttp3.Interceptor { chain ->
            val request = chain.request()
            val authHeader = request.header("Authorization") ?: "MISSING"
            android.util.Log.d("OkHttp", "→ ${request.method} ${request.url}")
            android.util.Log.d("OkHttp", "  Authorization: ${if (authHeader == "MISSING") "❌ MISSING!" else authHeader.take(20) + "..."}")
            
            val response = chain.proceed(request)
            android.util.Log.d("OkHttp", "← Response: ${response.code}")
            response
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(debugInterceptor)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(runtimeBaseUrl())
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService =
        retrofit.create(ApiService::class.java)

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "appdatban.db")
            .addMigrations(MIGRATION_1_2)
            .build()

    @Provides
    fun provideRestaurantDao(db: AppDatabase): RestaurantDao = db.restaurantDao()
}
