package com.veltix.praktikum7

object AuthApiClient {

    val api: AuthApi by lazy {
        RisetHubClient.retrofit.create(
            AuthApi::class.java
        )
    }
}
