package com.nutrilens.project.storage

import android.content.Context
import android.content.SharedPreferences

actual object KeyValueStore {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.getSharedPreferences("nutrilens_prefs", Context.MODE_PRIVATE)
    }

    private fun prefs(): SharedPreferences {
        return prefs ?: throw IllegalStateException("KeyValueStore not initialized. Call init(context) first.")
    }

    actual fun save(key: String, value: String) {
        prefs().edit().putString(key, value).apply()
    }

    actual fun get(key: String): String? {
        return prefs().getString(key, null)
    }

    actual fun remove(key: String) {
        prefs().edit().remove(key).apply()
    }

    actual fun clear() {
        prefs().edit().clear().apply()
    }
}
