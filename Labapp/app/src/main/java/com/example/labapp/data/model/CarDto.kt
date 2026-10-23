package com.example.labapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CarDto(
    val id: Long,
    val brand: String,
    val model: String,
    @SerialName("price_per_day") val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    @SerialName("image_url") val imageUrl: String? = null,
    val address: String = "",
    val description: String = ""
)
