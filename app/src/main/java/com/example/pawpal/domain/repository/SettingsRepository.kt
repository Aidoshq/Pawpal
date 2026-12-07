package com.example.pawpal.domain.repository

interface SettingsRepository {

    fun getSortAscending(): Boolean

    fun saveSortAscending(ascending: Boolean)
}
