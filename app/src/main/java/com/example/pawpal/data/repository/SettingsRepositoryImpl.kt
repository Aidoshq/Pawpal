package com.example.pawpal.data.repository

import android.content.Context
import com.example.pawpal.domain.repository.SettingsRepository

class SettingsRepositoryImpl(
    context: Context
) : SettingsRepository {

    private val preferences = context.getSharedPreferences(
        "pawpal_settings",
        Context.MODE_PRIVATE
    )

    override fun getSortAscending(): Boolean {
        return preferences.getBoolean(
            "sort_ascending",
            true
        )
    }

    override fun saveSortAscending(ascending: Boolean) {
        preferences.edit()
            .putBoolean("sort_ascending", ascending)
            .apply()
    }
}
