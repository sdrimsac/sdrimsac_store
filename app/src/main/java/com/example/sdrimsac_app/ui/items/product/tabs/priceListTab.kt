package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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

// Modelo de datos para un item de lista de precios
data class PriceListItem(
    val id: Int,
    val unitMeasure: String,
    val description: String,
    val quantity: String,
    val unitPrice: String,
    val warehouse: String
)

@Composable
fun PriceListTab(state: ProductFormState,
                 onStateChange: (ProductFormState) -> Unit) {
    // Lista de items de precio (máximo 5)
    val priceList = remember(state.priceListItems) {
        mutableStateListOf(*state.priceListItems.toTypedArray()) }
    var showNewItemForm by remember { mutableStateOf(false) }
    // Calcular el próximo ID basado en la lista actual
    val nextId = remember(priceList) {
        (priceList.maxByOrNull { it.id }?.id ?: 0) + 1
    }

    // Sincronizar cambios con el estado global
    LaunchedEffect(priceList) {
        onStateChange(state.copy(priceListItems = priceList.toList()))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Título de la sección
        Text(
            text = "Lista de Precios (${priceList.size}/5)",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Botón para agregar nuevo item (solo si hay menos de 5)
        if (priceList.size < 5) {
            Button(
                onClick = { showNewItemForm = true },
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Agregar Nuevo Precio", color = Color.White)
                }
            }
        }

        // Formulario para nuevo item
        if (showNewItemForm) {
            NewPriceForm(
                onSave = { newItem ->
                    priceList.add(newItem.copy(id = nextId))
                    showNewItemForm = false
                },
                onCancel = { showNewItemForm = false }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Lista de items existentes
        if (priceList.isNotEmpty()) {
            Text(
                text = "Precios Configurados",
                color = Color.Black,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(priceList) { index, item ->
                    PriceListItemCard(
                        item = item,
                        onRemove = { priceList.removeAt(index) }
                    )
                }
            }
        } else {
            // Mensaje cuando no hay items
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay precios configurados",
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun NewPriceForm(
    onSave: (PriceListItem) -> Unit,
    onCancel: () -> Unit
) {
    // Estados para cada campo del formulario
    var unitMeasure by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var unitPrice by remember { mutableStateOf("") }
    var warehouse by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Cabecera del formulario
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Nuevo Precio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                IconButton(onClick = onCancel) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cancelar",
                        tint = Color.Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila: Unidad de Medida y Descripción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Unidad de Medida
                TextFieldWithLabel(
                    value = unitMeasure,
                    onValueChange = { unitMeasure = it },
                    label = "Unidad de Medida",
                    placeholder = "Ej: Unidad",
                    modifier = Modifier.weight(1f)
                )

                // Descripción
                TextFieldWithLabel(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descripción",
                    placeholder = "Descripción breve",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila: Cantidad y Precio Unitario
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cantidad
                TextFieldWithLabel(
                    value = quantity,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            quantity = newValue
                        }
                    },
                    label = "Cantidad",
                    placeholder = "0",
                    modifier = Modifier.weight(1f)
                )

                // Precio Unitario
                TextFieldWithLabel(
                    value = unitPrice,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            unitPrice = newValue
                        }
                    },
                    label = "Precio Unitario",
                    placeholder = "0.00",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fila: Total y Almacén
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Total (calculado automáticamente)
                val quantityVal = quantity.toDoubleOrNull() ?: 0.0
                val unitPriceVal = unitPrice.toDoubleOrNull() ?: 0.0
                val total = quantityVal * unitPriceVal

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Total",
                        color = Color.Black,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(Color.LightGray)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "S/. ${"%.2f".format(total)}",
                            color = Color.Black,
                            fontSize = 16.sp
                        )
                    }
                }

                // Almacén
                TextFieldWithLabel(
                    value = warehouse,
                    onValueChange = { warehouse = it },
                    label = "Almacén",
                    placeholder = "Seleccione almacén",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para guardar
            Button(
                onClick = {
                    // Crear nuevo item con los valores actuales
                    val newItem = PriceListItem(
                        id = 0, // Se asignará un ID al guardar
                        unitMeasure = unitMeasure,
                        description = description,
                        quantity = quantity,
                        unitPrice = unitPrice,
                        warehouse = warehouse
                    )
                    onSave(newItem)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366))
            ) {
                Text("Guardar Precio", color = Color.White)
            }
        }
    }
}

@Composable
fun PriceListItemCard(
    item: PriceListItem,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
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
                    text = "Precio #${item.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Eliminar",
                        tint = Color.Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fila: Unidad de Medida y Descripción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unidad de Medida",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = item.unitMeasure.ifEmpty { "-" },
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Descripción",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = item.description.ifEmpty { "-" },
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            // Fila: Cantidad y Precio Unitario
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cantidad",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = item.quantity.ifEmpty { "0" },
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Precio Unitario",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "S/. ${item.unitPrice.ifEmpty { "0.00" }}",
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            // Fila: Total y Almacén
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Total
                val quantity = item.quantity.toDoubleOrNull() ?: 0.0
                val unitPrice = item.unitPrice.toDoubleOrNull() ?: 0.0
                val total = quantity * unitPrice

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "S/. ${"%.2f".format(total)}",
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Almacén",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = item.warehouse.ifEmpty { "-" },
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}