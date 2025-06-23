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
    val id: Int,
    //val description: String,
    val include_igv: Boolean,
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
