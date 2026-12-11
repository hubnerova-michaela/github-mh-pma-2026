package com.example.myapp016brestapi

import retrofit2.http.GET
import retrofit2.http.Path

interface JokeApiService {

    // Místo {category} doplní Retrofit hodnotu parametru (např. "Programming", "Pun", "Misc")
    @GET("joke/{category}?safe-mode&type=twopart")
    suspend fun getJokeByCategory(
        @Path("category") category: String
    ): JokeResponse
}
