package com.example.sdrimsac_app.ui.cash.payment

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.models.Persons
import com.example.sdrimsac_app.models.Actions
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseInCubic
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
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
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.models.PaymentBox
import com.example.sdrimsac_app.models.PaymentMethodTypes
import com.example.sdrimsac_app.ui.maintenance.persons.FormPerson
import androidx.compose.ui.graphics.Brush
import com.example.sdrimsac_app.ViewModel.SearchCustomerViewModel
import com.example.sdrimsac_app.ViewModel.SendPaymentViewModel
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.ItemCash
import com.example.sdrimsac_app.models.LocalOrden
import com.example.sdrimsac_app.models.SaleItem
import com.example.sdrimsac_app.models.AffectationIgvType
import com.example.sdrimsac_app.models.ItemModel
import com.example.sdrimsac_app.models.ItemWarehouse
import com.example.sdrimsac_app.ViewModel.CashViewModel
import com.example.sdrimsac_app.ViewModel.PersonTablesViewModel
import com.example.sdrimsac_app.ViewModel.PersonViewModel
import com.example.sdrimsac_app.ViewModel.SeriesViewModel
import com.example.sdrimsac_app.ViewModel.ShopViewModel


@Composable
fun PaymentScreen(navController: NavController, cashViewModel: CashViewModel) {

    val personViewModel: PersonViewModel = viewModel()
    val seriesViewModel: SeriesViewModel = viewModel()

    val cajaViewModel: CashViewModel = viewModel()
    val localOrden = cajaViewModel.localOrden
    val context = LocalContext.current
    fun getSavedFqdn(context: Context): String? {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("fqdn", null)
    }

    val clientes by personViewModel.clientes.observeAsState(emptyList())
    // Estados para el selector de clientes
    var clienteSeleccionado by remember { mutableStateOf<Persons?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var observation by remember { mutableStateOf("") }


    var whatsapp by remember { mutableStateOf("") }
    var vendedor by remember { mutableStateOf("") }

    // Fecha actual automática
    val currentDate = remember {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatter.format(Date())
    }

    var showAddClientModal by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }

    val personTablesViewModel: PersonTablesViewModel = viewModel()
    val tables by personTablesViewModel.personTables.observeAsState()

    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context)



    LaunchedEffect(Unit) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            seriesViewModel.RecordSeries(token, fqdn)
        }
    }

    val series by seriesViewModel.series.observeAsState(emptyList())
    var ordenId: String? by remember { mutableStateOf(null) }

    // Cargar tablas al entrar
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
            personTablesViewModel.RecordsTables(token, fqdn) // Cargar tablas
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

    // Estado para controlar qué botón está seleccionado
    var selectedOption by remember { mutableStateOf("80") }

    // Cargar clientes al entrar
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
        }
    }

    // Filtrar clientes basado en la búsqueda
    val filteredClientes = when (selectedOption) {
        "01" -> clientes.filter { it.identity_document_type_id == "6" }
        else -> clientes
    }.filter {
        it.name?.contains(searchText, ignoreCase = true) == true ||
                it.number?.contains(searchText, ignoreCase = true) == true
    }

    val sendPaymentViewModel: SendPaymentViewModel = viewModel()

    // Efecto para manejar la selección de cliente según el tipo de comprobante
    LaunchedEffect(selectedOption, clientes) {
        if (clientes.isNotEmpty()) {
            when (selectedOption) {
                "03", "80" -> { // Boleta o Venta
                    // Buscar cliente "VARIOS" (asumiendo que tiene id=1)
                    val clienteVarios = clientes.find { it.id == 1 }
                    if (clienteVarios != null) {
                        clienteSeleccionado = clienteVarios
                        whatsapp = clienteVarios.telephone ?: ""
                    }
                }

                "01" -> { // Factura
                    clienteSeleccionado = null
                    whatsapp = ""
                }
            }
        }
    }

    val seriesNumeration by seriesViewModel.seriesNumeration.observeAsState(emptyMap())

    // Determina la serie según el tipo de comprobante
    val serieSeleccionada = when (selectedOption) {
        "01" -> "F001"
        "03" -> "B001"
        "80" -> "NV01"
        else -> ""
    }
    val numeroSeleccionado = seriesNumeration[serieSeleccionada]?.toString() ?: ""

    val serieNumero = if (serieSeleccionada.isNotEmpty() && numeroSeleccionado.isNotEmpty())
        "$serieSeleccionada-$numeroSeleccionado"
    else
        ""
    val date_of_issue = remember {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        formatter.format(Date())
    }

    val actions = Actions(format_pdf = "a4")
    val charges = emptyList<Any>()
    val establishment_id = 1
    val guides = emptyList<Any>()

    LaunchedEffect(Unit) {
        val fqdn = com.example.sdrimsac_app.getSavedFqdn(context) ?: ""
        sendPaymentViewModel.initializeApiService(fqdn)
    }

    var search by remember { mutableStateOf("") }

    val ShopViewModel: ShopViewModel = viewModel(LocalContext.current as ComponentActivity)
    val productos = ShopViewModel.getProducts()
    val itemsCash: List<ItemCash> = productos.map { localOrden: LocalOrden ->
        ItemCash(
            item_id = localOrden.product.id,
            id = localOrden.product.id,
            name = localOrden.product.name,
            full_description = localOrden.product.full_description,
            description = localOrden.product.description,
            currency_type_id = localOrden.product.currency_type_id,
            internal_id = localOrden.product.internal_id,
            item_code = localOrden.product.item_code,
            currency_type_symbol = localOrden.product.currency_type_symbol,
            purchase_unit_price = localOrden.product.purchase_unit_price,
            unit_type_id = localOrden.product.unit_type_id,
            sale_unit_price = localOrden.product.sale_unit_price,
            sale_affectation_igv_type_id = localOrden.product.sale_affectation_igv_type_id,
            purchase_affectation_igv_type_id = localOrden.product.purchase_affectation_igv_type_id,
            calculate_quantity = localOrden.product.calculate_quantity,
            has_igv = localOrden.product.has_igv,
            is_set = localOrden.product.is_set,
            image_url = localOrden.product.image_url,
            aux_quantity = localOrden.quantity,
            amount_plastic_bag_taxes = localOrden.product.amount_plastic_bag_taxes,
            brand = localOrden.product.brand,
            category = localOrden.product.category,
            max_quantity = localOrden.product.max_quantity,
            origin = localOrden.product.origin,
            series_enabled = localOrden.product.series_enabled,
            max_quantity_description = localOrden.product.max_quantity_description,
            stock = localOrden.product.stock,
            lots_enabled = localOrden.product.lots_enabled,
            lots_group = localOrden.product.lots_group,
            lots = localOrden.product.lots,
            item_unit_types = localOrden.product.item_unit_types,
            warehouse = localOrden.product.warehouse.map { warehouse ->
                ItemWarehouse(
                    warehouse_id = warehouse.warehouse_id,
                    warehouse_description = warehouse.warehouse_description,
                    stock = warehouse.stock,
                    checked = warehouse.checked
                )
            }
        )
    }

    LaunchedEffect(Unit) {
        println("Productos seleccionados en Payment: ${productos.size}")
        productos.forEach {
            println("Producto: ${it.product.description}, cantidad: ${it.quantity}, total: ${it.product.sale_unit_price * it.quantity}")
        }
    }

    val total = productos.sumOf { it.product.sale_unit_price * it.quantity }
    println("Total acumulado: $total")

    var paymentBoxes by remember { mutableStateOf<List<PaymentBox>>(emptyList()) }

    //var metodoPagoSeleccionado by remember { mutableStateOf<PaymentMethodTypes>(null) }
    var metodoPagoSeleccionado by remember { mutableStateOf<PaymentMethodTypes?>(null) }

    var remainingBalance by remember { mutableStateOf(cashViewModel.total) }
    var change by remember { mutableStateOf(0.0) }

    var enter_amount by remember { mutableStateOf("") }

    val totalPagado = paymentBoxes.sumOf { it.amount }
    val saldoPendiente = (total - totalPagado).coerceAtLeast(0.0)

    var additional_information by remember { mutableStateOf("") }

    var purchase_order by remember { mutableStateOf("") }


    val itemsFormat = itemsCash.map { item ->
        val tipoAfectacionIgv = item.sale_affectation_igv_type_id ?: "10"
        val affectationIgvType = AffectationIgvType(
            id = tipoAfectacionIgv,
            active = 1,
            exportation = 0,
            free = 0,
            description = when (tipoAfectacionIgv) {
                "10" -> "Gravado - Operación Onerosa"
                "20" -> "Exonerado - Operación Onerosa"
                else -> "Gravado - Operación Onerosa"
            }
        )
    }

    fun formatearItems(
        items: List<ItemCash>,
        porcentajeIgv: Double = 18.0,
        almacenId: Int = 1
    ): List<SaleItem> {
        return items.map { item ->

            val tipoAfectacionIgv = item.sale_affectation_igv_type_id ?: "10"

            val cantidad = (item.aux_quantity ?: 1.0).toString().toDouble()
            val precioUnitario = (item.sale_unit_price ?: 0.0).toString().toDouble()
            val valorTotal = cantidad * precioUnitario

            val totalExonerado = items.filter { it.sale_affectation_igv_type_id == "20" }
                .sumOf {
                    (it.sale_unit_price?.toString()?.toDouble() ?: 0.0) *
                            (it.aux_quantity?.toString()?.toDouble() ?: 1.0)
                }

            val totalGravado = items.filter { it.sale_affectation_igv_type_id == "10" }
                .sumOf {
                    (it.sale_unit_price?.toString()?.toDouble() ?: 0.0) *
                            (it.aux_quantity?.toString()?.toDouble() ?: 1.0)
                }

            // Kotlin
            val totalIgv = items.sumOf { item ->
                val cantidad = (item.aux_quantity ?: 1.0).toString().toDouble()
                val precioUnitario = (item.sale_unit_price ?: 0.0).toString().toDouble()
                val valorTotal = cantidad * precioUnitario
                if (item.sale_affectation_igv_type_id == "10") {
                    valorTotal * (porcentajeIgv / 100)
                } else {
                    0.0
                }
            }
            val total = items.sumOf { item ->
                val cantidad = (item.aux_quantity ?: 1.0).toString().toDouble()
                val precioUnitario = (item.sale_unit_price ?: 0.0).toString().toDouble()
                val valorTotal = cantidad * precioUnitario
                if (item.sale_affectation_igv_type_id == "10") {
                    valorTotal + (valorTotal * (porcentajeIgv / 100))
                } else {
                    valorTotal
                }
            }

            // Kotlin
            val valorUnitario = if (item.sale_affectation_igv_type_id == "10") {
                precioUnitario / (1 + porcentajeIgv / 100)
            } else {
                precioUnitario
            }

            // Kotlin
            val affectationIgvType = AffectationIgvType(
                id = tipoAfectacionIgv,
                active = 1,
                exportation = 0,
                free = 0,
                description = when (tipoAfectacionIgv) {
                    "10" -> "Gravado - Operación Onerosa"
                    "20" -> "Exonerado - Operación Onerosa"
                    else -> "Gravado - Operación Onerosa"
                }
            )

            val warehouses = listOf(
                ItemWarehouse(
                    warehouse_id = almacenId,
                    warehouse_description = "Almacén Principal",
                    stock = "0.0000",
                    checked = true
                )
            )

            val itemModel = ItemModel(
                id = item.id,
                description = item.description,
                name = item.name,
                max_quantity = item.max_quantity,
                max_quantity_description = item.max_quantity_description,
                internal_id = item.internal_id,
                item_code = item.item_code,
                currency_type_id = item.currency_type_id,
                sale_unit_price = item.sale_unit_price,
                brand = item.brand,
                category = item.category,
                purchase_unit_price = item.purchase_unit_price?.toDoubleOrNull() ?: 0.0,
                unit_type_id = item.unit_type_id,
                sale_affectation_igv_type_id = item.sale_affectation_igv_type_id,
                purchase_affectation_igv_type_id = item.purchase_affectation_igv_type_id,
                has_igv = item.has_igv,
                is_set = item.is_set,
                //is_stock = item.is_stock == "si",
                //is_stock = if (item.is_stock == true) "Si" else "No",
                is_stock = if (item.is_stock.equals("Si", ignoreCase = true)) "Si" else "No",
                amount_plastic_bag_taxes = item.amount_plastic_bag_taxes,
                item_unit_types = emptyList(),
                attributes = emptyList<Any>(),
                lots_group = emptyList<Any>(),
                lots = emptyList<Any>(),
                stock = item.stock,
                lots_enabled = false,
                series_enabled = false,
                origin = item.origin,
                unit_price = precioUnitario,
                presentation = emptyMap<String, Any>(),
                calculate_quantity = item.calculate_quantity,
                full_description = item.full_description ?: "",
                currency_type_symbol = item.currency_type_symbol ?: "S/.",
                warehouses = warehouses
            )

            SaleItem(
                item_id = item.id,
                affectation_igv_type_id = tipoAfectacionIgv,
                affectation_igv_type = affectationIgvType,
                attributes = emptyList<Any>(),
                charges = emptyList<Any>(),
                currency_type_id = (item.currency_type_id ?: "PEN"),
                discounts = emptyList<Any>(),
                input_unit_price_value = precioUnitario,
                item = itemModel,
                percentage_igv = porcentajeIgv.toInt(),
                percentage_isc = 0,
                percentage_other_taxes = 0,
                price_type_id = "01",
                purchase_unit_price = item.purchase_unit_price?.toString()?.toDoubleOrNull() ?: 0.0,
                quantity = cantidad,
                total = valorTotal,
                total_base_igv = totalGravado,
                total_base_isc = 0.0,
                total_base_other_taxes = 0.0,
                total_charge = 0.0,
                total_discount = 0.0,
                total_igv = totalIgv,
                total_isc = 0.0,
                total_other_taxes = 0.0,
                total_taxes = totalIgv,
                total_value = valorTotal,
                unit_price = precioUnitario,
                unit_value = valorUnitario,
                warehouse_id = almacenId,
                name_product_pdf = item.name ?: null,
                record_id = null,
                data_item_lot_group = null,
                amount_plastic_bag_taxes = item.amount_plastic_bag_taxes,
                purchase_has_igv = item.has_igv,
                total_base_igv_without_rounding = totalGravado,
                total_igv_without_rounding = totalIgv,
                total_taxes_without_rounding = totalIgv,
                total_value_without_rounding = valorTotal,
                total_without_rounding = valorTotal + totalIgv,
                system_isc_type_id = null,

            )
        }
    }

    val itemsFormateados = formatearItems(itemsCash)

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
                    isSelected = selectedOption == "01",
                    onClick = { selectedOption = "01" },
                    selectedColor = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )

                // Botón Boleta (Amarillo)
                SelectableButton(
                    text = "Boleta",
                    icon = Icons.Default.Description,
                    isSelected = selectedOption == "03",
                    onClick = { selectedOption = "03" },
                    selectedColor = Color(0xFFFFC107), // Amarillo
                    modifier = Modifier.weight(1f)
                )

                // Botón Venta (Azul)
                SelectableButton(
                    text = "Nota V",
                    icon = Icons.Default.ShoppingCart,
                    isSelected = selectedOption == "80",
                    onClick = { selectedOption = "80" },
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
                    //SerieField()
                    SerieField(serieNumero = serieNumero)
                }


                Spacer(modifier = Modifier.width(14.dp))

                // Campo Emisión mejorado con TextField
                TextField(
                    value = date_of_issue,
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
                // Selector de cliente mejorado
                Box(modifier = Modifier.weight(1f)) {
                    SearchableDropdownClientes(
                        token = token ?: "",
                        clientes = filteredClientes,
                        selectedCliente = clienteSeleccionado,
                        onClienteSelected = { clienteSeleccionado = it }
                    )
                }

                // Botón de añadir cliente
                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(60.dp)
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
                    value = observation,
                    onValueChange = { observation = it },
                    label = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notes,
                                contentDescription = "Observaciones",
                                tint = if (observation.isNotEmpty()) Color(0xFF003366) else Color(
                                    0xFF999999
                                ),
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
                                text = "Total venta",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "S/ ${"%.2f".format(total)}", // Usa el total del ViewModel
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
                                text = "Restante",
                                color = Color(0xFF003366),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            //text = "S/ 0.00",
                            text = "S/ ${"%.2f".format(saldoPendiente)}",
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

                // Lista de métodos de pago usando PaymentMethodTypes
                val metodosPago = listOf(
                    PaymentMethodTypes(
                        active = true,
                        charge = "0",
                        description = "Efectivo",
                        has_card = false,
                        id = "01",
                        number_days = 0
                    ),
                    PaymentMethodTypes(
                        active = true,
                        charge = "0",
                        description = "Yape",
                        has_card = false,
                        id = "11",
                        number_days = 0
                    ),
                    PaymentMethodTypes(
                        active = true,
                        charge = "0",
                        description = "Plin",
                        has_card = false,
                        id = "12",
                        number_days = 0
                    ),
                )

                // Cargar los iconos directamente como valores composables
                val iconoEfectivo = ImageVector.vectorResource(id = R.drawable.efectivo)
                val iconoYape = ImageVector.vectorResource(id = R.drawable.yape)
                val iconoPlin = ImageVector.vectorResource(id = R.drawable.plin)

                // Estado para el método de pago seleccionado
                //var metodoPagoSeleccionado by remember { mutableStateOf<PaymentMethodTypes?>(null) }
                var expandedMediosPago by remember { mutableStateOf(false) }
                //var enter_amount by remember { mutableStateOf("") }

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
                        color = if (expandedMediosPago) Color(0xFF003366) else Color(0xFF003366).copy(
                            alpha = 0.2f
                        )
                    )
                ) {
                    Column {
                        // Selector principal
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedMediosPago = !expandedMediosPago }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Obtener icono y color según el método seleccionado
                                val (icono, color) = when (metodoPagoSeleccionado?.description) {
                                    "Efectivo" -> Pair(iconoEfectivo, Color(0xFF4CAF50))
                                    "Yape" -> Pair(iconoYape, Color(0xFF7B1FA2))
                                    "Plin" -> Pair(iconoPlin, Color(0xFF00D3D3))
                                    else -> Pair(
                                        Icons.Default.Payment,
                                        Color(0xFF003366).copy(alpha = 0.6f)
                                    )
                                }

                                Icon(
                                    imageVector = icono,
                                    contentDescription = null,
                                    tint = color,
                                    modifier = Modifier.size(24.dp)
                                )

                                Column {
                                    Text(
                                        text = metodoPagoSeleccionado?.description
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
                                imageVector = if (expandedMediosPago) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null,
                                tint = Color(0xFF003366).copy(alpha = 0.6f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Lista desplegable
                        AnimatedVisibility(
                            visible = expandedMediosPago,
                            enter = expandVertically(
                                animationSpec = tween(
                                    300,
                                    easing = EaseOutCubic
                                )
                            ) +
                                    fadeIn(animationSpec = tween(300)),
                            exit = shrinkVertically(
                                animationSpec = tween(
                                    300,
                                    easing = EaseInCubic
                                )
                            ) +
                                    fadeOut(animationSpec = tween(300))
                        ) {
                            Column {
                                Divider(
                                    color = Color(0xFF003366).copy(alpha = 0.1f),
                                    thickness = 1.dp
                                )

                                metodosPago.forEach { metodo ->
                                    // Obtener icono y color según el método
                                    val (icono, color) = when (metodo.description) {
                                        "Efectivo" -> Pair(iconoEfectivo, Color(0xFF4CAF50))
                                        "Yape" -> Pair(iconoYape, Color(0xFF7B1FA2))
                                        "Plin" -> Pair(iconoPlin, Color(0xFF00D3D3))
                                        else -> Pair(Icons.Default.Payment, Color(0xFF003366))
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                metodoPagoSeleccionado = metodo
                                                expandedMediosPago = false
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = icono,
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(20.dp)
                                        )

                                        Text(
                                            text = metodo.description,
                                            color = Color(0xFF003366),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Normal,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Comparar por ID
                                        if (metodoPagoSeleccionado?.id == metodo.id) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = color,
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
                    value = enter_amount,
                    onValueChange = { newValue ->
                        // Validar que solo sean números y punto decimal
                        if (newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            val monto = newValue.toDoubleOrNull() ?: 0.0
                            if (monto <= saldoPendiente) {
                                enter_amount = newValue
                            }
                            //enter_amount = newValue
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
                            val montoDouble = enter_amount.toDoubleOrNull() ?: 0.0

                            if (metodoPagoSeleccionado != null && montoDouble > 0 && montoDouble <= saldoPendiente) {
                                val nuevoPago = PaymentBox(
                                    id = null,
                                    bank_account_id = null,
                                    date = date_of_issue,
                                    method = metodoPagoSeleccionado?.description ?: "",
                                    method_payment_id = metodoPagoSeleccionado?.id ?: "",
                                    operation_number = 2,
                                    amount = montoDouble
                                )
                                paymentBoxes = paymentBoxes + nuevoPago
                                enter_amount = ""
                            }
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
                            brush = Brush.verticalGradient(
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
                            .background(
                                Color.White,
                                RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                            )
                    ) {
                        paymentBoxes.forEachIndexed { index, pago ->
                            StaticPagoItem(
                                metodo = pago.method,
                                monto = pago.amount,
                                color = when (pago.method) {
                                    "Efectivo" -> Color(0xFF4CAF50)
                                    "Yape" -> Color(0xFF7B1FA2)
                                    "Plin" -> Color(0xFF00D3D3)
                                    else -> Color(0xFF003366)
                                }
                            )
                            if (index < paymentBoxes.size - 1) {
                                Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                            }
                        }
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
                    ConfirmationDialog(
                        onDismiss = { showDialog = false },
                        onConfirm = { printerOn -> // Solo una lambda
                            if (paymentBoxes.isEmpty()) {
                                paymentBoxes = paymentBoxes + PaymentBox(
                                    id = null,
                                    bank_account_id = null,
                                    date = date_of_issue,
                                    method = metodoPagoSeleccionado?.description ?: "Efectivo",
                                    method_payment_id = metodoPagoSeleccionado?.id ?: "01",
                                    operation_number = 2,
                                    amount = saldoPendiente
                                )
                            }

                            // Primero formatear los ítems correctamente
                            val itemsFormateados = formatearItems(itemsCash)

                            val totalExonerado = itemsFormateados.sumOf {
                                if (it.affectation_igv_type_id == "20") it.total_value else 0.0
                            }

                            val totalGravado = itemsFormateados.sumOf {
                                if (it.affectation_igv_type_id == "10") it.total_value else 0.0
                            }

                            val totalIgv = itemsFormateados.sumOf { it.total_igv }
                            val total = itemsFormateados.sumOf { it.total }

                            // Kotlin
                            val cajasFormateadas = if (paymentBoxes.isEmpty()) {
                                listOf(
                                    mapOf(
                                        "date_of_payment" to date_of_issue,
                                        "method" to (metodoPagoSeleccionado?.description ?: "Efectivo"),
                                        "amount" to total,
                                        "id" to null,
                                        "document_id" to null,
                                        "reference" to null,
                                        "cash_id" to null,
                                        "payment" to 0
                                    )
                                )
                            } else {
                                paymentBoxes.map { caja ->
                                    mapOf(
                                        "date_of_payment" to caja.date,
                                        "method" to caja.method,
                                        "amount" to caja.amount,
                                        "id" to caja.id,
                                        "document_id" to null,
                                        "reference" to null,
                                        "cash_id" to null,
                                        "payment" to 0
                                    )
                                }
                            }

                            val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                            val currentTime = timeFormatter.format(Date())

                            val (seriesId, prefix) = when (selectedOption) {
                                "01" -> Pair(1, "F")
                                "03" -> Pair(2, "B")
                                "80" -> Pair(3, "NV")
                                else -> Pair(0, "")
                            }


                            if (selectedOption == "80") {
                                sendPaymentViewModel.savePayment(
                                    printerOn = printerOn,
                                    token = token ?: "",
                                    actions = actions,
                                    attributes = emptyList(),
                                    boxes = paymentBoxes,
                                    charges = charges,
                                    currency_type_id = "PEN",
                                    customer_id = clienteSeleccionado?.id ?: 1,
                                    date_of_issue = date_of_issue,
                                    discounts = emptyList(),
                                    establishment_id = establishment_id,
                                    exchange_rate_sale = 0.0,
                                    guides = guides,
                                    afectar_caja = true,
                                    difference = 0.0,
                                    items = itemsFormateados,
                                    method_pay = metodoPagoSeleccionado?.description ?: "Efectivo",
                                    operation_type_id = "0101",
                                    payments = emptyList(),
                                    restaurant = false,
                                    observation = observation,
                                    series_id = when (serieSeleccionada) {
                                        "F001" -> 1
                                        "B001" -> 2
                                        "NV01" -> 10
                                        else -> 0
                                    },
                                    time_of_issue = currentTime,
                                    total = total,
                                    total_advances = 0.0,
                                    total_base_isc = 0.0,
                                    total_base_other_taxes = 0.0,
                                    total_charge = 0.0,
                                    total_discount = 0.0,
                                    total_exonerated = totalExonerado,
                                    total_exportation = 0.0,
                                    total_free = 0.0,
                                    total_igv = totalIgv,
                                    total_isc = 0.0,
                                    total_other_taxes = 0.0,
                                    total_payment = 0.0,
                                    total_prepayment = total,
                                    total_rounded = 0.0,
                                    total_taxed = totalGravado,
                                    total_taxes = totalIgv,
                                    total_unaffected = 0.0,
                                    total_value = total,
                                    generate = false,
                                    prefix = when (selectedOption) {
                                        "01" -> "F"
                                        "03" -> "B"
                                        "80" -> "NV"
                                        else -> ""
                                    },
                                    total_balance = 0.0,
                                    tasadefault = 0.0,
                                    month = 0,
                                    user_id = 2,
                                    type_payment = "",
                                ) { success ->
                                    if (success) {
                                        paymentBoxes = emptyList()
                                        cashViewModel.clearAll()
                                        navController.navigate("cashes") {
                                            popUpTo("payment") { inclusive = true }
                                        }
                                    }
                                    showDialog = false
                                }
                            } else {
                                sendPaymentViewModel.saveDocument(
                                    printerOn = printerOn,
                                    token = token ?: "",
                                    actions = actions,
                                    attributes = emptyList(),
                                    boxes = paymentBoxes,
                                    charges = charges,
                                    currency_type_id = "PEN",
                                    customer_id = clienteSeleccionado?.id ?: 1,
                                    date_of_issue = date_of_issue,
                                    discounts = emptyList(),
                                    establishment_id = establishment_id,
                                    exchange_rate_sale = 0.0,
                                    guides = guides,
                                    afectar_caja = true,
                                    items = itemsFormateados,
                                    method_pay = metodoPagoSeleccionado?.description ?: "Efectivo",
                                    operation_type_id = "",
                                    payments = emptyList(),
                                    restaurant = false,
                                    observation = observation,
                                    series_id = when (serieSeleccionada) {
                                        "F001" -> 1
                                        "B001" -> 2
                                        "NV01" -> 10
                                        else -> 0
                                    },
                                    time_of_issue = currentTime,
                                    total = total,
                                    total_base_isc = 0.0,
                                    total_base_other_taxes = 0.0,
                                    total_charge = 0.0,
                                    total_discount = 0.0,
                                    total_exonerated = totalExonerado,
                                    total_exportation = 0.0,
                                    total_free = 0.0,
                                    total_igv = totalIgv,
                                    total_isc = 0.0,
                                    total_other_taxes = 0.0,
                                    total_payment = 0.0,
                                    total_prepayment = total,
                                    total_rounded = 0.0,
                                    total_taxed = totalGravado,
                                    total_taxes = totalIgv,
                                    total_unaffected = 0.0,
                                    total_value = total,
                                    user_id = 2,
                                    document_type_id = when (selectedOption) {
                                        "01" -> "01"
                                        "03" -> "03"
                                        else -> null
                                    },
                                    number = "#",
                                    payment_condition_id = "01",
                                    total_base_igv = totalGravado,
                                    generar_document = "Si",
                                    additional_information = additional_information,
                                    purchase_order = purchase_order
                                ) { success ->
                                    if (success) {
                                        paymentBoxes = emptyList()
                                        cashViewModel.clearAll()
                                        navController.navigate("cashes") {
                                            popUpTo("payment") { inclusive = true }
                                        }
                                    }
                                    showDialog = false
                                }
                            }
                        }
                    )
                }

                /*if (showDialog) {
                    ConfirmationDialog(
                        onDismiss = { showDialog = false },
                        onConfirm = { printerOn ->

                                if (paymentBoxes.isEmpty()) {
                                    paymentBoxes = paymentBoxes + PaymentBox(
                                        id = null,
                                        bank_account_id = null,
                                        date = date_of_issue,
                                        method = metodoPagoSeleccionado?.description ?: "Efectivo",
                                        method_payment_id = metodoPagoSeleccionado?.id ?: "01",
                                        operation_number = 2,
                                        amount = saldoPendiente // o total, según tu lógica
                                    )
                                }

                                // Primero formatear los ítems correctamente
                                val itemsFormateados = formatearItems(itemsCash)

                                val totalExonerado = itemsFormateados.sumOf {
                                    if (it.affectation_igv_type_id == "20") it.total_value else 0.0
                                }

                                val totalGravado = itemsFormateados.sumOf {
                                    if (it.affectation_igv_type_id == "10") it.total_value else 0.0
                                }

                                val totalIgv = itemsFormateados.sumOf { it.total_igv }
                                val total = itemsFormateados.sumOf { it.total }

                                // Kotlin
                                val cajasFormateadas = if (paymentBoxes.isEmpty()) {
                                    listOf(
                                        mapOf(
                                            "date_of_payment" to date_of_issue,
                                            "method" to (metodoPagoSeleccionado?.description ?: "Efectivo"),
                                            "amount" to total,
                                            "id" to null,
                                            "document_id" to null,
                                            "reference" to null,
                                            "cash_id" to null,
                                            "payment" to 0
                                        )
                                    )
                                } else {
                                    paymentBoxes.map { caja ->
                                        mapOf(
                                            "date_of_payment" to caja.date,
                                            "method" to caja.method,
                                            "amount" to caja.amount,
                                            "id" to caja.id,
                                            "document_id" to null,
                                            "reference" to null,
                                            "cash_id" to null,
                                            "payment" to 0
                                        )
                                    }
                                }

                                val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                val currentTime = timeFormatter.format(Date())

                                val (seriesId, prefix) = when (selectedOption) {
                                    "01" -> Pair(1, "F")
                                    "03" -> Pair(2, "B")
                                    "80" -> Pair(3, "NV")
                                    else -> Pair(0, "")
                                }

                                if (selectedOption == "80") {

                                    sendPaymentViewModel.savePayment(

                                        printerOn = printerOn,
                                        token = token ?: "",
                                        actions = actions,
                                        attributes = emptyList(),
                                        boxes = paymentBoxes,
                                        charges = charges,
                                        currency_type_id = "PEN",
                                        customer_id = clienteSeleccionado?.id ?: 1,
                                        date_of_issue = date_of_issue,
                                        discounts = emptyList(),
                                        establishment_id = establishment_id,
                                        exchange_rate_sale = 0.0,
                                        guides = guides,
                                        afectar_caja = true,
                                        difference = 0.0,
                                        items = itemsFormateados,
                                        method_pay = metodoPagoSeleccionado?.description ?: "Efectivo",
                                        operation_type_id = "0101",
                                        payments = emptyList(),
                                        restaurant = false,
                                        observation = observation,
                                        series_id = when (serieSeleccionada) {
                                            "F001" -> 1
                                            "B001" -> 2
                                            "NV01" -> 10
                                            else -> 0
                                        },
                                        time_of_issue = currentTime,
                                        total = total,
                                        total_advances = 0.0,
                                        total_base_isc = 0.0,
                                        total_base_other_taxes = 0.0,
                                        total_charge = 0.0,
                                        total_discount = 0.0,
                                        total_exonerated = totalExonerado,
                                        total_exportation = 0.0,
                                        total_free = 0.0,
                                        total_igv = totalIgv,
                                        total_isc = 0.0,
                                        total_other_taxes = 0.0,
                                        total_payment = 0.0,
                                        total_prepayment = total,
                                        total_rounded = 0.0,
                                        total_taxed = totalGravado,
                                        total_taxes = totalIgv,
                                        total_unaffected = 0.0,
                                        total_value = total,
                                        generate = false,
                                        prefix = when (selectedOption) {
                                            "01" -> "F"
                                            "03" -> "B"
                                            "80" -> "NV"
                                            else -> ""
                                        },
                                        total_balance = 0.0,
                                        tasadefault = 0.0,
                                        month = 0,
                                        user_id = 2,
                                        type_payment = "",
                                    ) { success ->
                                        if (success) {
                                            // Limpiar los datos de pago
                                            paymentBoxes = emptyList()
                                            cashViewModel.clearAll()
                                            // Navegar a la pantalla de cashes
                                            navController.navigate("cashes") {
                                                popUpTo("payment") { inclusive = true }
                                            }
                                        } else {
                                            // Manejar error si lo deseas
                                        }
                                        showDialog = false
                                    }
                                } else {
                                    sendPaymentViewModel.saveDocument(
                                        printerOn = printerOn,
                                        token = token ?: "",
                                        actions = actions,
                                        attributes = emptyList(),
                                        boxes = paymentBoxes,
                                        charges = charges,
                                        currency_type_id = "PEN",
                                        customer_id = clienteSeleccionado?.id ?: 1,
                                        date_of_issue = date_of_issue,
                                        discounts = emptyList(),
                                        establishment_id = establishment_id,
                                        exchange_rate_sale = 0.0,
                                        guides = guides,
                                        afectar_caja = true,
                                        items = itemsFormateados,
                                        method_pay = metodoPagoSeleccionado?.description ?: "Efectivo",
                                        operation_type_id = "",
                                        payments = emptyList(),
                                        restaurant = false,
                                        observation = observation,
                                        series_id = when (serieSeleccionada) {
                                            "F001" -> 1
                                            "B001" -> 2
                                            "NV01" -> 10
                                            else -> 0
                                        },
                                        time_of_issue = currentTime,
                                        total = total,
                                        total_base_isc = 0.0,
                                        total_base_other_taxes = 0.0,
                                        total_charge = 0.0,
                                        total_discount = 0.0,
                                        total_exonerated = totalExonerado,
                                        total_exportation = 0.0,
                                        total_free = 0.0,
                                        total_igv = totalIgv,
                                        total_isc = 0.0,
                                        total_other_taxes = 0.0,
                                        total_payment = 0.0,
                                        total_prepayment = total,
                                        total_rounded = 0.0,
                                        total_taxed = totalGravado,
                                        total_taxes = totalIgv,
                                        total_unaffected = 0.0,
                                        total_value = total,
                                        user_id = 2,
                                        document_type_id = when (selectedOption) {
                                            "01" -> "01"
                                            "03" -> "03"
                                            else -> null
                                        },
                                        number = "#",
                                        payment_condition_id = "01",
                                        total_base_igv = totalGravado,
                                        generar_document = "Si",
                                        additional_information = additional_information,
                                        purchase_order = purchase_order


                                    ) { success ->
                                        if (success) {
                                            // Limpiar los datos de pago
                                            paymentBoxes = emptyList()
                                            cashViewModel.clearAll()
                                            // Navegar a la pantalla de cashes
                                            navController.navigate("cashes") {
                                                popUpTo("payment") { inclusive = true }
                                            }
                                        } else {
                                            // Manejar error si lo deseas
                                        }
                                    }
                                }
                                showDialog = false
                            }



                        )
                }*/
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal para crear nuevo cliente - NUEVO
    if (showAddClientModal && tables != null) {
        FormPerson(
            countries = tables!!.countries,
            departments = tables!!.departments,
            provinces = tables!!.provinces,
            districts = tables!!.districts,
            identityDocumentTypes = tables!!.identity_document_types,
            token = token ?: "",
            SavePerson = { newPerson ->
                // Esta función se llama cuando se guarda exitosamente
                showAddClientModal = false

                // Buscar el cliente recién creado en la lista
                val newClient = clientes.find { it.number == newPerson.number }
                if (newClient != null) {
                    clienteSeleccionado = newClient
                    whatsapp = newClient.telephone ?: ""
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
                    whatsapp = realClient.telephone ?: ""
                } else {
                    // Usar el temporal si no se encuentra (poco probable)
                    clienteSeleccionado = newClient
                }
            },
            tipoComprobante = selectedOption // Pasar el tipo de comprobante
        )
    }
}

@Composable
fun SerieField(serieNumero: String) {
    var serie by remember { mutableStateOf("") }

    TextField(
        value = serieNumero,
        onValueChange = {},
        label = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Numbers,
                    contentDescription = "Serie y número",
                    tint = if (serieNumero.isNotEmpty()) Color(0xFF003366) else Color(0xFF999999),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Serie y Número",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        readOnly = true,
        enabled = false,
        modifier = Modifier.fillMaxWidth(),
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
                        color = if (vendedor.isNotEmpty()) Color(0xFF003366) else Color(0xFF003366).copy(
                            alpha = 0.6f
                        ),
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
fun ConfirmationDialog(onDismiss: () -> Unit, onConfirm: (printerOn: Boolean) -> Unit) {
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
                    onConfirm(true)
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
                onClick = {
                    onConfirm(false)
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color(0xFFB00020) // Color rojo para el botón de rechazo
                )
            ) {
                Text("No")
            }
        },
    )
}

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

@Composable
fun SearchableDropdownClientes(
    token: String,
    clientes : List<Persons>,
    selectedCliente: Persons?,
    onClienteSelected: (Persons?) -> Unit,
    viewModel: SearchCustomerViewModel = viewModel()
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val clientes by viewModel.clientes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val context = LocalContext.current

    // Inicializar API
    LaunchedEffect(Unit) {
        val fqdn = getSavedFqdn(context)
        if (!fqdn.isNullOrEmpty()) {
            viewModel.initializeApiService(fqdn)
        }
    }

    // Buscar en el servidor cuando cambia el texto
    LaunchedEffect(searchQuery) {
        if (searchQuery.length >= 3) {
            viewModel.searchClientes(token, searchQuery)
            expanded = true
        } else {
            viewModel.clearClientes()
        }
    }

    // Autoselección si hay 1 resultado exacto
    LaunchedEffect(clientes) {
        if (clientes.size == 1 && searchQuery.length >= 3) {
            val unico = clientes.first()
            if (searchQuery == unico.number || searchQuery.equals(unico.name, ignoreCase = true)) {
                onClienteSelected(unico)
                searchQuery = "${unico.number} - ${unico.name}"
                expanded = false
                viewModel.clearClientes()
            }
        }
    }

    Box {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                if (it.isBlank()) {
                    onClienteSelected(null)
                    viewModel.clearClientes()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar cliente") },
            trailingIcon = {
                Row {
                    if (searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar",
                            modifier = Modifier
                                .clickable {
                                    searchQuery = ""
                                    onClienteSelected(null)
                                    viewModel.clearClientes()
                                    expanded = false
                                }
                                .padding(end = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Abrir",
                        modifier = Modifier.clickable {
                            if (clientes.isNotEmpty()) expanded = !expanded
                        }
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 250.dp)
                .background(Color.White)
        ) {
            when {
                isLoading -> {
                    DropdownMenuItem(
                        text = { Text("Buscando...") },
                        onClick = {},
                        enabled = false
                    )
                }

                clientes.isEmpty() && searchQuery.length >= 3 -> {
                    DropdownMenuItem(
                        text = { Text("Sin resultados") },
                        onClick = {},
                        enabled = false
                    )
                }

                else -> {
                    clientes.take(5).forEach { cliente ->
                        DropdownMenuItem(
                            text = { Text("${cliente.number} - ${cliente.name}") },
                            onClick = {
                                onClienteSelected(cliente)
                                searchQuery = "${cliente.number} - ${cliente.name}"
                                expanded = false
                                viewModel.clearClientes()
                            }
                        )
                    }
                }
            }
        }
    }
}







