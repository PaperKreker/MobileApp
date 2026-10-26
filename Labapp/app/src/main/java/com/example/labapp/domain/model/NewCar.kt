package com.example.labapp.domain.model

data class NewCar(
    val address: String,
    val year: Int,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val mileage: Int,
    val description: String,
    val photoUris: List<String>
)
