package com.example.sdrimsac_app.models

data class Sellers (
    val id: Int,
    val name: String,
    val establishment_description: String,
    val document: String,
    val commission_percentage: Double,
    val user_name: String,
    val created_at: String
)