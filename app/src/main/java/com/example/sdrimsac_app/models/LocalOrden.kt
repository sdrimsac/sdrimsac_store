package com.example.sdrimsac_app.models

data class LocalOrden(
    val product: ItemCash,
    val quantity: Int = 1
) {
    val subtotal: Double
        get() = quantity * product.sale_unit_price
}
