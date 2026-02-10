package com.aurelie.data.remote

import com.aurelie.utils.Constants
import retrofit2.http.GET

interface ApiService {
    @GET(Constants.QUOTE_ENDPOINT)
    suspend fun getRandomQuote(): QuoteModel
}