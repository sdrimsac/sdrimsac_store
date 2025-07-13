// PriceQuantityRangeTab.kt
package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.ItemPriceRanges
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta


@Composable
fun PriceQuantityRangeTab(
    state: ItemsForm,
    onStateChange: (ItemsForm) -> Unit
) {
    // No usar remember aquí, trabajar directamente con el estado padre
    //val ranges = state.ItemForm.ItemPriceRange
    val ranges = state.item_price_ranges

    // Función para actualizar rangos
    val updateRanges = { newRanges: List<ItemPriceRanges> ->
        onStateChange(state.copy(item_price_ranges = newRanges))
    }

    // Determinar si se puede agregar más rangos
    val canAddMore = ranges.size < 5

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Título de la sección
        Text(
            text = "Rangos de Cantidad y Precio (${ranges.size}/5)",
            color = Color(0xFF003366),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Botón para agregar nuevo rango (si no se ha alcanzado el máximo)
        if (canAddMore) {
            Button(
                onClick = {
                    val newId = (ranges.maxOfOrNull { it.id } ?: 0) + 1
                    //val newRanges = ranges + ItemPriceRange(id = newId)
                    val newRanges = ranges + ItemPriceRanges(
                        id = newId,
                        item_id = 0,
                        quantity_min = "",
                        price = ""
                    )
                    updateRanges(newRanges)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.padding(start = 8.dp))
                    Text("Agregar Nuevo Rango", color = Color.White)
                }
            }
        }

        // Lista de rangos existentes
        if (ranges.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(ranges) { index, range ->
                    PriceQuantityRangeItem(
                        range = range,
                        onQuantityChange = { newValue ->
                            val updatedRanges = ranges.toMutableList()
                            updatedRanges[index] = range.copy(quantity_min = newValue)
                            updateRanges(updatedRanges)
                        },
                        onPriceChange = { newValue ->
                            val updatedRanges = ranges.toMutableList()
                            updatedRanges[index] = range.copy(price = newValue)
                            updateRanges(updatedRanges)
                        },
                        onRemove = {
                            val updatedRanges = ranges.toMutableList()
                            updatedRanges.removeAt(index)
                            updateRanges(updatedRanges)
                        }
                    )
                }
            }
        } else {
            // Mensaje cuando no hay rangos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay rangos configurados",
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun PriceQuantityRangeItem(
    range: ItemPriceRanges,
    onQuantityChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF003366).copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Cabecera con botón de eliminar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Rango #${range.id}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF003366),
                    fontSize = 16.sp
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Eliminar rango",
                        tint = Color.Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila: Cantidad y Precio
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextFieldTarjeta(
                    value = range.quantity_min,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*$"))) {
                            onQuantityChange(newValue)
                        }
                    },
                    label = "Cantidad",
                    placeholder = "Ej: 10",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                TextFieldTarjeta(
                    value = range.price,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            onPriceChange(newValue)
                        }
                    },
                    label = "Precio",
                    placeholder = "0.00",
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        }
    }
}