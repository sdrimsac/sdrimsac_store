package com.example.sdrimsac_app.models


data class ResponseItemsTables(
    val success: Boolean,
    val data: ResponseItemsCashTables
)

data class ResponseItemsCashTables(
    val items: List<ItemCash>?,
    val affectation_types: List<Affectation_igv_types>?
)

