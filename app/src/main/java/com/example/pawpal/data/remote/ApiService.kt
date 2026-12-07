package com.example.pawpal.data.remote

import retrofit2.http.GET

data class TipDto(
    val id: Int,
    val animal: String,
    val category: String,
    val title: String,
    val text: String
)

interface ApiService {

    @GET("Aidoshq/Pawpal/final-project/api/pet-tips.json")
    suspend fun getTips(): List<TipDto>
}
