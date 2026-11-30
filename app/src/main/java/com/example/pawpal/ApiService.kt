package com.example.pawpal

import retrofit2.http.GET

data class Quote(
    val id: Int,
    val quote: String,
    val author: String
)

data class QuotesResponse(
    val quotes: List<Quote>
)

interface ApiService {
    @GET("quotes")
    suspend fun getQuotes(): QuotesResponse
}