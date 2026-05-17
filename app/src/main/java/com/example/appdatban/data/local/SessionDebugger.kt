package com.example.appdatban.data.local

import android.util.Log
import kotlinx.coroutines.flow.firstOrNull

/**
 * Helper để debug session token issues
 */
object SessionDebugger {
    suspend fun logCurrentSession(prefs: UserPreferences) {
        val session = prefs.sessionFlow.firstOrNull()
        val tag = "SessionDebug"
        
        if (session == null) {
            Log.e(tag, "❌ Session is NULL!")
        } else {
            Log.d(tag, "✅ Session found:")
            Log.d(tag, "   userId: ${session.userId}")
            Log.d(tag, "   email: ${session.email}")
            Log.d(tag, "   role: ${session.role}")
            Log.d(tag, "   token: ${if (session.token.isBlank()) "❌ EMPTY" else session.token.take(15) + "..."}")
            Log.d(tag, "   isAdmin: ${session.isAdmin}")
        }
    }
}

