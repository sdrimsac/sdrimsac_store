package com.example.sdrimsac_app.models

data class ItemCash (
    val id : Int,
    val item_id: Int,
    val name: String? = null,
    val full_description: String? = null,
    val description: String,
    val currency_type_id: String? = null,
    val internal_id: String,
    val item_code: String? = null,
    val currency_type_symbol: String? = null,
    val sale_unit_price: Double,
    val purchase_unit_price: String? = null,
    val unit_type_id: String? = null,
    val sale_affectation_igv_type_id: String,
    val purchase_affectation_igv_type_id: String? = null,
    val calculate_quantity: Boolean = false,
    val has_igv: Boolean = false,
    val is_set: Boolean = false,
    val is_stock: String? = null,
    val aux_quantity: Int = 1,
    val image_url: String? = null,
    val amount_plastic_bag_taxes: String,
    val brand: String? = null,
    val category: String = "",
    val max_quantity : Double? = null,
    val origin : String? = null,
    val series_enabled : String? = null,
    val max_quantity_description : String? = null,
    val stock : String = "0",
    val lots_enabled : Boolean = false,
    val lots_group : List<Any> = emptyList(),
    val lots : List<Any> = emptyList(),
    val warehouse: List<ItemWarehouse>,
    val attributes : List<Any> = emptyList(),
    val item_unit_types: List<Any> = emptyList(),
)

data class ItemWarehouse(
    val warehouse_id: Int,
    val warehouse_description: String,
    val stock: String,
    val checked: Boolean
)

