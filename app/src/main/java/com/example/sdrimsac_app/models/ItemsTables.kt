package com.example.sdrimsac_app.models


data class ItemsTables(
    val accounts: List<Account>,
    val affectation_igv_types: List<Affectation_igv_types>,
    val all_commercial_treatments: List<All_commercial_treatment>,
    val attribute_types: List<Attribute_type>,
    val brands: List<Brand>,
    val categoria_madera: List<Category_madera>,
    val categories: List<Categories>,
    //val configuration: List<Configuration>,
    val configuration: Configuration,
    val currency_types: List<Currency_types>,
    val unit_types: List<Unit_types>,
    val warehouses: List<Warehouse>,
    val areas: List<Area>,
)

data class Account(
    val id: String,
    val description: String
)
data class Affectation_igv_types(
    val id: String,
    val active: Int,
    val description: String
)

data class All_commercial_treatment(
    val id: String,
    val description: String
)

data class Attribute_type(
    val id: String,
    val description: String
)

data class Brand(
    val id: Int,
    val name: String
)

data class Category_madera(
    val id: Int,
    val description: String
)
data class Categories(
    val id: Int,
    val name: String
)

data class Configuration(
    //val id: Int,
    //val description: String,
    val include_igv: Double = 0.0,
    val restaurant: Boolean = false,
    val promotions_sell: Boolean = false,
    val purchase_affectation_igv_type_id: String = "",
    val transform_item: Boolean = false,
    val commercial_treatment_items: Boolean = false,
    val series_enabled: Boolean = false,
    val lots_enabled: Boolean = false,
    val color_size_enabled: Boolean = false,
    val show_second_name_external_code: Boolean = false,
    val detraction_type_id: String? = null,
    val detraction: Boolean = false,
    val maderera: Boolean = false,
    val consolidated_quotations: Boolean = false,
    val origin: Boolean = false,
    val price_item_unit_type: Boolean = false,
    val quantity_prices: Boolean = false,
    val unit_type_select_barcode: Boolean = false,
    val warranty_product: Boolean = false,
    val unique_code_unit_types: Boolean = false
)
data class Currency_types(
    val id: String,
    val description: String,
    val symbol: String
)

data class Unit_types(
    val id: String,
    val symbol: String,
    val description: String
)

data class Warehouse(
    val id: Int,
    val description: String
)

data class Area(
    val id: Int,
    val description: String,
    val printer: String? = null
)
