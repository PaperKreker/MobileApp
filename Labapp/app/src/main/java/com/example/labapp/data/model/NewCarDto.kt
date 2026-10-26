package com.example.labapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewCarDto(
    @SerialName("owner_id") val ownerId: String,
    val brand: String,
    val model: String,
    @SerialName("price_per_day") val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val address: String,
    val description: String,
    val year: Int,
    val mileage: Int,
    @SerialName("image_url") val imageUrl: String,
    @SerialName("photo_urls") val photoUrls: List<String>
)
