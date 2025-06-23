package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.Warehouse
import com.example.sdrimsac_app.models.WarehouseForm


@Composable
fun WarehouseTab(
    state: ItemsForm,
    onStateChange: (ItemsForm) -> Unit,
    warehouses: List<Warehouse>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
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
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gestione precios y stock por almacén",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    itemsIndexed(warehouses) { index, warehouse ->
                        WarehouseItem(
                            description = warehouse.description,
                            price = state.warehouseForm?.getOrNull(index)?.price ?: "",
                            stock = state.warehouseForm?.getOrNull(index)?.stock ?: "",
                            onPriceChange = { newValue ->
                                val updated = (state.warehouseForm ?: List(warehouses.size) {
                                    WarehouseForm(
                                        0,
                                        "",
                                        "",
                                        ""
                                    )
                                }).toMutableList()
                                updated[index] = updated[index].copy(price = newValue)
                                onStateChange(state.copy(warehouseForm = updated))
                            },
                            onStockChange = { newValue ->
                                val updated = (state.warehouseForm ?: List(warehouses.size) {
                                    WarehouseForm(
                                        0,
                                        "",
                                        "",
                                        ""
                                    )
                                }).toMutableList()
                                updated[index] = updated[index].copy(stock = newValue)
                                onStateChange(state.copy(warehouseForm = updated))
                            }
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun WarehouseItem(
    description: String,
    price: String,
    stock: String,
    onPriceChange: (String) -> Unit,
    onStockChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = description,
            color = Color.Black,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextFieldWithLabel(
                value = price,
                onValueChange = onPriceChange,
                label = "Precio de Venta",
                placeholder = "0.00",
                modifier = Modifier.weight(1f)
            )
            TextFieldWithLabel(
                value = stock,
                onValueChange = onStockChange,
                label = "Stock Inicial",
                placeholder = "0",
                modifier = Modifier.weight(1f)
            )
        }
    }
}
