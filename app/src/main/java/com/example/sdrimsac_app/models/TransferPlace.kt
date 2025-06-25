package com.example.sdrimsac_app.models

data class TransferPlace(
    val item_internal_id: String,
    val item_description: String,
    val warehouse_description: String,
    val quantity: Int,
    val type: Boolean // true para ingreso, false para salida
)