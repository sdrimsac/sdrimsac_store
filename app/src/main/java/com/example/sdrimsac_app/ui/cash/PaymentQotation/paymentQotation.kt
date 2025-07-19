package com.example.sdrimsac_app.ui.cash.PaymentQotation

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.models.Persons
import com.example.sdrimsac_app.ui.components.SearchableDropdownClientes
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ui.components.DatePickerModal
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta
import com.example.sdrimsac_app.ui.maintenance.persons.FormPerson
import com.example.sdrimsac_app.viewModel.PersonTablesViewModel
import com.example.sdrimsac_app.viewModel.PersonViewModel
import com.example.sdrimsac_app.viewModel.ShopViewModel
import com.example.sdrimsac_app.viewModel.sendPaymentQotationViewModel
import com.example.sdrimsac_app.models.Actions
import com.example.sdrimsac_app.models.AffectationIgvType
import com.example.sdrimsac_app.models.Item
import com.example.sdrimsac_app.models.ItemCash
import com.example.sdrimsac_app.models.ItemWarehouse
import com.example.sdrimsac_app.models.LocalOrden
import com.example.sdrimsac_app.models.QuotationItem
import com.example.sdrimsac_app.ui.cash.payment.ActionButton


@Composable
fun QuotationForm(navController: NavHostController) {

    var date_of_issue by remember { mutableStateOf("") }
    var date_of_due by remember { mutableStateOf("") }
    var dateOfIssue by remember { mutableStateOf("") }
    var dateOfDue by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var timeOfIssue by remember { mutableStateOf("") }
    var time_of_issue by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    val personViewModel: PersonViewModel = viewModel()
    val clientes by personViewModel.clientes.observeAsState(emptyList())
    val personTablesViewModel: PersonTablesViewModel = viewModel()
    val tables by personTablesViewModel.personTables.observeAsState()
    var showAddClientModal by remember { mutableStateOf(false) }
    var showDateOfIssuePicker by remember { mutableStateOf(false) }
    val sendPaymentQotationViewModel: sendPaymentQotationViewModel = viewModel()
    val actions = Actions(format_pdf = "a4")
    var clienteSeleccionado by remember { mutableStateOf<Persons?>(null) }
    val filteredClientes = remember { mutableStateListOf<Persons>() }
    val context = LocalContext.current
    fun getSavedFqdn(context: Context): String? {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("fqdn", null)
    }

    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)
    val fqdn = getSavedFqdn(context)
    var showDateOfDuePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
            personTablesViewModel.RecordsTables(token, fqdn) // Cargar tablas
        }
    }

    fun recargarClientes() {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            personViewModel.RecordsClients(token, fqdn)
        }
    }

    LaunchedEffect(Unit) {
        val fqdn = com.example.sdrimsac_app.getSavedFqdn(context) ?: ""
        sendPaymentQotationViewModel.initializeApiService(fqdn)
    }

    val ShopViewModel: ShopViewModel = viewModel(LocalContext.current as ComponentActivity)
    //val total = itemsFormateados.sumOf { it.total }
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

    fun formatearItems(
        items: List<ItemCash>,
        porcentajeIgv: Double = 18.0,
        almacenId: Int = 1
    ): List<QuotationItem> {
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

            val item = Item(
                id = item.id,
                description = item.description,
                max_quantity = item.max_quantity,
                max_quantity_description = item.max_quantity_description,
                internal_id = item.internal_id,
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
                presentation = "",
                calculate_quantity = item.calculate_quantity,
                full_description = item.full_description ?: "",
                currency_type_symbol = item.currency_type_symbol ?: "S/.",
                warehouses = warehouses
            )

            QuotationItem(
                item_id = item.id,
                affectation_igv_type_id = tipoAfectacionIgv,
                //affectation_igv_type =  affectationIgvType,
                affectation_igv_type = listOf(affectationIgvType),
                attributes = emptyList<Any>(),
                charges = emptyList<Any>(),
                currency_type_id = (item.currency_type_id ?: "PEN"),
                discounts = emptyList<Any>(),
                input_unit_price_value = precioUnitario,
                item = item,
                percentage_igv = porcentajeIgv.toDouble(),
                percentage_isc = 0.0,
                percentage_other_taxes = 0.0,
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
                name_product_pdf = null,
                record_id = null,
                data_item_lot_group = emptyList<Any>(),
                //amount_plastic_bag_taxes = item.amount_plastic_bag_taxes,
                //has_igv = item.has_igv ?: false,
                total_base_igv_without_rounding = totalGravado,
                total_igv_without_rounding = totalIgv,
                total_taxes_without_rounding = totalIgv,
                total_value_without_rounding = valorTotal,
                total_without_rounding = valorTotal + totalIgv,
                system_isc_type_id = null,
            )
        }
    }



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
                    text = "COTIZAR",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Caja",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEAF0F4)) // Fondo suave
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                            formKey++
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Fecha de emisión
                TextFieldTarjeta(
                    value = date_of_issue,
                    onValueChange = { },
                    label = "F. emisión",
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
                    readOnly = true
                )

                if (showDateOfIssuePicker) {
                    DatePickerModal(
                        onDateSelected = { selectedDate ->
                            val parts = selectedDate.split("/")
                            //date_of_issue = selectedDate
                            if (parts.size == 3) {
                                val (day, month, year) = parts
                                date_of_issue = "$year-$month-$day"
                            }
                            showDateOfIssuePicker = false
                        },
                        onDismiss = { showDateOfIssuePicker = false }
                    )
                }

                // Fecha de vencimiento
                TextFieldTarjeta(
                    value = date_of_due,
                    onValueChange = { },
                    label = "Vencimiento",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDateOfDuePicker = true }, // Usa la nueva variable
                    trailingIcon = {
                        IconButton(onClick = {
                            showDateOfDuePicker = true
                        }) { // Usa la nueva variable
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Seleccionar fecha",
                                tint = Color(0xFF003366)
                            )
                        }
                    },
                    readOnly = true
                )

                if (showDateOfDuePicker) { // Usa la nueva variable
                    DatePickerModal(
                        onDateSelected = { selectedDate ->
                            val parts = selectedDate.split("/")
                            //date_of_issue = selectedDate
                            if (parts.size == 3) {
                                val (day, month, year) = parts
                                date_of_due = "$year-$month-$day"
                            }
                            //date_of_due = selectedDate
                            showDateOfDuePicker = false
                        },
                        onDismiss = { showDateOfDuePicker = false }
                    )
                }
            }

            // Campo referencia (borde morado redondeado)
            TextFieldTarjeta(
                value = reference,
                onValueChange = { reference = it },
                label = "Vendedor",
                modifier = Modifier
                    .fillMaxWidth(),
                singleLine = true
            )

            // Campo descripción (redondeado completo)
            TextFieldTarjeta(
                value = description,
                onValueChange = { description = it },
                label = "Descripción",
                modifier = Modifier
                    .fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Botones
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8EB49C)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancelar")
                }

                ActionButton(
                    text = "Cotizar",
                    icon = Icons.Default.Payment,
                    backgroundColor = Color(0xFF003366),
                    modifier = Modifier.weight(1f)
                ) {
                    val itemsFormateados = formatearItems(itemsCash)
                    val currentTime = java.time.LocalTime.now()
                    val formatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")
                    time_of_issue = currentTime.format(formatter)

                    val totalExonerado = itemsFormateados.sumOf {
                        if (it.affectation_igv_type_id == "20") it.total_value else 0.0
                    }

                    val totalGravado = itemsFormateados.sumOf {
                        if (it.affectation_igv_type_id == "10") it.total_value else 0.0
                    }

                    val totalIgv = itemsFormateados.sumOf { it.total_igv }

                    val total = itemsFormateados.sumOf { it.total }

                    /*val quotationRequest = QuotationRequest(
                        account_number = "",
                        actions = actions,
                        active_terms_condition = false,
                        additional_information = null,
                        attributes = emptyList(),
                        charges = emptyList(),
                        currency_type_id = "PEN",
                        customer_id = clienteSeleccionado?.id ?: 0,
                        date_of_due = date_of_due,
                        date_of_issue = date_of_issue,
                        delivery_date = "",
                        description = description,
                        discounts = emptyList(),
                        establishment_id = 1,
                        exchange_rate_sale = 1.0,
                        guides = emptyList(),
                        items = formatearItems(itemsCash),
                        operation_type_id = "0101",
                        payment_method_type_id = "01",
                        payments = emptyList(),
                        prefix = "COT",
                        purchase_order = null,
                        sale_opportunity_id = null,
                        shipping_address = null,
                        terms_condition = null,
                        time_of_issue = time_of_issue,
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
                        total_prepayment = 0.0,
                        total_taxed = totalGravado,
                        total_taxes = totalIgv,
                        total_unaffected = 0.0,
                        total_value = total
                    )

                    sendPaymentQotationViewModel.saveQotation(
                        token = token ?: "",
                        quotationRequest = quotationRequest // Aquí está la corrección principal
                    ) { success ->
                        if (success) {
                            navController.navigate("cashes") {
                                popUpTo("payment") { inclusive = true }
                            }
                        }
                    }*/

                    sendPaymentQotationViewModel.saveQotation(
                        token = token ?: "",
                        account_number = "",
                        actions = actions,
                        active_terms_condition = false,
                        additional_information = null,
                        attributes = emptyList(),
                        charges = emptyList(),
                        currency_type_id = "PEN",
                        customer_id = clienteSeleccionado?.id ?: 0,
                        date_of_due = date_of_due,
                        date_of_issue = date_of_issue,
                        delivery_date = "",
                        description = description,
                        discounts = emptyList(),
                        establishment_id = 1,
                        exchange_rate_sale = 1.0,
                        guides = emptyList(),
                        items = formatearItems(itemsCash),
                        operation_type_id = "0101",
                        payment_method_type_id = "01",
                        payments = emptyList(),
                        prefix = "COT",
                        purchase_order = null,
                        sale_opportunity_id = null,
                        shipping_address = null,
                        terms_condition = null,
                        time_of_issue = time_of_issue,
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
                        total_prepayment = 0.0,
                        total_taxed = totalGravado,
                        total_taxes = totalIgv,
                        total_unaffected = 0.0,
                        total_value = total
                    ) { success ->
                        if (success) {
                            navController.navigate("cashes") {
                                popUpTo("payment") { inclusive = true }
                            }
                        }
                    }
                }
            }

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
                        recargarClientes()
                    },
                    onClientCreated = { newClient ->
                        //Buscar el cliente real en la lista recargada
                        val realClient = clientes.find { it.number == newClient.number }
                        if (realClient != null) {
                            clienteSeleccionado = realClient
                            whatsapp = realClient.telephone ?: ""
                        } else {
                            // Usar el temporal si no se encuentra (poco probable)
                            clienteSeleccionado = newClient
                        }
                    },
                    //tipoComprobante = selectedOption // Pasar el tipo de comprobante
                )
            }
        }
    }
}



