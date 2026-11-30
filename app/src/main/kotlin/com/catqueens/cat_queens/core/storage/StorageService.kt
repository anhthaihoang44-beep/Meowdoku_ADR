package com.catqueens.cat_queens.core.storage

import android.content.Context
import android.content.SharedPreferences

interface StorageService {
    fun getString(box: String, key: String, defaultValue: String? = null): String?
    fun putString(box: String, key: String, value: String)
    fun remove(box: String, key: String)
    fun clear(box: String)
}

class SharedPreferencesStorageService(context: Context) : StorageService {
    private val appContext = context.applicationContext

    private fun prefs(box: String): SharedPreferences =
        appContext.getSharedPreferences(box, Context.MODE_PRIVATE)

    override fun getString(box: String, key: String, defaultValue: String?): String? =
        prefs(box).getString(key, defaultValue)

    override fun putString(box: String, key: String, value: String) {
        prefs(box).edit().putString(key, value).apply()
    }

    override fun remove(box: String, key: String) {
        prefs(box).edit().remove(key).apply()
    }

    override fun clear(box: String) {
        prefs(box).edit().clear().apply()
    }
}

class InMemoryStorageService : StorageService {
    private val data = mutableMapOf<String, MutableMap<String, String>>()

    override fun getString(box: String, key: String, defaultValue: String?): String? =
        data[box]?.get(key) ?: defaultValue

    override fun putString(box: String, key: String, value: String) {
        data.getOrPut(box) { mutableMapOf() }[key] = value
    }

    override fun remove(box: String, key: String) {
        data[box]?.remove(key)
    }

    override fun clear(box: String) {
        data[box]?.clear()
    }
}
