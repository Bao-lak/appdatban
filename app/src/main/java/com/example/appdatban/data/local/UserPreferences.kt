package com.example.appdatban.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

data class UserSession(
    val userId: Int,
    val fullName: String,
    val email: String,
    val token: String,
    val role: String = "user"
) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
}

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val USER_ID = intPreferencesKey("user_id")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val TOKEN = stringPreferencesKey("token")
        val ROLE = stringPreferencesKey("role")
        val FAVORITES = stringPreferencesKey("favorites")
    }

    val sessionFlow: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.USER_ID] ?: return@map null
        val token = prefs[Keys.TOKEN] ?: return@map null
        UserSession(
            userId = id,
            fullName = prefs[Keys.FULL_NAME].orEmpty(),
            email = prefs[Keys.EMAIL].orEmpty(),
            token = token,
            role = prefs[Keys.ROLE] ?: "user"
        )
    }

    /**
     * Favorites are stored as a comma-separated list of restaurant IDs in the DataStore.
     */
    val favoritesFlow: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FAVORITES].orEmpty()
        if (raw.isBlank()) emptySet() else raw.split(',').mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun addFavorite(restaurantId: Int) {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.FAVORITES].orEmpty()
            val set = if (raw.isBlank()) mutableSetOf<Int>() else raw.split(',').mapNotNull { it.toIntOrNull() }.toMutableSet()
            set.add(restaurantId)
            prefs[Keys.FAVORITES] = set.joinToString(",")
        }
    }

    suspend fun removeFavorite(restaurantId: Int) {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.FAVORITES].orEmpty()
            val set = if (raw.isBlank()) mutableSetOf<Int>() else raw.split(',').mapNotNull { it.toIntOrNull() }.toMutableSet()
            set.remove(restaurantId)
            prefs[Keys.FAVORITES] = set.joinToString(",")
        }
    }

    suspend fun toggleFavorite(restaurantId: Int): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.FAVORITES].orEmpty()
            val set = if (raw.isBlank()) mutableSetOf<Int>() else raw.split(',').mapNotNull { it.toIntOrNull() }.toMutableSet()
            if (set.contains(restaurantId)) { set.remove(restaurantId); added = false } else { set.add(restaurantId); added = true }
            prefs[Keys.FAVORITES] = set.joinToString(",")
        }
        return added
    }

    suspend fun save(session: UserSession) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.FULL_NAME] = session.fullName
            prefs[Keys.EMAIL] = session.email
            prefs[Keys.TOKEN] = session.token
            prefs[Keys.ROLE] = session.role
        }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
