package com.example.sdrimsac_app.ui.reports.kardex

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxHeight

// Data class para los datos del Kardex
data class KardexTransaction(
    val id: Int,
    val tipoTransaccion: String,
    val usuario: String,
    val fechaHora: String,
    val cantidad: Int,
    val isEntrada: Boolean // true para entrada, false para salida
)

@Composable
fun KardexScreen(navController: NavController) {
    // Estados para los campos del buscador
    var searchProduct by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var selectedEstablishment by remember { mutableStateOf("Seleccionar establecimiento") }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    // Estado para controlar si el filtro está expandido o colapsado
    var isFilterExpanded by remember { mutableStateOf(false) }

    // Lista de establecimientos (puedes reemplazar con datos reales)
    val establishments = listOf(
        "Establecimiento Principal",
        "Sucursal Norte",
        "Sucursal Sur",
        "Almacén Central",
        "Tienda Online"
    )

    // Datos de ejemplo para el Kardex (reemplazar con datos reales)
    val kardexTransactions = listOf(
        KardexTransaction(1, "Compra", "Juan Pérez", "15/12/2023 - 10:30 AM", 50, true),
        KardexTransaction(2, "Venta", "María García", "15/12/2023 - 11:45 AM", 25, false),
        KardexTransaction(3, "Ajuste Inventario", "Carlos López", "15/12/2023 - 02:15 PM", 10, true),
        KardexTransaction(4, "Venta", "Ana Rodríguez", "15/12/2023 - 03:30 PM", 15, false),
        KardexTransaction(5, "Devolución", "Luis Martín", "15/12/2023 - 04:20 PM", 5, true),
        KardexTransaction(6, "Venta", "Sofia Hernández", "15/12/2023 - 05:10 PM", 30, false),
        KardexTransaction(7, "Compra", "Diego Torres", "16/12/2023 - 09:00 AM", 100, true),
        KardexTransaction(8, "Transferencia", "Elena Ruiz", "16/12/2023 - 10:15 AM", 20, false)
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

            // Contenedor para título e icono juntos
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Kardex",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.kardex),
                    contentDescription = "Inventario",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Card del buscador
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Encabezado del filtro (siempre visible y clickeable)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isFilterExpanded = !isFilterExpanded },
                        color = Color(0xFF003366),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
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
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Buscar",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Filtros de Búsqueda",
                                    style = TextStyle(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }

                            Icon(
                                imageVector = if (isFilterExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = if (isFilterExpanded) "Ocultar filtros" else "Mostrar filtros",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // Contenido del filtro (desplegable)
                    AnimatedVisibility(
                        visible = isFilterExpanded,
                        enter = expandVertically() + slideInVertically(),
                        exit = shrinkVertically() + slideOutVertically()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Campo de búsqueda de producto
                            Text(
                                text = "Producto",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF666666)
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = searchProduct,
                                onValueChange = { searchProduct = it },
                                placeholder = { Text("Buscar producto...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                shape = RoundedCornerShape(8.dp),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Buscar producto",
                                        tint = Color(0xFF666666)
                                    )
                                }
                            )

                            // Row para las fechas
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Fecha de inicio
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fecha de Inicio",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF666666)
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    OutlinedTextField(
                                        value = startDate,
                                        onValueChange = { startDate = it },
                                        placeholder = { Text("dd/mm/yyyy") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "Seleccionar fecha",
                                                tint = Color(0xFF666666),
                                                modifier = Modifier.clickable {
                                                    // Aquí puedes agregar la lógica para abrir un DatePicker
                                                }
                                            )
                                        }
                                    )
                                }

                                // Fecha final
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fecha Final",
                                        style = TextStyle(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF666666)
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    OutlinedTextField(
                                        value = endDate,
                                        onValueChange = { endDate = it },
                                        placeholder = { Text("dd/mm/yyyy") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = "Seleccionar fecha",
                                                tint = Color(0xFF666666),
                                                modifier = Modifier.clickable {
                                                    // Aquí puedes agregar la lógica para abrir un DatePicker
                                                }
                                            )
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Dropdown para establecimiento
                            Text(
                                text = "Establecimiento",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF666666)
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Box {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isDropdownExpanded = true },
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        Color(0xFF666666)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = selectedEstablishment,
                                            color = if (selectedEstablishment == "Seleccionar establecimiento")
                                                Color(0xFF999999) else Color(0xFF333333)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Expandir",
                                            tint = Color(0xFF666666)
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = isDropdownExpanded,
                                    onDismissRequest = { isDropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    establishments.forEach { establishment ->
                                        DropdownMenuItem(
                                            text = { Text(establishment) },
                                            onClick = {
                                                selectedEstablishment = establishment
                                                isDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Botones de acción
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Botón Limpiar
                                Button(
                                    onClick = {
                                        searchProduct = ""
                                        startDate = ""
                                        endDate = ""
                                        selectedEstablishment = "Seleccionar establecimiento"
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF666666)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Limpiar", color = Color.White)
                                }

                                // Botón Buscar
                                Button(
                                    onClick = {
                                        // Aquí puedes agregar la lógica de búsqueda
                                        // Por ejemplo, llamar a una función que filtre los datos
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF003366)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Buscar", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card de resultados con lista
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Encabezado de resultados
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF003366),
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(id = R.drawable.kardex),
                                contentDescription = "Resultados",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Movimientos del Kardex",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${kardexTransactions.size} registros",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }

                    // Lista de transacciones
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight() // Altura fija para la lista
                    ) {
                        items(kardexTransactions) { transaction ->
                            KardexTransactionItem(transaction = transaction)
                            if (transaction != kardexTransactions.last()) {
                                Divider(
                                    color = Color(0xFFE0E0E0),
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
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
fun KardexTransactionItem(transaction: KardexTransaction) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icono de entrada/salida
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (transaction.isEntrada)
                        Color(0xFF4CAF50).copy(alpha = 0.1f)
                    else
                        Color(0xFFF44336).copy(alpha = 0.1f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (transaction.isEntrada) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                contentDescription = if (transaction.isEntrada) "Entrada" else "Salida",
                tint = if (transaction.isEntrada) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Información de la transacción
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Tipo de transacción
            Text(
                text = transaction.tipoTransaccion,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Usuario
            Text(
                text = "Usuario: ${transaction.usuario}",
                style = TextStyle(
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Fecha y hora
            Text(
                text = transaction.fechaHora,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF999999)
                )
            )
        }

        // Cantidad y tipo de movimiento
        Column(
            horizontalAlignment = Alignment.End
        ) {
            // Cantidad
            Text(
                text = "${transaction.cantidad}",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (transaction.isEntrada) Color(0xFF4CAF50) else Color(0xFFF44336)
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Etiqueta de entrada/salida
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (transaction.isEntrada)
                    Color(0xFF4CAF50).copy(alpha = 0.1f)
                else
                    Color(0xFFF44336).copy(alpha = 0.1f)
            ) {
                Text(
                    text = if (transaction.isEntrada) "ENTRADA" else "SALIDA",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (transaction.isEntrada) Color(0xFF4CAF50) else Color(0xFFF44336)
                    )
                )
            }
        }
    }
}
