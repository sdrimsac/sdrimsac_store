package com.example.sdrimsac_app.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.sdrimsac_app.models.Items
import com.example.sdrimsac_app.models.LocalOrden
import androidx.compose.runtime.setValue

class CashViewModel : ViewModel() {
    val localOrden = mutableStateListOf<LocalOrden>()

    var total by mutableStateOf(0.0)
        private set



    // Añade esta función para actualizar el total
    /*fun updateTotal() {
        total = localOrden.sumOf { it.subtotal }
    }*/

    fun updateTotal() {
        total = localOrden.sumOf { (it.product.sale_unit_price ?: 0.0) * it.quantity }
    }

    // Función para agregar productos
    fun addProduct(product: Items) {
        val existingIndex = localOrden.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val existing = localOrden[existingIndex]
            localOrden[existingIndex] = existing.copy(quantity = existing.quantity + 1)
        } else {
            localOrden.add(LocalOrden(product, 1))
        }
        updateTotal() // Actualiza el total después de agregar
    }

    // Función para actualizar un producto
    fun updateProduct(index: Int, product: LocalOrden) {
        localOrden[index] = product
        updateTotal() // Actualiza el total después de modificar
    }

    // Función para eliminar un producto
    fun removeProduct(index: Int) {
        localOrden.removeAt(index)
        updateTotal() // Actualiza el total después de eliminar
    }

    // Función para limpiar todos los productos
    fun clearAll() {
        localOrden.clear()
        updateTotal() // Actualiza el total después de limpiar
    }
}