package com.example.sdrimsac_app.ui.items.product.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.sdrimsac_app.models.ItemsForm
import com.example.sdrimsac_app.models.ItemUnitTypes
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.example.sdrimsac_app.models.Unit_types
import com.example.sdrimsac_app.models.Warehouse
import com.example.sdrimsac_app.ui.components.SelectorTarjeta
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta

val gson = Gson()
val newItem = ItemUnitTypes(
    id = 0,
    item_id = "",
    unit_type_id = "",
    quantity_unit = "",
    description = "",
    price1 = "",
    price2 = "",
    price3 = "",
    price_default = "",
    warehouse_id = "",
    total = "",
    has_promotion = "",
    qty_min = "",
    qty_max = "",
    qty_free = "",
    unique_code = ""
)

val jsonObject: JsonObject = gson.toJsonTree(newItem).asJsonObject


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceListTab(
    state: ItemsForm,
    onStateChange: (ItemsForm) -> Unit,
    unit_types: List<Unit_types>,
    warehouses: List<Warehouse>,
    ) {
    var editingItemId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Título de la sección con diseño mejorado
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Lista de Precios",
                        color = Color(0xFF003366),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Configuraciones activas: ${state.item_unit_types.size}/5",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                // Indicador visual del límite
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (state.item_unit_types.size >= 5) Color(0xFFFFEBEE)
                            else Color(0xFFe8eef5)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${state.item_unit_types.size}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (state.item_unit_types.size >= 5) Color.Red else Color(0xFF003366)
                    )
                }
            }
        }

        // Botón para agregar nuevo item (solo si hay menos de 5)
        if (state.item_unit_types.size < 5) {
            Button(
                onClick = {
                    val newId = System.currentTimeMillis().toInt()
                    val newItem = ItemUnitTypes(
                        id = newId,
                        item_id = "",
                        unit_type_id = "",
                        quantity_unit = "",
                        description = "",
                        price1 = "",
                        price2 = "",
                        price3 = "",
                        price_default = "",
                        warehouse_id = "",
                        total = "",
                        has_promotion = "",
                        qty_min = "",
                        qty_max = "",
                        qty_free = "",
                        unique_code = "",
                    )
                    //val updatedList = state.item_unit_types?.toMutableList()
                    //updatedList.add(newItem)
                    //onStateChange(state.copy(item_unit_types = updatedList))

                    val updatedList = state.item_unit_types.toMutableList()
                    updatedList.add(newItem)
                    onStateChange(state.copy(item_unit_types = updatedList))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366)
                ),
                shape = RoundedCornerShape(12.dp)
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
                    Text("Agregar Nueva Lista de Precios", color = Color.White, fontSize = 16.sp)
                }
            }
        }

        // Lista de items existentes
        if (state.item_unit_types.isNotEmpty() == true) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = state.item_unit_types,
                    key = { it.id }
                ) { item ->
                    PriceListItemCard(
                        item = item,
                        itemIndex = state.item_unit_types.indexOf(item) + 1,
                        onEdit = { editingItemId = item.id },
                        onRemove = {
                            val updatedList = state.item_unit_types.filter { it.id != item.id }
                            onStateChange(state.copy(item_unit_types = updatedList))
                            if (editingItemId == item.id) {
                                editingItemId = null
                            }
                        }
                    )
                }
            }
        } else {
            // Mensaje cuando no hay items con diseño mejorado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF003366).copy(alpha = 0.1f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay listas de precios configuradas",
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Presiona el botón para agregar una nueva",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Dialog para editar precio
        editingItemId?.let { id ->
            //val itemToEdit = state.item_unit_types.find { it.id == id }
            val itemToEdit = state.item_unit_types.find { it.id == id }
            if (itemToEdit != null) {
                EditPriceDialog(
                    item = itemToEdit,
                    itemIndex = state.item_unit_types.indexOf(itemToEdit) + 1,
                    onUpdate = { updatedItem ->
                        val updatedList = state.item_unit_types.map { existingItem ->
                            if (existingItem.id == updatedItem.id) {
                                updatedItem
                            } else {
                                existingItem
                            }
                        }
                        onStateChange(state.copy(item_unit_types = updatedList))
                    },
                    onDismiss = {
                        editingItemId = null },
                    unit_types = unit_types,
                    warehouses = warehouses
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPriceDialog(
    item: ItemUnitTypes,
    itemIndex: Int,
    onUpdate: (ItemUnitTypes) -> Unit,
    onDismiss: () -> Unit,
    unit_types: List<Unit_types>,
    warehouses: List<Warehouse>,
) {
    // Estado local independiente para cada diálogo
    var item_id by remember(item.id) { mutableStateOf(item.item_id) }
    //var unit_type_id  by remember(item.id) { mutableStateOf(item.unit_type_id ) }
    var unit_type_id by remember { mutableStateOf(if (item.unit_type_id.isEmpty()) "NIU" else item.unit_type_id) }
    var warehouse_id by remember { mutableStateOf(if (item.warehouse_id.isEmpty()) "1" else item.warehouse_id) }
    var quantity_unit  by remember(item.id) { mutableStateOf(item.quantity_unit ) }
    var description by remember(item.id) { mutableStateOf(item.description) }
    var price1 by remember(item.id) { mutableStateOf(item.price1) }
    var price2 by remember(item.id) { mutableStateOf(item.price2) }
    var price3 by remember(item.id) { mutableStateOf(item.price3) }
    var price_default by remember(item.id) { mutableStateOf(item.price_default) }
    //var warehouse_id by remember(item.id) { mutableStateOf(item.warehouse_id) }
    var total by remember(item.id) { mutableStateOf(item.total) }
    var has_promotion by remember(item.id) { mutableStateOf(item.has_promotion) }
    var qty_min by remember(item.id) { mutableStateOf(item.qty_min) }
    var qty_max by remember(item.id) { mutableStateOf(item.qty_max) }
    var qty_free by remember(item.id) { mutableStateOf(item.qty_free) }
    var unique_code by remember(item.id) { mutableStateOf(item.unique_code) }

//    var expandedUnitType by remember { mutableStateOf(false) }
//    var expandedWarehouse by remember { mutableStateOf(false) }
    val selectedUnitType = unit_types.find { it.id == unit_type_id }
    val selectedWarehouse = warehouses.find { it.id == warehouse_id.toIntOrNull() }




    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.98f)
                .fillMaxHeight(0.9f)
                .padding(vertical = 16.dp, horizontal = 8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Cabecera del formulario con diseño mejorado
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF003366)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Crear Lista de Precios #$itemIndex",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Complete todos los campos necesarios",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Row {
                            // Botón cancelar
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancelar",
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Botón guardar
                            IconButton(
                                onClick = {
                                    val updatedItem = item.copy(
                                        item_id = item_id,
                                        unit_type_id = unit_type_id,
                                        quantity_unit = quantity_unit,
                                        description = description,
                                        price1 = price1,
                                        price2 = price2,
                                        price3 = price3,
                                        price_default = price_default,
                                        warehouse_id = warehouse_id,
                                        total = total,
                                        has_promotion = has_promotion,
                                        qty_min = qty_min,
                                        qty_max = qty_max,
                                        qty_free = qty_free,
                                        unique_code = unique_code

                                    )
                                    onUpdate(updatedItem)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF4CAF50), RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Guardar",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Contenido del formulario con scroll
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp, horizontal = 10.dp)
                ) {
                    // Sección: Información básica
                    Text(
                        text = "Información Básica",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF003366),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // Fila 1: Código de política y Unidad de medida
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextFieldTarjeta(
                            value = unique_code,
                            onValueChange = { newValue -> unique_code = newValue },
                            label = "Código de política",
                            placeholder = "Ej: POL-001",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SelectorTarjeta(
                            label = "Unid. medida",
                            valorSeleccionado = selectedUnitType?.description ?: "Seleccione unidad de medida",
                            opciones = unit_types.map { it.description },
                            onValorSeleccionado = { selectedDescription ->
                                unit_types.firstOrNull { it.description == selectedDescription }?.let { unitType ->
                                    unit_type_id = unitType.id
                                }
                            },
                            icono = Icons.Default.Straighten, // Icono de medida
                            modifier = Modifier
                                .weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextFieldTarjeta(
                            value = description,
                            onValueChange = { newValue -> description = newValue },
                            label = "Descripción",
                            placeholder = "Descripción",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(24.dp))

                    // Sección: Configuración de precios
                    Text(
                        text = "Configuración de Precios",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF003366),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // Fila 3: Cantidad y Precio unitario 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextFieldTarjeta(
                            value = quantity_unit,
                            onValueChange = { newValue -> quantity_unit = newValue },
                            label = "Cantidad",
                            placeholder = "0",
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                        )
                        TextFieldTarjeta(
                            value = price1,
                            onValueChange = { newValue -> price1 = newValue },
                            label = "Precio U. 1",
                            placeholder = "0.00",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Fila 4: Precio unitario 2 y Precio unitario 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextFieldTarjeta(
                            value = price2,
                            onValueChange = { newValue -> price2 = newValue },
                            label = "Precio U. 2",
                            placeholder = "0.00",
                            modifier = Modifier.weight(1f) .padding(end = 8.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                        )
                        TextFieldTarjeta(
                            value = price3,
                            onValueChange = { newValue -> price3 = newValue },
                            label = "Precio U. 3",
                            placeholder = "0.00",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Fila 5: Precio por defecto y Almacén
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextFieldTarjeta(
                            value = price_default,
                            onValueChange = { newValue -> price_default = newValue },
                            label = "Precio por defecto",
                            placeholder = "0.00",
                            modifier = Modifier
                                .weight(1f),
                            singleLine = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        SelectorTarjeta(
                            label = "Almacén",
                            valorSeleccionado = selectedWarehouse?.description ?: "Selecciona almacén",
                            opciones = warehouses.map { it.description },
                            onValorSeleccionado = { selectedDescription ->
                                warehouses.firstOrNull { it.description == selectedDescription }?.let { warehouse ->
                                    warehouse_id = warehouse.id.toString()
                                }
                            },
                            icono = Icons.Default.Store, // Icono de almacén
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Indicador de rangos configurados
                    if (item.itemUnitTypePriceRanges.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Rangos de precios configurados",
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF2E7D32)
                                        )
                                        Text(
                                            text = "${item.itemUnitTypePriceRanges.size} rangos activos",
                                            fontSize = 14.sp,
                                            color = Color(0xFF2E7D32).copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Información adicional sobre el escaneo
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF1976D2),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Escaneo de códigos",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1976D2)
                                )
                                Text(
                                    text = "Puede escanear códigos de barras o QR usando el botón junto al campo de código",
                                    fontSize = 12.sp,
                                    color = Color(0xFF1976D2).copy(alpha = 0.8f),
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PriceListItemCard(
    item: ItemUnitTypes,
    itemIndex: Int,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            hoveredElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF003366).copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Cabecera con botones de editar y eliminar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Número de precio basado en el índice
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF003366)
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "$itemIndex",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Lista de Precios",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003366),
                            fontSize = 18.sp
                        )
                        if (item.unique_code.isNotEmpty()) {
                            Text(
                                text = "Código: ${item.unique_code}",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    // Indicador si tiene rangos configurados
                    if (item.itemUnitTypePriceRanges.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE8F5E9)
                            )
                        ) {
                            Text(
                                text = "${item.itemUnitTypePriceRanges.size} rangos",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }

                Row {
                    // Botón editar
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFE3F2FD), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = Color(0xFF1976D2),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Botón eliminar
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Eliminar",
                            tint = Color.Red,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Contenido de la tarjeta expandido
            if (item.description.isNotEmpty() || item.unit_type_id.isNotEmpty() ||
                item.quantity_unit.isNotEmpty() || item.price_default.isNotEmpty() ||
                item.price1.isNotEmpty() || item.price2.isNotEmpty() ||
                item.price3.isNotEmpty() || item.warehouse_id.isNotEmpty()) {

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color.Gray.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                // Grid de información
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Descripción
                    if (item.description.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Descripción",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = item.description,
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    // Información básica en grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Columna izquierda
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (item.unit_type_id.isNotEmpty()) {
                                InfoCard(
                                    label = "Unidad de medida",
                                    value = item.unit_type_id,
                                    icon = Icons.Default.Info
                                )
                            }

                            if (item.quantity_unit.isNotEmpty()) {
                                InfoCard(
                                    label = "Cantidad",
                                    value = item.quantity_unit,
                                    icon = Icons.Default.ShoppingCart
                                )
                            }

                            if (item.price_default.isNotEmpty()) {
                                PriceCard(
                                    label = "Precio por defecto",
                                    value = item.price_default,
                                    isDefault = true
                                )
                            }


                        }

                        // Columna derecha - Precios
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            if (item.price1.isNotEmpty()) {
                                PriceCard(
                                    label = "Precio 1",
                                    value = item.price1
                                )
                            }

                            if (item.price2.isNotEmpty()) {
                                PriceCard(
                                    label = "Precio 2",
                                    value = item.price2
                                )
                            }

                            if (item.price3.isNotEmpty()) {
                                PriceCard(
                                    label = "Precio 3",
                                    value = item.price3
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (item.warehouse_id.isNotEmpty()) {
                            InfoCard(
                                label = "Almacén",
                                value = item.warehouse_id,
                                icon = Icons.Default.Home
                            )
                        }
                    }
                }
            } else {
                // Si no hay datos, mostrar mensaje
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sin configurar",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Haga clic para editar",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InfoCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column {
                Text(
                    text = label,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = value,
                    color = Color.Black,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun PriceCard(
    label: String,
    value: String,
    isDefault: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDefault) Color(0xFFE8F5E9) else Color(0xFFF9F9F9)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = if (isDefault) Color(0xFF2E7D32) else Color.Gray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    color = if (isDefault) Color(0xFF2E7D32) else Color.Gray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "S/. $value",
                    color = if (isDefault) Color(0xFF2E7D32) else Color.Black,
                    fontSize = 14.sp,
                    fontWeight = if (isDefault) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}