package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.Warehouse
import com.example.sdrimsac_app.models.WarehouseForm
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta


@Composable
fun WarehouseTab(
    state: ItemsForm,
    onStateChange: (ItemsForm) -> Unit,
    warehouses: List<Warehouse>
) {
    // Efecto para sincronizar el precio de venta general con TODOS los almacenes
    LaunchedEffect(state.sale_unit_price) {
        if (state.sale_unit_price.isNotEmpty()) {
            val currentWarehouseForm = state.warehouseForm?.toMutableList() ?: MutableList(warehouses.size) {
                WarehouseForm(
                    id = warehouses[it].id,
                    description = warehouses[it].description,
                    price = "",
                    stock = ""
                )
            }

            // Actualizar el precio en TODOS los almacenes
            for (index in currentWarehouseForm.indices) {
                currentWarehouseForm[index] = currentWarehouseForm[index].copy(
                    price = state.sale_unit_price
                )
            }

            onStateChange(state.copy(warehouseForm = currentWarehouseForm))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Configuración de Almacenes",
                    color = Color(0xFF003366),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gestione precios y stock por almacén",
                    color = Color(0xFF666666),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF003366).copy(alpha = 0.1f)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                LazyColumn {
                    itemsIndexed(warehouses) { index, warehouse ->
                        val isSelectedWarehouse = warehouse.id.toString() == state.warehouse_id

                        WarehouseItem(
                            description = warehouse.description,
                            price = state.warehouseForm?.getOrNull(index)?.price ?: "",
                            stock = state.warehouseForm?.getOrNull(index)?.stock ?: "",
                            isSelected = isSelectedWarehouse,
                            onPriceChange = { newValue ->
                                val updated = (state.warehouseForm ?: List(warehouses.size) { idx ->
                                    WarehouseForm(
                                        id = warehouses[idx].id,
                                        description = warehouses[idx].description,
                                        price = "",
                                        stock = ""
                                    )
                                }).toMutableList()
                                updated[index] = updated[index].copy(price = newValue)
                                onStateChange(state.copy(warehouseForm = updated))
                            },
                            onStockChange = { newValue ->
                                val updated = (state.warehouseForm ?: List(warehouses.size) { idx ->
                                    WarehouseForm(
                                        id = warehouses[idx].id,
                                        description = warehouses[idx].description,
                                        price = "",
                                        stock = ""
                                    )
                                }).toMutableList()
                                updated[index] = updated[index].copy(stock = newValue)
                                onStateChange(state.copy(warehouseForm = updated))
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            thickness = 2.dp,
                            color = Color(0xFF003366)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WarehouseItem(
    description: String,
    price: String,
    stock: String,
    isSelected: Boolean = false,
    onPriceChange: (String) -> Unit,
    onStockChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Fila para icono y descripción
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warehouse,
                contentDescription = "Información del artículo",
                tint = if (isSelected) Color(0xFF4CAF50) else Color(0xFF003366),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = description + if (isSelected) " (Seleccionado)" else "",
                color = if (isSelected) Color(0xFF4CAF50) else Color(0xFF003366),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 16.sp,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextFieldTarjeta(
                value = price,
                onValueChange = onPriceChange,
                label = "Precio U.",
                placeholder = "0.00",
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
            TextFieldTarjeta(
                value = stock,
                onValueChange = onStockChange,
                label = "Stock Inicial",
                placeholder = "0",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )
        }
    }
}