package com.example.sdrimsac_app.viewModel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateListOf
import com.example.sdrimsac_app.models.LocalOrden


class ShopViewModel : ViewModel() {
    val selectedProducts = mutableStateListOf<LocalOrden>()

    fun setProducts(products: List<LocalOrden>) {
        selectedProducts.clear()
        selectedProducts.addAll(products)
    }

    fun getProducts(): List<LocalOrden> = selectedProducts
}