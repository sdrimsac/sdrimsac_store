package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.ui.items.product.TextFieldWithLabelNumber
import com.example.sdrimsac_app.models.ItemUnitTypes
import com.example.sdrimsac_app.models.ItemUnitTypePriceRanges
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue


@Composable
fun PricesRangePricePolicyTab(
    state: ItemUnitTypes?,
    onStateChange: (ItemUnitTypes) -> Unit,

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

        if (state?.itemUnitTypePriceRanges?.isEmpty() == true) {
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
                items(state?.itemUnitTypePriceRanges ?: emptyList()) { range ->
                    RangeItem(
                        range = range,
                        onDelete = {
                            val updatedList = state?.itemUnitTypePriceRanges?.filter { it.id != range.id } ?: emptyList()
                            if (state != null) {
                                onStateChange(state.copy(itemUnitTypePriceRanges = updatedList))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PricePolicyRangesCard(
    policy: ItemUnitTypes,
    onUpdatePolicy: (ItemUnitTypes) -> Unit
) {
    // Estado para los rangos de esta política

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
                text = "Política sin descripción",
                //text = policy.price.ifEmpty { "Política sin descripción" }
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF003366),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            // Contador de rangos
            Text(
                text = "Rangos (${policy.itemUnitTypePriceRanges.size}/5)",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            // Formulario para agregar nuevo rango
            if (policy.itemUnitTypePriceRanges.size < 5) {
                AddRangeForm(onAddRange = { newRange ->
                    val updatedRanges = policy.itemUnitTypePriceRanges + newRange
                    onUpdatePolicy(policy.copy(itemUnitTypePriceRanges = updatedRanges))
                })
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Lista de rangos existentes
            if (policy.itemUnitTypePriceRanges.isEmpty()) {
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
                    policy.itemUnitTypePriceRanges.forEach { range ->
                        RangeItem(
                            range = range,
                            onDelete = {
                                val updatedRanges = policy.itemUnitTypePriceRanges.filter { it.id != range.id }
                                onUpdatePolicy(policy.copy(itemUnitTypePriceRanges = updatedRanges))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddRangeForm(onAddRange: (ItemUnitTypePriceRanges) -> Unit) {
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
                        val newRange = ItemUnitTypePriceRanges(
                            id = System.currentTimeMillis().toInt(),
                            unit_type_id = "1",// ID único basado en timestamp
                            quantity_min = quantity.toDouble(),
                            price = price.toDouble()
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
fun RangeItem(range: ItemUnitTypePriceRanges, onDelete: () -> Unit) {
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
                    Text(range.quantity_min.toString(), fontWeight = FontWeight.Medium)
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