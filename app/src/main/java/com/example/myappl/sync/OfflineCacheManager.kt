package com.example.myappl.sync

import android.content.Context
import android.content.SharedPreferences

/**
 * Módulos 3.1.1.4 y 3.1.2.7:
 * Almacenamiento temporal de datos en el dispositivo móvil cuando no hay conexión y sincronización posterior.
 */
class OfflineCacheManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("sensocesto_offline_cache", Context.MODE_PRIVATE)

    fun cacheOfflineData(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    fun getCachedData(key: String): String? {
        return prefs.getString(key, null)
    }

    fun getPendingQueue(): List<String> {
        val queueStr = prefs.getString("pending_sync_queue", "") ?: ""
        return if (queueStr.isBlank()) emptyList() else queueStr.split("||")
    }

    fun addPendingAction(action: String) {
        val current = getPendingQueue().toMutableList()
        current.add(action)
        prefs.edit().putString("pending_sync_queue", current.joinToString("||")).apply()
    }

    fun clearPendingQueue() {
        prefs.edit().remove("pending_sync_queue").apply()
    }

    fun saveUserSession(isLoggedIn: Boolean, name: String, email: String) {
        prefs.edit()
            .putBoolean("session_logged_in", isLoggedIn)
            .putString("session_name", name)
            .putString("session_email", email)
            .apply()
    }

    fun getSavedSession(): Triple<Boolean, String, String> {
        val loggedIn = prefs.getBoolean("session_logged_in", false)
        val name = prefs.getString("session_name", "Benyi") ?: "Benyi"
        val email = prefs.getString("session_email", "benjamin@sensocesto.app") ?: "benjamin@sensocesto.app"
        return Triple(loggedIn, name, email)
    }

    fun clearSession() {
        prefs.edit()
            .putBoolean("session_logged_in", false)
            .remove("session_name")
            .remove("session_email")
            .apply()
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean("onboarding_completed", completed).apply()
    }

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }
}
