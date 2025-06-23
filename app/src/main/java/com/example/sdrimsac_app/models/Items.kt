package com.example.sdrimsac_app.models

data class Items (
    val id: String,
    val description: String,
    val internal_id: String,
    val sale_unit_price: Double,
    val image_url: String? = null

)
