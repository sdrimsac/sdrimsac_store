package com.example.sdrimsac_app.ui.purchases

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.sdrimsac_app.ui.components.DatePickerModal
import com.example.sdrimsac_app.ui.components.SelectorTarjeta
import com.example.sdrimsac_app.ui.components.SwitchTarjeta
import com.example.sdrimsac_app.ui.components.TextFieldTarjeta

@Composable
fun CreatePurchasesScreen( navController: NavController) {
    // Variables para los campos
    val documentos = listOf("Dni", "Pasaporte", "Carnet de extranjería")
    var document_type_id by remember { mutableStateOf(documentos.first()) }
    var series by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var series_guia by remember { mutableStateOf("") }
    var number_guia by remember { mutableStateOf("") }
    var date_of_issue by remember { mutableStateOf("") }
    var date_of_due by remember { mutableStateOf("") }
    var supplier_id by remember { mutableStateOf("") }
    val monedas = listOf("Soles", "Dólares", "Euros")
    var currency_type_id by remember { mutableStateOf("") }
    var exchange_rate_sale by remember { mutableStateOf("") }
    var includes by remember { mutableStateOf(false) }
    // Variables para los campos de pago
    var has_payment by remember { mutableStateOf(false) }
    var customer_id by remember { mutableStateOf("") }
    val formaPago = listOf("Efectivo", "Tarjeta de crédito", "Transferencia bancaria")
    var payment_method_type_id by remember { mutableStateOf(formaPago.first()) }
    val formaDestino = listOf("Local", "Nacional", "Internacional")
    var payment_destination_id by remember { mutableStateOf(formaDestino.first()) }
    var reference by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("") }

    var showDateIssuePicker by remember { mutableStateOf(false) }
    var showDateDuePicker by remember { mutableStateOf(false) }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Crear",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Carrito de compras",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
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
                SelectorTarjeta(
                    label = "Tipo de comprobante",
                    valorSeleccionado = document_type_id,
                    opciones = documentos,
                    icono = Icons.Default.Description,
                    onValorSeleccionado = { document_type_id = it },
                )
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
                        .padding(end = 8.dp),
                )

                TextFieldTarjeta(
                    value = number,
                    onValueChange = { number = it },
                    label = "Número",
                    placeholder = "Número",
                    modifier = Modifier.weight(1f),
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
                    value = series_guia,
                    onValueChange = { series_guia = it },
                    label = "Serie guía",
                    placeholder = "Serie guía",
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )

                TextFieldTarjeta(
                    value = number_guia,
                    onValueChange = { number_guia = it },
                    label = "Número guía",
                    placeholder = "Número guía",
                    modifier = Modifier.weight(1f),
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
                    value = date_of_issue,
                    onValueChange = { date_of_issue = it },
                    label = "F. Emisión",
                    placeholder = "Fecha ",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDateIssuePicker = true }
                        .padding(end = 8.dp),
                    trailingIcon = {
                        IconButton(onClick = { showDateIssuePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Seleccionar fecha",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    readOnly = true
                )

                // DatePicker para fecha de emisión
                if (showDateIssuePicker) {
                    DatePickerModal(
                        onDateSelected = { selectedDate ->
                            date_of_issue = selectedDate
                            showDateIssuePicker = false
                        },
                        onDismiss = { showDateIssuePicker = false }
                    )
                }

                TextFieldTarjeta(
                    value = date_of_due,
                    onValueChange = { date_of_due = it },
                    label = "F. Vencimiento",
                    placeholder = "Fecha",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showDateDuePicker = true },
                    trailingIcon = {
                        IconButton(onClick = { showDateDuePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Seleccionar fecha",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    readOnly = true
                )

                // DatePicker para fecha de emisión
                if (showDateDuePicker) {
                    DatePickerModal(
                        onDateSelected = { selectedDate ->
                            date_of_due = selectedDate
                            showDateDuePicker = false
                        },
                        onDismiss = { showDateDuePicker = false }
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
                    value = supplier_id,
                    onValueChange = { supplier_id = it },
                    label = "Proveedor",
                    placeholder = "Proveedor",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SelectorTarjeta(
                    label = "Moneda",
                    valorSeleccionado = currency_type_id,
                    opciones = monedas,
                    icono = Icons.Default.Description,
                    onValorSeleccionado = { currency_type_id = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                TextFieldTarjeta(
                    value = exchange_rate_sale,
                    onValueChange = { exchange_rate_sale = it },
                    label = "Tipo de cambio",
                    placeholder = "Tipo de cambio",
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwitchTarjeta(
                    checked = includes,
                    onCheckedChange = { includes = it },
                    label = "Incluye IGV"
                )
            }
        }
    }
}