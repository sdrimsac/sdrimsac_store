package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel

// Modelo de datos para representar un almacén
data class Warehouse(
    val id: Int,
    val name: String,
    val salePrice: String = "",
    val initialStock: String = ""
)

@Composable
fun WarehouseTab( state: ProductFormState,
                  onStateChange: (ProductFormState) -> Unit) {
    // Lista observable de almacenes
    val warehouses = remember {
        mutableStateListOf(
            Warehouse(1, "Almacén Principal"),
            Warehouse(2, "Almacén Secundario"),
            Warehouse(3, "Bodega Norte"),
            Warehouse(4, "Bodega Sur"),
            Warehouse(5, "Depósito Central")
        )
    }

    // Estado local basado en el estado del padre
    val localWarehouses = remember(state.warehouses) {
        mutableStateListOf(*state.warehouses.toTypedArray())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Configuración de Almacenes",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Lista de almacenes con sus campos
        LazyColumn {
            itemsIndexed(warehouses) { index, warehouse ->
                WarehouseItem(
                    warehouse = warehouse,
                    onSalePriceChange = { newValue ->
                        warehouses[index] = warehouse.copy(salePrice = newValue)
                    },
                    onInitialStockChange = { newValue ->
                        warehouses[index] = warehouse.copy(initialStock = newValue)
                    }
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        // Espacio final para permitir desplazamiento
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun WarehouseItem(
    warehouse: Warehouse,
    onSalePriceChange: (String) -> Unit,
    onInitialStockChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Nombre del almacén (no editable)
        Text(
            text = warehouse.name,
            color = Color.Black,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Fila: Precio de Venta y Stock Inicial
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Precio de Venta
            TextFieldWithLabel(
                value = warehouse.salePrice,
                onValueChange = onSalePriceChange,
                label = "Precio de Venta",
                placeholder = "0.00",
                modifier = Modifier.weight(1f)
            )

            // Stock Inicial
            TextFieldWithLabel(
                value = warehouse.initialStock,
                onValueChange = onInitialStockChange,
                label = "Stock Inicial",
                placeholder = "0",
                modifier = Modifier.weight(1f)
            )
        }
    }
}