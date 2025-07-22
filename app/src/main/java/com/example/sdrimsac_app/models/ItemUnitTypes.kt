package com.example.sdrimsac_app.models



data class ItemUnitTypes(
    val id: Int,
    val item_id: String = "",
    val unit_type_id: String = "",
    val description: String = "",
    val quantity_unit: String = "",
    val price1: String = "",
    val price2: String = "",
    val price3: String = "",
    val price_default: String = "1",
    val warehouse_id: String = "",
    val total: String = "",
    val has_promotion: String = "0",
    val qty_min: String = "0.00",
    val qty_max: String = "0.00",
    val qty_free: String = "0.00",
    val unique_code: String = "",
    val itemUnitTypePriceRanges: List<ItemUnitTypePriceRanges> = emptyList()
)