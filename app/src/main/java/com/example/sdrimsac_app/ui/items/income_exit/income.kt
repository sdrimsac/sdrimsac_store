package com.example.sdrimsac_app.ui.items.income_exit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun IncomeScreen(navController: NavController) {
    // Estados para los campos
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var almacen by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    var expandedAlmacen by remember { mutableStateOf(false) }

    // Lista de almacenes (puedes reemplazar con datos reales)
    val almacenes = listOf("Almacén Principal", "Almacén Secundario", "Almacén de Productos Terminados", "Almacén de Materias Primas")

    // Sample stock data, replace with actual data as needed
    val stockData = listOf(
        Pair("Almacén Oficina", 10.0),
        Pair("Almacén Principal", 0.0)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        // Encabezado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ingreso",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = "Ingreso",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Campo Producto
            CustomTextField(
                value = producto,
                onValueChange = { producto = it },
                label = "Producto",
                placeholder = "Ingrese el nombre del producto",
                icon = Icons.Default.Inventory
            )

            // Campo Cantidad
            CustomTextField(
                value = cantidad,
                onValueChange = { cantidad = it },
                label = "Cantidad",
                placeholder = "Ingrese la cantidad",
                icon = Icons.Default.Numbers,
                keyboardType = KeyboardType.Number
            )

            // Campo Almacén (Dropdown)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Store,
                            contentDescription = "Almacén",
                            tint = Color(0xFF003366),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Almacén",
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF003366),
                            fontSize = 14.sp
                        )
                    }

                    Box {
                        OutlinedTextField(
                            value = almacen,
                            onValueChange = { },
                            placeholder = { Text("Seleccione un almacén") },
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF003366),
                                unfocusedBorderColor = Color.Gray,
                                focusedLabelColor = Color(0xFF003366)
                            ),
                            trailingIcon = {
                                IconButton(onClick = { expandedAlmacen = !expandedAlmacen }) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        tint = Color(0xFF003366)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(8.dp)
                        )

                        DropdownMenu(
                            expanded = expandedAlmacen,
                            onDismissRequest = { expandedAlmacen = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            almacenes.forEach { almacenOption ->
                                DropdownMenuItem(
                                    text = { Text(almacenOption) },
                                    onClick = {
                                        almacen = almacenOption
                                        expandedAlmacen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Campo Motivo
            CustomTextField(
                value = motivo,
                onValueChange = { motivo = it },
                label = "Motivo",
                placeholder = "Describa el motivo del ingreso",
                icon = Icons.Default.Description,
                maxLines = 3
            )

            // Tabla mejorada
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape = RoundedCornerShape(12.dp))
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(12.dp),
                        spotColor = Color(0x40000000)
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                // Título de la tabla
                Text(
                    text = "Stock en Almacenes",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF003366),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .padding(vertical = 10.dp)
                )

                // Encabezado de la tabla
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF003366), Color(0xFF004C99))
                            ),
                            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                        )
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ALMACÉN",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.5f))
                    )

                    Text(
                        text = "STOCK ACTUAL",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }

                // Filas de datos
                stockData.forEachIndexed { index, (almacen, stock) ->
                    val rowColor = if (index % 2 == 0) Color(0xFFF8F9FA) else Color.White

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowColor)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = almacen,
                            color = Color(0xFF333333),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start
                        )

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(Color(0xFFE0E0E0))
                        )

                        Box(
                            contentAlignment = Alignment.CenterEnd,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Indicador visual de nivel de stock
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Indicador de estado (círculo de color)
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(
                                            color = when {
                                                stock > 50 -> Color(0xFF4CAF50)
                                                stock > 20 -> Color(0xFF2196F3)
                                                else -> Color(0xFFF44336)
                                            },
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))

                                // Valor numérico del stock
                                Text(
                                    text = stock.toString(),
                                    color = Color(0xFF333333),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    // Separador entre filas (excepto después de la última)
                    if (index < stockData.size - 1) {
                        Divider(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFFEEEEEE)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLines: Int = 1
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF003366),
                    fontSize = 14.sp
                )
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color(0xFF003366)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                maxLines = maxLines,
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}
