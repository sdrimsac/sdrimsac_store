package com.example.sdrimsac_app.ui.dispatches

import android.Manifest
import android.R.attr.translationX
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.sdrimsac_app.ViewModel.ItemViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Items
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.CaptureActivity
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import com.example.sdrimsac_app.ViewModel.PersonViewModel
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel
import com.example.sdrimsac_app.models.Persons
import com.example.sdrimsac_app.ui.maintenance.persons.FormPerson
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.sdrimsac_app.ui.components.DatePickerModal
import com.example.sdrimsac_app.ui.components.SelectorTarjeta
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// Clase para almacenar el producto y su cantidad
data class SelectedItem(
    val product: Items,
    var quantity: Int = 1
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDispatchesScreen(navController: NavController) {
    // Agregar estas variables de estado al inicio de CreateDispatchesScreen
    var showValidationDialog by remember { mutableStateOf(false) }
    var missingFields by remember { mutableStateOf(listOf<String>()) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var showSheet by remember { mutableStateOf(false) }
    val itemViewModel: ItemViewModel = viewModel()

    // Estado para los productos seleccionados
    val selectedItems = remember { mutableStateListOf<SelectedItem>() }

    // Estado para el item seleccionado (para edición)
    var editingItem by remember { mutableStateOf<SelectedItem?>(null) } // Corregido nombre
    var showEditDialog by remember { mutableStateOf(false) }

    val personViewModel: PersonViewModel = viewModel()
    val context = LocalContext.current
    val clientes by personViewModel.clientes.observeAsState(emptyList())
    var clienteSeleccionado by remember { mutableStateOf<Persons?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var customer_id by remember { mutableStateOf("") }
    var showAddClientModal by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }

    // ViewModel para tablas de datos
    val personTablesViewModel: PersonTablesViewModel = viewModel()
    val tables by personTablesViewModel.personTables.observeAsState()

    // Lista de tipos de documentos de identidad
    val identityDocumentTypes = tables?.identity_document_types ?: emptyList()

    // Cargar tablas al entrar
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
            personTablesViewModel.RecordsTables(token, fqdn)
        }
    }

    // Función para recargar clientes
    fun recargarClientes() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
        }
    }

    // Filtrar clientes basado en la búsqueda
    val filteredClientes = clientes.filter {
        it.name?.contains(customer_id, ignoreCase = true) == true ||
                it.number?.contains(customer_id, ignoreCase = true) == true
    }

    // Abrir el formOriginAddresse
    var showOriginAddressForm by remember { mutableStateOf(false) }

    // Abrir el formDeliveryAddress
    var showDeliveryAddressForm by remember { mutableStateOf(false) }

    // Abrir el formDriver
    var showDriverForm by remember { mutableStateOf(false) }

    // Abrir el formTransport
    var showTransportForm by remember { mutableStateOf(false) }

    // Abrir el formDispatcher
    var showDispatcherForm by remember { mutableStateOf(false) }

    // Variables para los campos
    val establecimientos = listOf("Sucursal 1", "Sucursal 2", "Sucursal 3")
    var establishment_id by remember { mutableStateOf(establecimientos.first()) }
    var series by remember { mutableStateOf("") }
    var date_of_issue by remember { mutableStateOf("") }
    var showDateOfIssuePicker by remember { mutableStateOf(false) }
    val modosTraslado = listOf("Privado", "Público", "Courier")
    var transport_mode_type_id by remember { mutableStateOf(modosTraslado.first()) }
    var date_of_shipping by remember { mutableStateOf("") }
    var showDateOfShippingPicker by remember { mutableStateOf(false) }
    val motivosTraslado = listOf("Venta", "Consignación", "Devolución", "Transferencia interna")
    var transfer_reason_type_id by remember { mutableStateOf(motivosTraslado.first()) }
    val unidades = listOf("Kg", "Tne")
    var unit_type_id by remember { mutableStateOf(unidades.first()) }
    var total_weight by remember { mutableStateOf("") }
    var packages_number by remember { mutableStateOf("") }
    var transfer_reason_description by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }
    val puntosPartida = listOf("Almacén Central", "Sucursal Norte", "Sucursal Sur")
    var origin_address_id by remember { mutableStateOf(puntosPartida.first()) }
    val puntosLlegada = listOf("Almacén Central", "Sucursal Norte", "Sucursal Sur")
    var delivery_address_id by remember { mutableStateOf(puntosLlegada.first()) }
    val conductores = listOf("Juan Pérez", "María López", "Carlos Ruiz")
    var driver_id by remember { mutableStateOf(conductores.first()) }
    val vehiculos = listOf("Camión A", "Camioneta B", "Furgón C")
    var transport_id by remember { mutableStateOf(vehiculos.first()) }
    val datosTransportista = listOf("Transportista 1", "Transportista 2", "Transportista 3")
    var dispatcher_id by remember { mutableStateOf(datosTransportista.first()) }

    // Función de validación
    fun validateFields(): List<String> {
        val missing = mutableListOf<String>()

        if (establishment_id.isBlank()) missing.add("Establecimiento")
        if (clienteSeleccionado == null) missing.add("Cliente")
        if (series.isBlank()) missing.add("Serie")
        if (date_of_issue.isBlank()) missing.add("Fecha de emisión")
        if (date_of_shipping.isBlank()) missing.add("Fecha de traslado")
        if (transport_mode_type_id.isBlank()) missing.add("Modo de traslado")
        if (transfer_reason_type_id.isBlank()) missing.add("Motivo de traslado")
        if (transfer_reason_description.isBlank()) missing.add("Descripción del motivo de traslado")
        if (unit_type_id.isBlank()) missing.add("Unidad")
        if (total_weight.isBlank()) missing.add("Peso")
        if (packages_number.isBlank()) missing.add("Paquete")
        if (origin_address_id.isBlank()) missing.add("Punto de partida")
        if (delivery_address_id.isBlank()) missing.add("Punto de llegada")
        if (driver_id.isBlank()) missing.add("Conductor")
        if (transport_id.isBlank()) missing.add("Vehículo")
        if (dispatcher_id.isBlank()) missing.add("Datos del transportista")
        if (selectedItems.isEmpty()) missing.add("Productos")

        return missing
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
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
                    text = "Crear",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = "guias de remision",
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Establecimiento
                SelectorTarjeta(
                    label = "Establecimiento",
                    valorSeleccionado = establishment_id,
                    opciones = establecimientos,
                    icono = Icons.Default.Store,
                    onValorSeleccionado = { establishment_id = it }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ClienteSelector(
                        label = "Cliente",
                        clientes = filteredClientes,
                        clienteSeleccionado = clienteSeleccionado,
                        expanded = expanded,
                        searchText = customer_id,
                        onSearchChange = { customer_id = it },
                        onExpandedChange = { expanded = it },
                        onClienteSelected = { cliente ->
                            clienteSeleccionado = cliente
                            expanded = false
                        }
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Botón de añadir cliente
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF003366))
                        .clickable {
                            formKey++ // Incrementar key para forzar recarga
                            showAddClientModal = true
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextFieldTarjeta(
                    value = series,
                    onValueChange = { series = it },
                    label = "Serie",
                    placeholder = "Serie",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                TextFieldTarjeta(
                    value = date_of_issue,
                    onValueChange = { }, // No permitir edición manual
                    label = "F. Emisión",
                    placeholder = "Fecha",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDateOfIssuePicker = true },
                    trailingIcon = {
                        IconButton(onClick = { showDateOfIssuePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Seleccionar fecha",
                                tint = Color(0xFF003366)
                            )
                        }
                    },
                    readOnly = true // Marcar como solo lectura
                )
            }

            // DatePicker para fecha de emisión
            if (showDateOfIssuePicker) {
                DatePickerModal(
                    onDateSelected = { selectedDate ->
                        date_of_issue = selectedDate
                        showDateOfIssuePicker = false
                    },
                    onDismiss = { showDateOfIssuePicker = false }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextFieldTarjeta(
                    value = date_of_shipping,
                    onValueChange = { }, // No permitir edición manual
                    label = "F. Traslado",
                    placeholder = "Fecha",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .clickable { showDateOfShippingPicker = true },
                    trailingIcon = {
                        IconButton(onClick = { showDateOfShippingPicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Seleccionar fecha",
                                tint = Color(0xFF003366)
                            )
                        }
                    },
                    readOnly = true // Marcar como solo lectura
                )

                // Modo de traslado
                SelectorTarjeta(
                    label = "Modo de traslado",
                    valorSeleccionado = transport_mode_type_id,
                    opciones = modosTraslado,
                    icono = Icons.Default.DirectionsCar,
                    onValorSeleccionado = { transport_mode_type_id = it },
                    modifier = Modifier.weight(1f)
                )
            }

            // DatePicker para fecha de traslado
            if (showDateOfShippingPicker) {
                DatePickerModal(
                    onDateSelected = { selectedDate ->
                        date_of_shipping = selectedDate
                        showDateOfShippingPicker = false
                    },
                    onDismiss = { showDateOfShippingPicker = false }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Motivo de traslado
                SelectorTarjeta(
                    label = "Motivo de traslado",
                    valorSeleccionado = transfer_reason_type_id,
                    opciones = motivosTraslado,
                    icono = Icons.Default.Receipt,
                    onValorSeleccionado = { transfer_reason_type_id = it }
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextFieldTarjeta(
                    value = transfer_reason_description,
                    onValueChange = { transfer_reason_description = it },
                    label = "Descripción del motivo de traslado",
                    placeholder = "Descripción del motivo de traslado",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Unidad - con más ancho
                SelectorTarjeta(
                    label = "Unidad",
                    valorSeleccionado = unit_type_id,
                    opciones = unidades,
                    icono = Icons.Default.Scale,
                    onValorSeleccionado = { unit_type_id = it },
                    modifier = Modifier.weight(1.5f) // Mayor peso para más ancho
                )

                // Peso
                TextFieldTarjeta(
                    value = total_weight,
                    onValueChange = { total_weight = it },
                    label = "Peso",
                    placeholder = "2",
                    modifier = Modifier
                        .weight(1f) // Peso estándar
                        .padding(start = 8.dp, end = 8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                // Paquete
                TextFieldTarjeta(
                    value = packages_number,
                    onValueChange = { packages_number = it },
                    label = "Paquete",
                    placeholder = "3",
                    modifier = Modifier.weight(1f), // Peso estándar
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextFieldTarjeta(
                    value = observations,
                    onValueChange = { observations = it },
                    label = "Observaciones",
                    placeholder = "Observaciones",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    // Punto de partida
                    SelectorTarjeta(
                        label = "Punto de partida",
                        valorSeleccionado = origin_address_id,
                        opciones = puntosPartida,
                        icono = Icons.Default.LocationOn,
                        onValorSeleccionado = { origin_address_id = it }
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Columna para alinear el botón con el campo
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF003366))
                            .clickable {
                                showOriginAddressForm = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir punto de partida",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    // Punto de llegada
                    SelectorTarjeta(
                        label = "Punto de llegada",
                        valorSeleccionado = delivery_address_id,
                        opciones = puntosLlegada,
                        icono = Icons.Default.Place,
                        onValorSeleccionado = { delivery_address_id = it }
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Columna para alinear el botón con el campo
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF003366))
                            .clickable {
                                showDeliveryAddressForm = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir punto de llegada",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectorTarjeta(
                        label = "Conductor",
                        valorSeleccionado = driver_id,
                        opciones = conductores,
                        icono = Icons.Default.Person,
                        onValorSeleccionado = { driver_id = it }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF003366))
                            .clickable {
                                showDriverForm = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir conductor",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectorTarjeta(
                        label = "Vehículo",
                        valorSeleccionado = transport_id,
                        opciones = vehiculos,
                        icono = Icons.Default.DirectionsBus,
                        onValorSeleccionado = { transport_id = it }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF003366))
                            .clickable {
                                showTransportForm = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir vehículo",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectorTarjeta(
                        label = "Datos del transportista",
                        valorSeleccionado = dispatcher_id,
                        opciones = datosTransportista,
                        icono = Icons.Default.LocalShipping,
                        onValorSeleccionado = { dispatcher_id = it }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF003366))
                            .clickable {
                                showDispatcherForm = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Añadir transportista",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
            }
            // Sección de productos
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Fila con título y botón
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Productos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF003366)
                    )

                    Button(
                        onClick = { showSheet = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF003366)
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Agregar",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Agregar Producto")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedItems.isNotEmpty()) {
                    // Contador de items
                    Text(
                        text = "${selectedItems.size} items agregados",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Contenedor con altura máxima y desplazamiento
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp, max = 200.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(selectedItems) { item ->
                                SelectedProductItem(
                                    item = item,
                                    onItemClick = {
                                        editingItem = item
                                        showEditDialog = true
                                    },
                                    onRemove = {
                                        selectedItems.remove(item)
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                // Separador entre items
                                if (item != selectedItems.last()) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 2.dp,
                                        color = Color.DarkGray.copy(alpha = 0.2f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                } else {
                    // Mensaje cuando no hay productos seleccionados
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Carrito vacío",
                                tint = Color.Gray.copy(alpha = 0.6f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aún no se han seleccionado productos",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Presiona 'Agregar Producto' para comenzar",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
            // Modificar el botón "Generar Guía" existente:
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        val missing = validateFields()
                        if (missing.isNotEmpty()) {
                            missingFields = missing
                            showValidationDialog = true
                        } else {
                            // Lógica para generar la guía cuando todo esté completo
                            Toast.makeText(context, "Generando guía...", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Generar Guía",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            // ModalBottomSheet para selección de productos
            if (showSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSheet = false },
                    sheetState = sheetState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProductSelectionPanel(
                        onProductSelected = { product ->
                            val existingItem = selectedItems.find { it.product.id == product.id }
                            if (existingItem != null) {
                                existingItem.quantity += 1
                            } else {
                                selectedItems.add(SelectedItem(product, 1))
                            }
                        },
                        itemViewModel = itemViewModel
                    )
                }
            }
        }
    }
    // Agregar este AlertDialog al final del CreateDispatchesScreen, antes del último }
    if (showValidationDialog) {
        AlertDialog(
            onDismissRequest = { showValidationDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFe70000),
                        modifier = Modifier
                            .size(28.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = "Campos requeridos",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003366)
                        )
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "Los siguientes campos son obligatorios: ",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF333333),
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFF6B35).copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(missingFields) { field ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = Color(0xFFe70000),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = field,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = Color(0xFF333333),
                                        )
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Por favor, completa todos los campos antes de continuar.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF333333),
                            fontWeight = FontWeight.Normal
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showValidationDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 4.dp)
                    )
                    Text(
                        "Aceptar",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
        )
    }
    // Diálogo para editar cantidad
    if (showEditDialog && editingItem != null) {
        // Mover la variable quantity aquí, al nivel del diálogo
        var quantity by remember { mutableStateOf(editingItem?.quantity?.toString() ?: "1") }
        var isError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFF003366),
                        modifier = Modifier
                            .size(28.dp)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = "Editar cantidad",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF003366)
                        )
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    // Card para el producto
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF003366).copy(alpha = 0.05f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = editingItem?.product?.description ?: "Producto",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF003366)
                                )
                            )
                        }
                    }

                    // Campo de cantidad mejorado
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { newValue ->
                            quantity = newValue
                            isError = newValue.toIntOrNull()?.let { it <= 0 } ?: true
                        },
                        label = {
                            Text(
                                "Cantidad",
                                color = Color(0xFF003366).copy(alpha = 0.7f)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Numbers,
                                contentDescription = null,
                                tint = if (isError) Color.Red
                                else Color(0xFF003366).copy(alpha = 0.7f)
                            )
                        },
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        isError = isError,
                        supportingText = if (isError) {
                            { Text(
                                "Ingrese una cantidad válida mayor a 0",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            ) }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF003366),
                            focusedLabelColor = Color(0xFF003366),
                            cursorColor = Color(0xFF003366),
                            selectionColors = TextSelectionColors(
                                handleColor = Color(0xFF003366),
                                backgroundColor = Color(0xFF003366).copy(alpha = 0.2f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Información adicional
                    if (quantity.toIntOrNull() == 0) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .padding(end = 8.dp)
                                )
                                Text(
                                    text = "El producto será eliminado de la lista",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        quantity.toIntOrNull()?.let { newQuantity ->
                            if (newQuantity > 0) {
                                editingItem?.quantity = newQuantity
                            } else {
                                // Si la cantidad es 0, eliminamos el producto
                                selectedItems.remove(editingItem)
                            }
                        }
                        showEditDialog = false
                    },
                    enabled = !isError && quantity.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF003366).copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 4.dp)
                    )
                    Text(
                        "Guardar",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showEditDialog = false },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF003366),
                        containerColor = Color.Transparent
                    ),
                    border = BorderStroke(1.5.dp, Color(0xFF003366).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(end = 4.dp)
                    )
                    Text(
                        "Cancelar",
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }
    // Modal para crear nuevo cliente
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = remember { prefs.getString("token", "") ?: "" }
    if (showAddClientModal && tables != null) {
        FormPerson(
            countries = tables!!.countries,
            departments = tables!!.departments,
            provinces = tables!!.provinces,
            districts = tables!!.districts,
            identityDocumentTypes = tables!!.identity_document_types,
            token = token,
            SavePerson = { newPerson ->
                // Esta función se llama cuando se guarda exitosamente
                showAddClientModal = false
                recargarClientes() // Recargar la lista de clientes

                // Buscar el cliente recién creado en la lista
                val newClient = clientes.find { it.number == newPerson.number }
                if (newClient != null) {
                    clienteSeleccionado = newClient
                }
            },
            onCancelar = { showAddClientModal = false },
            formKey = formKey,
            onRecargar = {
                recargarClientes() // Recargar la lista de clientes
            },
            onClientCreated = { newClient ->
                // Buscar el cliente real en la lista recargada
                val realClient = clientes.find { it.number == newClient.number }
                if (realClient != null) {
                    clienteSeleccionado = realClient
                } else {
                    // Usar el temporal si no se encuentra
                    clienteSeleccionado = newClient
                }
            },
            tipoComprobante = null // No es necesario en despachos
        )
    }
    // venta del formOriginAddresse
    if (showOriginAddressForm) {
        Dialog(
            onDismissRequest = { showOriginAddressForm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.40f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                FormOriginAddress(
                    onCancel = { showOriginAddressForm = false },
                    onSave = { address, location_id ->
                        // Aquí puedes guardar la dirección y actualizar la lista de puntos de partida
                        showOriginAddressForm = false
                        Toast.makeText(context, "Dirección guardada: $address, $location_id", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
    // ventana del formDeliveryAddress
    if (showDeliveryAddressForm) {
        Dialog(
            onDismissRequest = { showDeliveryAddressForm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.40f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                FormDeliveryAddress(
                    onCancel = { showDeliveryAddressForm = false },
                    onSave = { address, location_id ->
                        // Aquí puedes guardar la dirección y actualizar la lista de puntos de llegada
                        showDeliveryAddressForm = false
                        Toast.makeText(context, "Dirección guardada: $address, $location_id", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
    //ventana del formDriver
    if (showDriverForm) {
        Dialog(
            onDismissRequest = { showDriverForm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.76f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                FormDriver(
                    onCancel = { showDriverForm = false },
//                    onSave = { driver ->
//                        // Aquí puedes guardar el conductor y actualizar la lista de conductores
//                        showDriverForm = false
//                        Toast.makeText(context, "Conductor guardado: ${driver}", Toast.LENGTH_SHORT).show()
//                    }
                    identityDocumentTypes = identityDocumentTypes,
                    token = token ?: "",
                )
            }
        }
    }
    //ventana del formTransport
    if (showTransportForm) {
        Dialog(
            onDismissRequest = { showTransportForm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.58f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                FormTransport(
                    onCancel = { showTransportForm = false },
                )
            }
        }
    }
    // Ventana del formDispatcher
    if (showDispatcherForm) {
        Dialog(
            onDismissRequest = { showDispatcherForm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.76f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                FormDispatcher(
                    onCancel = { showDispatcherForm = false },
                    token = token ?: "",
                    identityDocumentTypes = identityDocumentTypes,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClienteSelector(
    label: String = "Cliente",
    clientes: List<Persons>,
    clienteSeleccionado: Persons?,
    expanded: Boolean,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    onClienteSelected: (Persons) -> Unit
) {
    var dropdownWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    dropdownWidth = coordinates.size.width
                }
        ) {
            OutlinedTextField(
                value = listOfNotNull(clienteSeleccionado?.number, clienteSeleccionado?.name)
                    .joinToString(" - "),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth(),
                label = {
                    Text(text = label, color = Color(0xFF003366))
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Cliente",
                        tint = if (clienteSeleccionado != null) Color(0xFF003366) else Color.Gray
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expandir",
                        tint = Color(0xFF003366).copy(alpha = 0.6f)
                    )
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedIndicatorColor = Color(0xFF003366),
                    unfocusedIndicatorColor = Color(0xFF003366).copy(alpha = 0.4f),
                    cursorColor = Color(0xFF003366),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedLabelColor = Color(0xFF003366),
                    unfocusedLabelColor = Color(0xFF003366).copy(alpha = 0.7f)
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Overlay transparente para capturar clics
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onExpandedChange(true)
                    }
            )

            // Dropdown flotante con búsqueda
            if (expanded) {
                Popup(
                    alignment = Alignment.TopCenter,
                    offset = IntOffset(0, 60),
                    onDismissRequest = { onExpandedChange(false) },
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    )
                ) {
                    Card(
                        modifier = Modifier
                            .width(with(density) { dropdownWidth.toDp() })
                            .heightIn(max = 300.dp)
                            .padding(8.dp)
                            .zIndex(1f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            // Campo de búsqueda
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = onSearchChange,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Buscar",
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                placeholder = { Text("Buscar cliente...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFF5F5F5),
                                    unfocusedContainerColor = Color(0xFFF5F5F5),
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            // Lista de clientes (máx. 5)
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 250.dp)
                            ) {
                                itemsIndexed(clientes.take(5)) { _, cliente ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onClienteSelected(cliente)
                                                onExpandedChange(false)
                                            }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Avatar
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(Color(0xFF073f68), CircleShape)
                                                .clip(CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = cliente.name?.firstOrNull()?.uppercase() ?: "?",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // Datos del cliente
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = cliente.name ?: "Sin nombre",
                                                color = Color(0xFF333333),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = cliente.number ?: "Sin número",
                                                color = Color(0xFF666666),
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        // Check de selección
                                        if (cliente.id == clienteSeleccionado?.id) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Seleccionado",
                                                tint = Color(0xFF003366),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SelectedProductItem(
    item: SelectedItem,
    onItemClick: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onItemClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFf4fbfe))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen del producto
            Box(
                modifier = Modifier.size(50.dp),
                contentAlignment = Alignment.Center
            ) {
                if (item.product.image_url != null) {
                    AsyncImage(
                        model = item.product.image_url,
                        contentDescription = "Imagen de producto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Sin imagen",
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información del producto y cantidad
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.product.description ?: "Sin descripción",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cantidad:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Código: ${item.product.internal_id ?: "N/A"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Botón para eliminar
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.Red
                )
            }
        }
    }
}

@Composable
fun ProductSelectionPanel(
    onProductSelected: (Items) -> Unit,
    itemViewModel: ItemViewModel
) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val items by itemViewModel.items.observeAsState(emptyList())
    // Estado para mostrar feedback instantáneo
    var showAddedFeedback by remember { mutableStateOf(false) }
    var addedProductName by remember { mutableStateOf("") }

    // Mostrar toast temporal en lugar de snackbar
    LaunchedEffect(showAddedFeedback) {
        if (showAddedFeedback) {
            Toast.makeText(context, "$addedProductName añadido", Toast.LENGTH_SHORT).show()
            showAddedFeedback = false
        }
    }

    // Agregar manejo de errores en LaunchedEffect
    LaunchedEffect(Unit) {
        try {
            val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val token = prefs.getString("token", null)
            val fqdn = getSavedFqdn(context)
            if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
                itemViewModel.RecordItems(token, fqdn)
            }
        } catch (e: Exception) {
            Log.e("ProductSelection", "Error loading items", e)
        }
    }
    // Agregar verificación de nulos para filteredItems
    val filteredItems = remember(items, searchText) {
        try {
            items.filter { item ->
                item.description?.contains(searchText, ignoreCase = true) == true ||
                        item.internal_id?.contains(searchText, ignoreCase = true) == true
            }
        } catch (e: Exception) {
            Log.e("ProductSelection", "Error filtering items", e)
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 300.dp, max = 500.dp) // Reducir altura máxima
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Campo de búsqueda (igual)
            SearchProduct(
                searchText = searchText,
                onSearchTextChange = { searchText = it },
                onScanBarcode = { barcode -> searchText = barcode },
                items = items,
                onProductSelected = { item ->
                    onProductSelected(item)
                    addedProductName = item.description?.take(15) ?: "Producto"
                    showAddedFeedback = true // Activa el toast
                }
            )

            // Lista de productos optimizada
            ProductListCompact(
                items = filteredItems,
                onProductSelected = { item ->
                    onProductSelected(item)
                    addedProductName = item.description?.take(15) ?: "Producto"
                    showAddedFeedback = true // Activa el toast
                }
            )
        }
    }
}

// Componente de búsqueda (igual que en el CartPanel original)
@Composable
fun SearchProduct(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onScanBarcode: (String) -> Unit,
    items: List<Items>,
    onProductSelected: (Items) -> Unit
) {
    val context = LocalContext.current

    // Lanzador para el escáner
    val barcodeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val barcode = result.data?.getStringExtra(Intents.Scan.RESULT)
            barcode?.let {
                // Actualizar texto de búsqueda
                onSearchTextChange(it)

                // Buscar producto por código de barras
                val product = items.find { item ->
                    item.internal_id.equals(it, ignoreCase = true)
                }

                // Si se encuentra, seleccionar automáticamente
                product?.let { foundProduct ->
                    onProductSelected(foundProduct)
                } ?: run {
                    Toast.makeText(context, "Producto no encontrado", Toast.LENGTH_SHORT).show()
                }
            }
        } else if (result.resultCode == Activity.RESULT_CANCELED) {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    // Lanzador para permisos de cámara
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchBarcodeScanner(context, barcodeLauncher)
        } else {
            Toast.makeText(context, "Se requiere permiso de cámara", Toast.LENGTH_SHORT).show()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { onSearchTextChange(it) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Buscar producto...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = Color(0xFF003366)
                )
            },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { onSearchTextChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar",
                            tint = Color(0xFF003366)
                        )
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedIndicatorColor = Color(0xFF003366),
                unfocusedIndicatorColor = Color.Gray,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color(0xFF003366),
                focusedPlaceholderColor = Color.Gray,
                unfocusedPlaceholderColor = Color.Gray
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = { /* Acción al presionar buscar */ }
            )
        )

        // Botón de escáner de código de barras
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF003366))
                .clickable {
                    when {
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED -> {
                            launchBarcodeScanner(context, barcodeLauncher)
                        }
                        else -> {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Escanear código de barras",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// Función para iniciar el escáner
private fun launchBarcodeScanner(
    context: Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    val intent = Intent(context, CaptureActivity::class.java).apply {
        putExtra(Intents.Scan.PROMPT_MESSAGE, "Enfoca un código de barras o QR")
        putExtra(Intents.Scan.MODE, Intents.Scan.QR_CODE_MODE) // Modo para QR
        putExtra(Intents.Scan.FORMATS, "QR_CODE,CODE_128,CODE_39,EAN_13,UPC_A") // Formatos soportados
    }
    launcher.launch(intent)
}

@Composable
fun ProductListCompact (
    items: List<Items>,
    onProductSelected: (Items) -> Unit // Nuevo parámetro
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp), // Menor espaciado
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(items) { item ->
            ProductListItemCompact(
                item = item,
                onProductSelected = onProductSelected
            )
        }

        // Mensaje si no hay productos
        if (items.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF8F9FA)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "Sin resultados",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No se encontraron productos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Intenta con otros términos de búsqueda",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductListItemCompact(
    item: Items,
    onProductSelected: (Items) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductSelected(item) },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp), // Padding reducido
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen más pequeña
            Card(
                modifier = Modifier.size(48.dp), // Tamaño reducido
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!item.image_url.isNullOrEmpty()) {
                        AsyncImage(
                            model = item.image_url,
                            contentDescription = "Imagen de ${item.description ?: "producto"}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Sin imagen",
                            tint = Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Información compacta
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.description ?: "Sin descripción",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.Black
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Código: ${item.internal_id ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Precio compacto
            Text(
                text = "S/ ${"%.2f".format(item.sale_unit_price ?: 0.0)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF003366)
            )
        }
    }
}
