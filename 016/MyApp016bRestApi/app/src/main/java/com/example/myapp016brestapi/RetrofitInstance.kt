package com.example.myapp016brestapi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton – jedna sdílená instance Retrofitu pro celou aplikaci
object RetrofitInstance {

    // Základní adresa serveru – VŽDY musí končit lomítkem "/"
    private const val BASE_URL = "https://v2.jokeapi.dev/"

    // "by lazy" – Retrofit se vytvoří až při prvním použití
    val api: JokeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JokeApiService::class.java)
    }
}
