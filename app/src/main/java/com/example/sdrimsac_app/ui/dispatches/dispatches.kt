package com.example.sdrimsac_app.ui.dispatches

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.sdrimsac_app.ViewModel.USBViewModel
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.DispatchesViewModel
import com.example.sdrimsac_app.ViewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import com.example.sdrimsac_app.factory.USBViewModelFactory
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Dispatches
import com.example.sdrimsac_app.repository.printRepository.USBConnectionService
import com.example.sdrimsac_app.ui.components.ActionButtonsSection
import com.example.sdrimsac_app.ui.components.AppHeaderWithAction
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.AutoScrollingTextSimple
import com.example.sdrimsac_app.ui.components.DropdownSelector
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.components.PrintErrorDialog
import com.example.sdrimsac_app.ui.components.SearchTextField
import com.example.sdrimsac_app.ui.invoice.PdfTicketDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File

@Composable
fun DispatchesScreen(navController: NavHostController, dispatchesViewModel: DispatchesViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeaderWithAction(
            title = "Guías de Remisión",
            titleIcon = Icons.Default.LocalShipping,
            actionIcon = Icons.Default.Add,
            navController = navController,
            onActionClick = { navController.navigate("createDispatches")}
        )

        Spacer(modifier = Modifier.height(10.dp))

        DispatchesCardScreen(dispatchesViewModel = dispatchesViewModel, navController = navController)
    }

}

@Composable
fun DispatchesCardScreen (
    dispatchesViewModel: DispatchesViewModel, navController: NavController
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by dispatchesViewModel.pdfResponse.observeAsState()
    val isLoadings by dispatchesViewModel.isLoading.observeAsState(false)
    val error by dispatchesViewModel.error.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) }
    var lastProcessedPdf by remember { mutableStateOf<ResponseBody?>(null) }

    //Obtener ViewModel de impresión
    val activity = context as ComponentActivity
    val printViewModel: BluetoothPrintViewModel = viewModel(
        activity,
        factory = BluetoothPrintViewModelFactory(context)
    )

    val selectedDevice by printViewModel.selectedDevice.collectAsState()
    val isBluetoothConnected = selectedDevice?.isConnected == true
    //Obtener ViewModel de impresión Ethernet
    val ethernetViewModel: EthernetPrintViewModel = viewModel(
        factory = EthernetPrintViewModelFactory(context)
    )
    //Verificar si Ethernet está conectado
    val isEthernetConfigured = ethernetViewModel.ipAddress.isNotBlank() &&
            ethernetViewModel.port.isNotBlank()

    // Obtener ViewModel de impresión USB
    val usbViewModel: USBViewModel = viewModel(
        activity,
        factory = USBViewModelFactory(context)
    )

    val isUsbConnected by USBConnectionService.isConnected.collectAsState()

    var showPrintErrorDialog by remember { mutableStateOf(false) }
    var printErrorMessage by remember { mutableStateOf("") }

    val fqdn = getSavedFqdn(context) ?: ""
    val coroutineScope = rememberCoroutineScope()
    //Diálogo de error de impresión
    if (showPrintErrorDialog) {
        PrintErrorDialog(
            message = printErrorMessage,
            onDismiss = { showPrintErrorDialog = false },
            onConfigure = {
                showPrintErrorDialog = false
                navController.navigate("print")
            }
        )
    }
    //Función para manejar la impresión
    fun handlePrint(doc: Dispatches) {
        dispatchesViewModel.resetPdfState()
        printAfterDownload = true
        if (isUsbConnected) {
            dispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isBluetoothConnected) {
            dispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isEthernetConfigured) {
            // Llamar dentro de una corrutina
            coroutineScope.launch {
                try {
                    val isReachable = withContext(Dispatchers.IO) {
                        ethernetViewModel.testBasicConnection()
                    }
                    if (isReachable) {
                        dispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                    } else {
                        printErrorMessage = "No se puede conectar a la impresora Ethernet. Verifica la configuración."
                        showPrintErrorDialog = true
                    }
                } catch (e: Exception) {
                    Log.e("InvoiceScreen", "Error al verificar la impresora Ethernet: ${e.message}")
                    printErrorMessage = "Error al verificar la conexión Ethernet: ${e.message}"
                    showPrintErrorDialog = true
                }
            }
        }
    }

//    LaunchedEffect(Unit) {
//        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
//        val token = prefs.getString("token", null)
//        val fqdn = getSavedFqdn(context)
//        Log.d("dispatches", "Token obtenido en LaunchedEffect: $token")
//        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
//            dispatchesViewModel.RecordDispatches(token, fqdn)
//        } else {
//            Log.e("DispatchesScreen", "Token o FQDN no disponibles")
//        }
//    }

    //Manejar respuesta PDF
    LaunchedEffect(pdfResponse) {
        if (pdfResponse != null && pdfResponse != lastProcessedPdf) {
            try {
                val file = File(context.cacheDir, "temp_${System.currentTimeMillis()}.pdf")
                file.outputStream().use { output ->
                    pdfResponse!!.byteStream().copyTo(output)
                }
                pdfFilePath = file.absolutePath
                if (printAfterDownload) {
                    if (isUsbConnected) {
                        usbViewModel.printPdfContent(file.absolutePath)
                    } else if (isBluetoothConnected) {
                        printViewModel.printPdfContent(file.absolutePath)
                    } else if (isEthernetConfigured) {
                        ethernetViewModel.printPdfContent(file.absolutePath)
                    }
                    printAfterDownload = false
                } else {
                    showPdfDialog = true
                }
            } catch (e: Exception) {
                Log.e("DispatchesCardScreen", "Error al guardar el PDF: ${e.message}")
            } finally {
                //Resetear el estado del PDF despues de procesarlo
                dispatchesViewModel.resetPdfState()
            }
        }
    }
    //Resetear al cerrar el diálogo
    if (showPdfDialog && pdfFilePath != null) {
        PdfTicketDialog(
            pdfFilePath = pdfFilePath!!,
            onDismiss = {
                showPdfDialog = false
                pdfFilePath = null
                dispatchesViewModel.resetPdfState()
            }
        )
    }
    //Estado para rastrear si estamos en esta pantalla
    var isScreenActive by remember { mutableStateOf(true) }
    //Limpiar estado cuando el composable sale de la composición
    DisposableEffect(Unit) {
        isScreenActive = true
        onDispose {
            isScreenActive = false
            //Resetear el estado del ViewModel al salir de la pantalla
            dispatchesViewModel.resetPdfState()
        }
    }
    // Agrega estado para el texto de búsqueda
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Todos") }

    // Opciones de estados
    val statusOptions = listOf("Todos", "Registrado", "Aceptado", "Rechazado", "Anulado", "Por anular")

    val dispatches = remember(token, fqdn, searchQuery) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            val searchNumber = if (searchQuery.isNotBlank()) searchQuery.trim() else null

            dispatchesViewModel.RecordsDispatches(
                token = token,
                fqdn = fqdn,
                number = searchNumber
            )
        } else {
            flowOf(PagingData.empty())
        }
    }.collectAsLazyPagingItems()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Fila para el buscador y el selector de estado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Campo de búsqueda (ocupa 70% del ancho)
            SearchTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Buscar comprobantes...",
                modifier = Modifier
                    .weight(0.7f)
                    .height(56.dp)
            )

            // Selector de estados reutilizable (ocupa 30% del ancho)
            DropdownSelector(
                selectedOption = selectedStatus,
                onOptionSelected = { selectedStatus = it },
                options = statusOptions,
                modifier = Modifier
                    .weight(0.3f)
                    .height(56.dp),
                label = "Estado"
            )
        }
        // Lista de despachos con paginación
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (isLoadings && dispatches.itemCount == 0) {
                item {
                    LoadingDataCard()
                }
            }

            error?.let { errorMessage ->
                item {
                    ErrorViewSin(errorMessage = errorMessage)
                }
            }

            if (!isLoadings && dispatches.itemCount == 0 && error == null) {
                item {
                    EmptyListMessage(itemName = "Guías de Remisión")
                }
            }

            items(dispatches.itemCount) { index ->
                val doc = dispatches[index]
                doc?.let {
                    DispatchesCard(
                        doc = it,
                        dispatchesViewModel = dispatchesViewModel,
                        fqdn = fqdn,
                        token = token,
                        onPrintClick = { handlePrint(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun DispatchesCard(
    doc: Dispatches,
    dispatchesViewModel: DispatchesViewModel,
    fqdn: String,
    token: String? = null,
    onPrintClick: () -> Unit
) {
    var showOptionsDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Observar el estado de pdfResponse para resetear isProcessing
    val pdfResponse by dispatchesViewModel.pdfResponse.observeAsState()
    LaunchedEffect(pdfResponse) {
        isProcessing = false
    }

    Card(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Header con estado y número de document
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(status = doc.state_type_description)

                Text(
                    text = doc.number,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            // Row principal: Información a la izquierda, Iconos a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Información completa (lado izquierdo)
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    // Información del cliente
                    CustomerInfoSection(doc = doc)
                }
                Spacer(modifier = Modifier.width(8.dp))
                // Acciones (lado derecho)
                ActionButtonsSection(
                    onPdfClick = {
                        if (!isProcessing) {
                            isProcessing = true
                            dispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                        }
                    },
                    onOptionsClick  = { showOptionsDialog = true },
                    onWhatsAppClick = { /* Implementar */ },
                    onPrintClick = {
                        onPrintClick
                    }

                )
            }
        }
    }
    //Mostrar diálogo de opciones
    if (showOptionsDialog) {
        OptionsDialog(
            doc = doc,
            onDismiss = { showOptionsDialog = false },
            onOptionSelected = { option ->
                //Manejar la opción seleccionada
                when (option) {
                    "Volver a Recrear" -> { /* ... */ }
                    "Guía de Remisión" -> { /* ... */ }
                    "Nota de Crédito CPE" -> { /* ... */ }
                    "Validar CPE" -> { /* ... */ }
                    "Anulado Interno" -> { /* ... */ }
                    "Anulado Sunat" -> { /* ... */ }
                }
            }
        )
    }
}

@Composable
private fun StatusChip(status: String) {
    val (backgroundColor, textColor) = when (status) {
        "Aceptado" -> Pair(Color(0xFF4CAF50), Color.White)
        "Rechazado" -> Pair(Color(0xFF000000), Color.White)
        "Enviado" -> Pair(Color(0xFFEAD638), Color.Black)
        "Por anular" -> Pair(Color(0xFFEAD638), Color.Black)
        "Anulado" -> Pair(Color(0xFFE53E3E), Color.White)
        else -> Pair(Color(0xFF848484), Color.White)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        modifier = Modifier.padding(0.dp)
    ) {
        Text(
            text = status,
            color = textColor,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun CustomerInfoSection(doc: Dispatches) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFf0f6ff),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AutoScrollingTextSimple(
                    text = doc.customer_name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            if (doc.customer_number.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = Color(0xFF6a6a6a),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = doc.customer_number,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6a6a6a), // Color azul oscuro
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = Color(0xFF003366).copy(alpha = 0.2f)
            )
            // Total y Fecha en la misma fila
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Fecha (lado derecho)
                InfoItem(
                    icon = Icons.Default.Schedule,
                    label = "Fecha de Emisión",
                    value = doc.created_at.take(16)
                )

                // Fecha (lado derecho)
                InfoItem(
                    icon = Icons.Default.Schedule,
                    label = "Fecha de Envío",
                    value = doc.date_of_shipping
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Vendedor (fila separada)
                InfoItem(
                    icon = Icons.Default.Person,
                    label = "Usuario",
                    value = doc.user_name
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    label: String,
    value: String,
    isHighlighted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isHighlighted) MaterialTheme.colorScheme.primary
            else Color(0xFF6a6a6a),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF6a6a6a), // Color gris oscuro
            )
            AutoScrollingTextSimple(
                text = value,
                fontSize = if (isHighlighted) 16.sp else 14.sp,
                fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                color = if (isHighlighted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun OptionsDialog(
    doc: Dispatches,
    onDismiss: () -> Unit,
    onOptionSelected: (String) -> Unit
) {
    val baseOptions = listOf(
        Pair("Volver a Recrear", Icons.Default.Refresh),
        Pair("Guía de Remisión", Icons.Default.Assignment),
        Pair("Nota de Crédito CPE", Icons.Default.MonetizationOn),
        Pair("Validar CPE", Icons.Default.Verified)
    )

    val dynamicOptions = buildList {
        addAll(baseOptions)
        if (doc.state_type_description == "Registrado") {
            add(Pair("Anulado Interno", Icons.Default.Block))
        }
        if (doc.state_type_description == "Aceptado") {
            add(Pair("Anulado Sunat", Icons.Default.Cancel))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Opciones del documento",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF003366)
                    )
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dynamicOptions.forEach { (text, icon) ->
                    OutlinedButton(
                        onClick = {
                            onOptionSelected(text)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF003366).copy(alpha = 0.3f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF003366)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = text,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(text)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFD32F2F)
                ),
                border = BorderStroke(1.dp, Color(0xFFD32F2F).copy(alpha = 0.5f))
            ) {
                Text("Cancelar")
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.wrapContentHeight()
    )
}
