package com.example.pawpal.domain.repository

import com.example.pawpal.domain.model.Tip

data class TipsResult(
    val items: List<Tip>,
    val fromCache: Boolean = false
)

interface TipsRepository {
    suspend fun getItems(): TipsResult
}
