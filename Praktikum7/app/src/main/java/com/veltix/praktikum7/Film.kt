
package com.veltix.praktikum7

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

data class FilmListData(
    val items: List<Film>,
    val total: Int,
    val limit: Int,
    val offset: Int
)

data class Kategori(
    val id: Int,
    val name: String
)

data class Film(
    val id: Int,
    val title: String,

    @SerializedName("year")
    val year: Int? = null,

    val rating: Double = 0.0,

    @SerializedName("poster_url")
    val posterUrl: String? = null,

    val categories: List<Kategori> = emptyList(),

    val tagline: String? = null,
    val overview: String? = null,
    val runtime: Int? = null
)
