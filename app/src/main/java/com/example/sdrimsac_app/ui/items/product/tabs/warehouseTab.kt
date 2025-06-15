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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel

// Modelo de datos para representar un almacén
data class Warehouse(
    val id: Int,
    val name: String,
    val salePrice: String = "",
    val initialStock: String = "",
    val location: String = "",
    val isActive: Boolean = true
)

@Composable
fun WarehouseTab(
    state: ProductFormState,
    onStateChange: (ProductFormState) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Cabecera mejorada con información adicional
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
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
                }

                // Indicador de almacenes configurados
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF003366).copy(alpha = 0.1f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${state.warehouses.count { it.salePrice.isNotEmpty() || it.initialStock.isNotEmpty() }} / ${state.warehouses.size}",
                        color = Color(0xFF003366),
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Lista de almacenes mejorada
        if (state.warehouses.isEmpty()) {
            EmptyWarehouseState()
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(state.warehouses) { index, warehouse ->
                    WarehouseItem(
                        warehouse = warehouse,
                        index = index + 1,
                        onSalePriceChange = { newValue ->
                            val updatedWarehouses = state.warehouses.toMutableList()
                            updatedWarehouses[index] = warehouse.copy(salePrice = newValue)
                            onStateChange(state.copy(warehouses = updatedWarehouses))
                        },
                        onInitialStockChange = { newValue ->
                            val updatedWarehouses = state.warehouses.toMutableList()
                            updatedWarehouses[index] = warehouse.copy(initialStock = newValue)
                            onStateChange(state.copy(warehouses = updatedWarehouses))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WarehouseItem(
    warehouse: Warehouse,
    index: Int,
    onSalePriceChange: (String) -> Unit,
    onInitialStockChange: (String) -> Unit
) {
    //var isExpanded by remember { mutableStateOf(false) }
    val hasData = warehouse.salePrice.isNotEmpty() || warehouse.initialStock.isNotEmpty()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = if (hasData) Color(0xFFF0F7FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (hasData) 4.dp else 2.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Cabecera del almacén
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ícono del almacén con número
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (hasData) Color(0xFF003366) else Color(0xFFE0E0E0)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = warehouse.name,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (hasData) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                if (warehouse.salePrice.isNotEmpty()) {
                                    Chip(
                                        text = "S/. ${warehouse.salePrice}",
                                        icon = Icons.Default.PriceCheck,
                                        backgroundColor = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                        textColor = Color(0xFF2E7D32)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                if (warehouse.initialStock.isNotEmpty()) {
                                    Chip(
                                        text = "${warehouse.initialStock} und",
                                        icon = Icons.Default.Inventory2,
                                        backgroundColor = Color(0xFF2196F3).copy(alpha = 0.1f),
                                        textColor = Color(0xFF1976D2)
                                    )
                                }
                            }
                        }
                    }
                }

                // Indicador de estado
                if (hasData) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Configurado",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Circle,
                        contentDescription = "Por configurar",
                        tint = Color.Gray.copy(alpha = 0.3f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campos de entrada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Precio de Venta",
                            fontSize = 14.sp,
                            color = Color(0xFF1a1a1a),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    OutlinedTextField(
                        value = warehouse.salePrice,
                        onValueChange = { newValue ->
                            if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                                onSalePriceChange(newValue)
                            }
                        },
                        placeholder = { Text("0.00", fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF4CAF50),
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        leadingIcon = {
                            Text(
                                text = "S/.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory,
                            contentDescription = null,
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Stock Inicial",
                            fontSize = 14.sp,
                            color = Color(0xFF1a1a1a),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    OutlinedTextField(
                        value = warehouse.initialStock,
                        onValueChange = { newValue ->
                            if (newValue.matches(Regex("^\\d*$"))) {
                                onInitialStockChange(newValue)
                            }
                        },
                        placeholder = { Text("0", fontSize = 14.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2196F3),
                            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )
                }
            }

            // Información adicional (si hay datos)
            if (hasData) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF003366).copy(alpha = 0.05f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Última actualización: Ahora",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Activo",
                            fontSize = 12.sp,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Chip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    textColor: Color
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                color = textColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun EmptyWarehouseState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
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
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Store,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No hay almacenes configurados",
                color = Color.Gray,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Configure los almacenes en el sistema principal",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}