package com.example.sdrimsac_app.ui.items.income_exit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOut
import androidx.compose.ui.platform.LocalContext
import android.app.DatePickerDialog
import java.util.Calendar
import com.example.sdrimsac_app.models.TransferPlace

// Data class para los datos de Ingreso y Salida
//data class IncomeExitTransaction(
//    val codigoInterno: String,
//    val producto: String,
//    val almacen: String,
//    val stockMovimiento: Int,
//    val isIngreso: Boolean // true para ingreso, false para salida
//)

@Composable
fun IncomeExitScreen(navController: NavController) {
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

    // Datos de ejemplo (reemplazar con datos reales)
    val incomeExitTransactions = listOf(
        TransferPlace("INT-001", "Producto A", "Almacén Principal", 50, true),
        TransferPlace("INT-002", "Producto B", "Almacén Norte", 30, false),
        TransferPlace("INT-003", "Producto C", "Almacén Sur", 25, true),
        TransferPlace("INT-004", "Producto D", "Almacén Central", 40, false),
        TransferPlace("INT-005", "Producto E", "Almacén Oeste", 60, true),
        TransferPlace("INT-006", "Producto F", "Almacén Este", 20, false)
    )

    // Estados para los DatePickers
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    // DatePicker para fecha de inicio
    val startDatePicker = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            startDate = "${selectedDay.toString().padStart(2, '0')}/${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
        }, year, month, day
    )

    // DatePicker para fecha final
    val endDatePicker = DatePickerDialog(
        context,
        { _, selectedYear, selectedMonth, selectedDay ->
            endDate = "${selectedDay.toString().padStart(2, '0')}/${(selectedMonth + 1).toString().padStart(2, '0')}/$selectedYear"
        }, year, month, day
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
                    text = "Ingreso y Salida",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.CloseFullscreen,
                    contentDescription = "Ingreso y Salida",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp))
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Nuevos botones de Ingreso y Salida
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        navController.navigate("income")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .animateContentSize(
                            animationSpec = tween(
                                durationMillis = 150,
                                easing = EaseInOut
                            )
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366) // Color principal
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp
                    ),
                    border = BorderStroke(2.dp, Color(0xFF10B981))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    Color(0xFF10B981),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Ingreso",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "INGRESO",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Añadir stock",
                                color = Color(0xFF10B981),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        navController.navigate("exit")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366) // Color principal
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 12.dp
                    ),
                    border = BorderStroke(2.dp, Color(0xFFFF6B6B))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    Color(0xFFFF6B6B),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = "Salida",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "SALIDA",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Retirar stock",
                                color = Color(0xFFFF6B6B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            // Card del buscador desplegable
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
                                    modifier = Modifier.size(24.dp))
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
                                modifier = Modifier.size(24.dp))
                        }
                    }
                    // Contenido del filtro (desplegable)
                    AnimatedVisibility(
                        visible = isFilterExpanded,
                        enter = expandVertically() + slideInVertically(),
                        exit = shrinkVertically() + slideOutVertically()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp))
                        {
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
                                        tint = Color(0xFF666666))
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
                                                    startDatePicker.show()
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
                                                    endDatePicker.show()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            // Dropdown para establecimient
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
                                    border = BorderStroke(1.dp, Color(0xFF666666))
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
                                            tint = Color(0xFF666666))
                                    }
                                }
                                DropdownMenu(
                                    expanded = isDropdownExpanded,
                                    onDismissRequest = { isDropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth())
                                {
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
                            // Botones de acció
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
                                        selectedEstablishment = "Seleccionar establecimiento" },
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
            // Aquí puedes agregar más contenido después del filtro
            Spacer(modifier = Modifier.height(16.dp))
            // Lista de transacciones
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                items(incomeExitTransactions) { transaction ->
                    IncomeExitTransactionItem(transaction = transaction)
                    if (transaction != incomeExitTransactions.last()) {
                        Divider(
                            color = Color(0xFFE0E0E0),
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 0.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeExitTransactionItem(transaction: TransferPlace) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8F9FA),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de estado con código interno
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF003366),
                                Color(0xFF004080))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = transaction.item_internal_id.take(3),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (transaction.type) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                        contentDescription = if (transaction.type) "Ingreso" else "Salida",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información de la transacción
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Código interno completo
                Text(
                    text = transaction.item_internal_id,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF003366))
                    )
                Spacer(modifier = Modifier.height(4.dp))
                // Producto
                Text(
                    text = transaction.item_description,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333))
                )
                Spacer(modifier = Modifier.height(2.dp))
                // Almacén
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Almacén",
                        tint = Color(0xFF666666),
                        modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = transaction.warehouse_description,
                        style = TextStyle(
                            fontSize = 13.sp,
                            color = Color(0xFF666666))
                    )
                }
            }
            // Stock de movimiento y estado
            Column(
                horizontalAlignment = Alignment.End
            ) {
                // Stock de movimiento
                Text(
                    text = "${transaction.quantity}",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (transaction.type) Color(0xFF4CAF50) else Color(0xFFF44336))
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Etiqueta de ingreso/salida
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (transaction.type)
                        Color(0xFF4CAF50).copy(alpha = 0.1f)
                    else
                        Color(0xFFF44336).copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (transaction.type) "INGRESO" else "SALIDA",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (transaction.type) Color(0xFF4CAF50) else Color(0xFFF44336))
                    )
                }
            }
        }
    }
}