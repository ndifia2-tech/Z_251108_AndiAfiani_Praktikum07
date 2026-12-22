package com.veltix.praktikum7

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RisetHubClient {

    private const val BASE_URL =
        "https://api.risethub.web.id/"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }
}
