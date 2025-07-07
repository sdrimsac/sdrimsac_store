package com.example.sdrimsac_app.models
import com.example.sdrimsac_app.models.ItemUnitTypes

data class Items (
    val id: String,
    val description: String,
    val internal_id: String,
    val sale_unit_price: Double = 0.0,
    val image_url: String? = null,
)
