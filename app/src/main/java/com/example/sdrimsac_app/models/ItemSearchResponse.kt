package com.example.sdrimsac_app.models


data class ItemSearchResponse (
    val success: Boolean,
    val data: ItemsData
)

data class ItemsData(
    val items: List<ItemCash>
)