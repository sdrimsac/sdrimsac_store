package com.example.sdrimsac_app.ui.cash.payment

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient


@Composable
fun PaymentScreen(navController: NavController) {
    var cliente by remember { mutableStateOf("") } // <-- Nuevo estado
    var whatsapp by remember { mutableStateOf("")}
    var observaciones by remember { mutableStateOf("") }
    var vendedor by remember { mutableStateOf("") }
    // Fecha actual automática
    val currentDate = remember {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatter.format(Date())
    }

    // Estado para controlar qué botón está seleccionado
    var selectedOption by remember { mutableStateOf("Nota") }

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
                    text = "Módulo de Cobro",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = ImageVector.vectorResource(id = R.drawable.bill_money),
                    contentDescription = "Bill_money",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Espaciado
            Spacer(modifier = Modifier.height(20.dp))

            // Fila de botones seleccionables
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Botón Factura (Verde)
                SelectableButton(
                    text = "Factura",
                    icon = Icons.Default.Receipt,
                    isSelected = selectedOption == "Factura",
                    onClick = { selectedOption = "Factura" },
                    selectedColor = Color(0xFF4CAF50), // Verde
                    modifier = Modifier.weight(1f)
                )

                // Botón Boleta (Amarillo)
                SelectableButton(
                    text = "Boleta",
                    icon = Icons.Default.Description,
                    isSelected = selectedOption == "Boleta",
                    onClick = { selectedOption = "Boleta" },
                    selectedColor = Color(0xFFFFC107), // Amarillo
                    modifier = Modifier.weight(1f)
                )

                // Botón Venta (Azul)
                SelectableButton(
                    text = "Venta",
                    icon = Icons.Default.ShoppingCart,
                    isSelected = selectedOption == "Nota",
                    onClick = { selectedOption = "Nota" },
                    selectedColor = Color(0xFF2196F3), // Azul
                    modifier = Modifier.weight(1f)
                )
            }

            // Espaciado
            Spacer(modifier = Modifier.height(20.dp))

            // Fila de campos Serie y Emisión con botón de ojo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SerieSelector()
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Campo Emisión mejorado con TextField
                TextField(
                    value = currentDate,
                    onValueChange = { },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Fecha",
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Emisión",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

//            // Botón con icono de ojo
//            Box(
//                modifier = Modifier
//                    .height(60.dp)
//                    .width(40.dp)
//                    .clip(RoundedCornerShape(8.dp))
//                    .background(Color(0xFF003366))
//                    .clickable {
//                        // Acción del botón de visualizar
//                        // Aquí puedes agregar la lógica que necesites
//                    },
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Visibility,
//                    contentDescription = "Ver detalles",
//                    tint = Color.White,
//                    modifier = Modifier.size(24.dp)
//                )
//            }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Fila para cliente y botón añadir
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Campo Cliente
                TextField(
                    value = cliente,
                    onValueChange = { cliente = it },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Cliente",
                                tint = if (cliente.isNotEmpty()) Color(0xFF003366) else Color(
                                    0xFF999999
                                ),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Cliente",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    placeholder = {
                        Text(
                            "Ingrese el cliente",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                // Botón de añadir cliente
                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF003366))
                        .clickable {
                            // Acción para añadir nuevo cliente
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Añadir cliente",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            // Espaciado
            Spacer(modifier = Modifier.height(16.dp))

            // Fila para WhatsApp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Campo WhatsApp
                TextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Icon(
                                imageVector = ImageVector.vectorResource(id = R.drawable.whatsapp), // Asegúrate de tener este recurso
                                contentDescription = "WhatsApp",
                                tint = if (whatsapp.isNotEmpty()) Color(0xFF25D366) else Color(
                                    0xFF999999
                                ), // Verde de WhatsApp cuando tiene contenido
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "WhatsApp",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    placeholder = {
                        Text(
                            "Número de WhatsApp",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }
            // Espaciado
            Spacer(modifier = Modifier.height(16.dp))

            // Fila para Observaciones y Vendedor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Campo Observaciones
                TextField(
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notes,
                                contentDescription = "Observaciones",
                                tint = if (observaciones.isNotEmpty()) Color(0xFF003366) else Color(0xFF999999),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Observaciones",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    placeholder = {
                        Text(
                            "Notas adicionales",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f) // Más espacio para observaciones
                        .padding(vertical = 8.dp), // Espaciado vertical
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = false, // Permite múltiples líneas
                    maxLines = 3 // Máximo 3 líneas visibles
                )

                // Selector de vendedor
                Box(modifier = Modifier.weight(1f)) {
                    VendedorSelector()
                }
            }

            // Espaciado
            Spacer(modifier = Modifier.height(16.dp))

            // Fila para Total Venta y Vuelto
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Campo Total Venta
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF003366)
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 2.dp
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0xFF003366).copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Total Venta",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "S/ 1,250.00",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    }
                }

                // Campo Vuelto
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 2.dp
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color(0xFF4CAF50).copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Vuelto",
                                color = Color(0xFF003366),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "S/ 50.00",
                            color = Color(0xFF003366),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        )
                    }
                }
            }

            // Espaciado
            Spacer(modifier = Modifier.height(24.dp))

            // Sección de Medios de Pago
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Título
                Text(
                    text = "Medios de Pago",
                    color = Color(0xFF003366),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Dropdown para medios de pago
                val metodosPago = listOf(
                    MetodoPago(
                        "Efectivo",
                        ImageVector.vectorResource(id = R.drawable.efectivo),
                        Color(0xFF4CAF50)
                    ),
                    MetodoPago(
                        "Yape",
                        ImageVector.vectorResource(id = R.drawable.yape),
                        Color(0xFF7B1FA2)
                    ),
                    MetodoPago(
                        "Plin",
                        ImageVector.vectorResource(id = R.drawable.plin),
                        Color(0xFF00D3D3)
                    ),
                )

                var metodoPagoSeleccionado by remember { mutableStateOf<MetodoPago?>(null) }
                var expanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (expanded) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.2f)
                    )
                ) {
                    Column {
                        // Selector principal
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = !expanded }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Icono del método seleccionado o icono por defecto
                                Icon(
                                    imageVector = metodoPagoSeleccionado?.icono
                                        ?: Icons.Default.Payment,
                                    contentDescription = null,
                                    tint = metodoPagoSeleccionado?.color ?: Color(0xFF003366).copy(
                                        alpha = 0.6f
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )

                                Column {
                                    Text(
                                        text = metodoPagoSeleccionado?.nombre
                                            ?: "Seleccionar método de pago",
                                        color = if (metodoPagoSeleccionado != null) Color(0xFF003366) else Color(
                                            0xFF003366
                                        ).copy(alpha = 0.6f),
                                        fontSize = 16.sp,
                                        fontWeight = if (metodoPagoSeleccionado != null) FontWeight.Medium else FontWeight.Normal
                                    )

                                    if (metodoPagoSeleccionado == null) {
                                        Text(
                                            text = "Toca para elegir",
                                            color = Color(0xFF003366).copy(alpha = 0.4f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }

                            // Icono de flecha
                            Icon(
                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = Color(0xFF003366).copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Lista desplegable
                        AnimatedVisibility(
                            visible = expanded,
                            enter = expandVertically(
                                animationSpec = tween(300, easing = EaseOutCubic)
                            ) + fadeIn(animationSpec = tween(300)),
                            exit = shrinkVertically(
                                animationSpec = tween(300, easing = EaseInCubic)
                            ) + fadeOut(animationSpec = tween(300))
                        ) {
                            Column {
                                Divider(
                                    color = Color(0xFF003366).copy(alpha = 0.1f),
                                    thickness = 1.dp
                                )

                                metodosPago.forEach { metodo ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                metodoPagoSeleccionado = metodo
                                                expanded = false
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = metodo.icono,
                                            contentDescription = null,
                                            tint = metodo.color,
                                            modifier = Modifier.size(20.dp)
                                        )

                                        Text(
                                            text = metodo.nombre,
                                            color = Color(0xFF003366),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Indicador de selección
                                        if (metodoPagoSeleccionado == metodo) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = metodo.color,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Divider entre opciones (excepto la última)
                                    if (metodo != metodosPago.last()) {
                                        Divider(
                                            color = Color(0xFF003366).copy(alpha = 0.05f),
                                            thickness = 0.5.dp,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Espaciado
            Spacer(modifier = Modifier.height(20.dp))

            // Fila para ingresar monto y botón agregar
            var monto by remember { mutableStateOf("") }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = monto,
                    onValueChange = { newValue ->
                        // Validar que solo sean números y punto decimal
                        if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            monto = newValue
                        }
                    },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Text(
                                text = "S/",
                                color = Color(0xFF003366),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Monto",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    placeholder = {
                        Text(
                            "0.00",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f),

                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),

                )

                // Botón para agregar pago
                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(60.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF003366))
                        .clickable {
                            // Lógica para agregar pago
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar pago",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Estados para controlar expansión
            var pagosExpanded by remember { mutableStateOf(true) }

            // Sección de Pagos Agregados con capacidad de encogerse
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                // Encabezado con bordes redondeados
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pagosExpanded = !pagosExpanded }
                        .background(
                            brush = verticalGradient(
                                listOf(
                                    Color(0xFF003366).copy(alpha = 0.15f),
                                    Color(0xFF003366).copy(alpha = 0.08f)
                                )
                            ),
                            shape = if (pagosExpanded)
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            else
                                RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0xFF003366).copy(alpha = 0.3f),
                            shape = if (pagosExpanded)
                                RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            else
                                RoundedCornerShape(16.dp)
                        )
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pagos Agregados",
                        color = Color(0xFF003366),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = if (pagosExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (pagosExpanded) "Encoger" else "Expandir",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Contenido animado
                AnimatedVisibility(
                    visible = pagosExpanded,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                            .border(
                                width = 1.dp,
                                color = Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                            )
                    ) {
                        // Pago 1 - Efectivo
                        StaticPagoItem(
                            metodo = "Efectivo",
                            monto = 150.0,
                            color = Color(0xFF4CAF50) // Verde
                        )
                        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                        // Pago 2 - Tarjeta
                        StaticPagoItem(
                            metodo = "Tarjeta",
                            monto = 100.0,
                            color = Color(0xFF2196F3) // Azul
                        )
                        Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)

                        // Pago 3 - Yape
                        StaticPagoItem(
                            metodo = "Yape",
                            monto = 50.0,
                            color = Color(0xFF00D3D3) // Turquesa
                        )
                    }
                }
            }
            // Espaciado
            Spacer(modifier = Modifier.height(24.dp))

            // Fila para botones finales
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Botón Regresar
                ActionButton(
                    text = "Regresar",
                    icon = Icons.Default.ArrowBack,
                    backgroundColor = Color(0xFF9E9E9E), // Gris
                    modifier = Modifier.weight(1f)
                ) {
                    navController.popBackStack()
                }
                // Botón Pagar
                var showDialog by remember { mutableStateOf(false) }
                ActionButton(
                    text = "Pagar",
                    icon = Icons.Default.Payment,
                    backgroundColor = Color(0xFF003366), // Verde
                    modifier = Modifier.weight(1f)
                ) {
                    showDialog = true
                }
                if (showDialog) {
                    ConfirmationDialog(onDismiss = { showDialog = false }) {
                        // Lógica para procesar el pago e imprimir
                        // Aquí puedes agregar la lógica para imprimir
                        showDialog = false
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SerieSelector() {
    var expanded by remember { mutableStateOf(false) }
    var serie by remember { mutableStateOf("") }
    val serieOptions = listOf("F001", "B001", "F002", "T001")

    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(
                width = 1.dp,
                color = if (expanded) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.2f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = "Serie",
                        tint = if (serie.isNotEmpty()) Color(0xFF003366) else Color(0xFF999999),
                        modifier = Modifier.size(24.dp)
                    )

                    Column {
                        Text(
                            text = if (serie.isNotEmpty()) serie else "Serie",
                            color = if (serie.isNotEmpty()) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.6f),
                            fontSize = 16.sp,
                            fontWeight = if (serie.isNotEmpty()) FontWeight.Medium else FontWeight.Normal
                        )

//                        if (serie.isEmpty()) {
//                            Text(
//                                text = "Toca para elegir",
//                                color = Color(0xFF003366).copy(alpha = 0.4f),
//                                fontSize = 12.sp
//                            )
//                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expandir",
                    tint = Color(0xFF003366).copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // DropdownMenu flotante
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
        ) {
            serieOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tag,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = option,
                                color = Color(0xFF003366),
                                fontSize = 15.sp
                            )

                            if (serie == option) {
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        serie = option
                        expanded = false
                    }
                )
            }
        }
    }
}


@Composable
fun VendedorSelector() {
    var expanded by remember { mutableStateOf(false) }
    var vendedor by remember { mutableStateOf("") }
    val vendedorOptions = listOf("Juan Pérez", "María García", "Carlos López", "Ana Martínez")

    // Necesitamos un Box para posicionar el DropdownMenu correctamente
    Box {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(
                width = 1.dp,
                color = if (expanded) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.2f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = "Vendedor",
                        tint = if (vendedor.isNotEmpty()) Color(0xFF003366) else Color(0xFF999999),
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = if (vendedor.isNotEmpty()) vendedor else "Vendedor",
                        color = if (vendedor.isNotEmpty()) Color(0xFF003366) else Color(0xFF003366).copy(alpha = 0.6f),
                        fontSize = 16.sp,
                        fontWeight = if (vendedor.isNotEmpty()) FontWeight.Medium else FontWeight.Normal
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expandir",
                    tint = Color(0xFF003366).copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // DropdownMenu flotante
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
        ) {
            vendedorOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = option,
                                color = Color(0xFF003366),
                                fontSize = 15.sp
                            )

                            if (vendedor == option) {
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = Color(0xFF003366),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        vendedor = option
                        expanded = false
                    }
                )
            }
        }
    }
}


// Componente estático para ítem de pago
@Composable
fun StaticPagoItem(metodo: String, monto: Double, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Indicador de color del método
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Nombre del método de pago
        Text(
            text = metodo,
            color = Color(0xFF333333),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        // Monto
        Text(
            text = "S/ ${"%,.2f".format(monto)}",
            color = Color(0xFF003366),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(100.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Botón eliminar (estático)
        Box(modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Eliminar pago",
                tint = Color(0xFFF44336) // Rojo
            )
        }
    }
}

// Componente mejorado para botones de acción
@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(50.dp) // Más alto para importancia
            .shadow(
                elevation = 8.dp, // Aumentar la elevación para un efecto más prominente
                shape = RoundedCornerShape(12.dp),
                clip = true
            )
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White,
                modifier = Modifier.size(28.dp) // Icono más grande
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = Color.White,
                fontSize = 18.sp, // Texto más grande
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ConfirmationDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        containerColor = Color.White,
        modifier = Modifier.padding(16.dp),
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Print,
                    contentDescription = "Confirmar impresión",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirmar impresión",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF003366)
                )
            }
        },
        text = {
            Text(
                text = "¿Desea imprimir el recibo?",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF333333)
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFF4CAF50) // Color verde para el botón de confirmación
                )
            ) {
                Text("Sí")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFB00020) // Color rojo para el botón de rechazo
                )
            ) {
                Text("No")
            }
        },
    )
}

// Data class para métodos de pago
data class MetodoPago(val nombre: String, val icono: ImageVector, val color: Color)

@Composable
fun SelectableButton(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) selectedColor else Color.White
    val contentColor = if (isSelected) Color.White else Color(0xFF666666)
    val borderColor = if (isSelected) selectedColor else Color(0xFFCCCCCC)

    Box(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(
                width = 2.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}
