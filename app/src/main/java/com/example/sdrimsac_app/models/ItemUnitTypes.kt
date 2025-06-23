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
    val price_default: String = "",
    val warehouse_id: String = "",
    val total: String = "",
    val has_promotion: String = "",
    val qty_min: String = "",
    val qty_max: String = "",
    val qty_free: String = "",
    val unique_code: String = "",
    val itemUnitTypePriceRanges: List<ItemUnitTypePriceRanges> = emptyList()
)