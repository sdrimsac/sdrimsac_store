package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.ProductFormState
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabel
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabelNumber

// Modelo para los rangos de precios por política
data class PriceRange(
    val id: Int,
    val quantity: String = "",
    val price: String = ""
)

@Composable
fun PricesRangePricePolicyTab(
    state: ProductFormState,
    onStateChange: (ProductFormState) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "Rango de Precios por Política",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (state.priceListItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay políticas de precios configuradas",
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(state.priceListItems) { policy ->
                    PricePolicyRangesCard(
                        policy = policy,
                        onUpdatePolicy = { updatedPolicy ->
                            val updatedList = state.priceListItems.map {
                                if (it.id == updatedPolicy.id) updatedPolicy else it
                            }
                            onStateChange(state.copy(priceListItems = updatedList))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PricePolicyRangesCard(
    policy: PriceListItem,
    onUpdatePolicy: (PriceListItem) -> Unit
) {
    // Estado para los rangos de esta política
    //val ranges = remember { mutableStateOf(policy.priceRanges) }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Título con la descripción de la política
            Text(
                text = policy.description.ifEmpty { "Política sin descripción" },
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF003366),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            // Contador de rangos
            Text(
                text = "Rangos (${policy.priceRanges.size}/5)",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            // Formulario para agregar nuevo rango
            if (policy.priceRanges.size < 5) {
                AddRangeForm(onAddRange = { newRange ->
                    val updatedRanges = policy.priceRanges + newRange
                    onUpdatePolicy(policy.copy(priceRanges = updatedRanges))
                })
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Lista de rangos existentes
            if (policy.priceRanges.isEmpty()) {
                Text(
                    text = "No hay rangos configurados",
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    policy.priceRanges.forEach { range ->
                        RangeItem(
                            range = range,
                            onDelete = {
                                val updatedRanges = policy.priceRanges.filter { it.id != range.id }
                                onUpdatePolicy(policy.copy(priceRanges = updatedRanges))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddRangeForm(onAddRange: (PriceRange) -> Unit) {
    var quantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Campo de cantidad
                TextFieldWithLabelNumber(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = "Cantidad",
                    placeholder = "Ej: 100",
                    modifier = Modifier.weight(1f)
                )

                // Campo de precio
                TextFieldWithLabelNumber(
                    value = price,
                    onValueChange = { price = it },
                    label = "Precio",
                    placeholder = "Ej: 25.99",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para agregar
            Button(
                onClick = {
                    if (quantity.isNotBlank() && price.isNotBlank()) {
                        val newRange = PriceRange(
                            id = System.currentTimeMillis().toInt(), // ID único basado en timestamp
                            quantity = quantity,
                            price = price
                        )
                        onAddRange(newRange)
                        quantity = ""
                        price = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar rango",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar Rango", color = Color.White)
            }
        }
    }
}


@Composable
fun RangeItem(range: PriceRange, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Información del rango
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text("Cantidad:", color = Color.Gray, fontSize = 12.sp)
                    Text(range.quantity, fontWeight = FontWeight.Medium)
                }

                Column {
                    Text("Precio:", color = Color.Gray, fontSize = 12.sp)
                    Text("S/. ${range.price}", fontWeight = FontWeight.Bold)
                }
            }

            // Botón para eliminar
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Eliminar rango",
                    tint = Color.Red
                )
            }
        }
    }
}