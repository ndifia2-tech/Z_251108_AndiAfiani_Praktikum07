package com.veltix.praktikum7

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("v1/auth/member/register")
    fun registerMember(
        @Body request: RegisterRequest
    ): Call<JsonObject>

    @POST("v1/auth/member/login")
    fun loginMember(
        @Body request: LoginRequest
    ): Call<JsonObject>

}
