package com.example.sdrimsac_app.ui.invoice.receipts_invoices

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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.USBViewModel
import com.example.sdrimsac_app.viewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.viewModel.DocumentViewModel
import com.example.sdrimsac_app.viewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Documents
import com.example.sdrimsac_app.ui.components.ActionButtonsSection
import com.example.sdrimsac_app.ui.components.AppHeader
import com.example.sdrimsac_app.ui.components.AutoScrollingTextSimple
import com.example.sdrimsac_app.ui.components.DropdownSelector
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.ErrorViewSin
import com.example.sdrimsac_app.ui.invoice.PdfTicketDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.PrintErrorDialog
import com.example.sdrimsac_app.ui.components.SearchTextField
import kotlinx.coroutines.flow.flowOf
import com.example.sdrimsac_app.factory.USBViewModelFactory
import com.example.sdrimsac_app.repository.printRepository.USBConnectionService

@Composable
fun ReceiptsInvoicesScreen(navController: NavController, documentViewModel: DocumentViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9))
    ) {
        AppHeader(
            title = "Factura y Boleta",
            icon = Icons.Default.Description,
            navController = navController
        )

        InvoicesReceiptsScreen(documentViewModel = documentViewModel, navController = navController)
    }
}

@Composable
fun InvoicesReceiptsScreen (
    documentViewModel: DocumentViewModel, navController: NavController
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by documentViewModel.pdfResponse.observeAsState()
    val isLoadings by documentViewModel.isLoading.observeAsState(false)
    val error by documentViewModel.error.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) } // Nuevo estado
    var lastProcessedPdf by remember { mutableStateOf<ResponseBody?>(null) }

    // Obtener ViewModel de impresión
    val activity = context as ComponentActivity
    val printViewModel: BluetoothPrintViewModel = viewModel(
        activity,
        factory = BluetoothPrintViewModelFactory(context) // Solo contexto
    )

    val selectedDevice by printViewModel.selectedDevice.collectAsState()
    val isBluetoothConnected = selectedDevice?.isConnected == true

    // Obtener ViewModel de impresión Ethernet
    val ethernetViewModel: EthernetPrintViewModel = viewModel(
        factory = EthernetPrintViewModelFactory(context)
    )

    // Verificar si Ethernet está configurado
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

    // Diálogo de error de impresión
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
    // Función para manejar la impresión
    fun handlePrint(doc: Documents) {
        documentViewModel.resetPdfState() // Resetear antes de la solicitud
        printAfterDownload = true

        if (isUsbConnected) {
            documentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isBluetoothConnected) {
            documentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isEthernetConfigured) {
            // Llamar dentro de una corrutina
            coroutineScope.launch {
                try {
                    val isReachable = withContext(Dispatchers.IO) {
                        ethernetViewModel.testBasicConnection()
                    }
                    if (isReachable) {
                        documentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                    } else {
                        // Mostrar error
                        printErrorMessage = "La impresora Ethernet no responde"
                        showPrintErrorDialog = true
                    }
                } catch (e: Exception) {
                    Log.e("InvoiceScreen", "Error al verificar la impresora Ethernet: ${e.message}")
                    printErrorMessage = "Error al verificar la impresora configurar"
                    showPrintErrorDialog = true
                }
            }
        }
    }
//    LaunchedEffect(Unit) {
//        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
//        val token = prefs.getString("token", null)
//        val fqdn = getSavedFqdn(context)
//        Log.d("documents", "Token obtenido en LaunchedEffect: $token")
//        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
//            documentViewModel.RecordDocuments(token, fqdn)
//        } else {
//            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
//        }
//    }
    // Manejar respuesta PDF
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
                Log.e("InvoicesReceiptsScreen", "Error processing PDF", e)
            } finally {
                // Resetear el estado del ViewModel después de procesar
                documentViewModel.resetPdfState()
            }
        }
    }
    // Resetear al cerrar el diálogo
    if (showPdfDialog && pdfFilePath != null) {
        PdfTicketDialog(
            pdfFilePath = pdfFilePath!!,
            onDismiss = {
                showPdfDialog = false
                pdfFilePath = null
                documentViewModel.resetPdfState()
                // Opcional: Eliminar el archivo temporal
//                try {
//                    File(pdfFilePath!!).delete()
//                } catch (e: Exception) {
//                    Log.w("InvoicesReceiptsScreen", "Could not delete temp PDF", e)
//                }
            }
        )
    }
    // Estado para rastrear si estamos en esta pantalla
    var isScreenActive by remember { mutableStateOf(true) }

    // Limpiar estado cuando el composable sale de la composición
    DisposableEffect(Unit) {
        isScreenActive = true
        onDispose {
            isScreenActive = false
            // Resetear el estado del ViewModel al salir de la pantalla
            documentViewModel.resetPdfState()
        }
    }

    // Agrega estado para el texto de búsqueda
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Todos") }

    // Mapeo de estados con sus IDs
    val statusMap = mapOf(
        "Todos" to null,
        "Registrado" to "01",
        "Enviado" to "03",
        "Aceptado" to "05",
        "Observado" to "07",
        "Rechazado" to "09",
        "Anulado" to "11",
        "Por anular" to "13"
    )

    val statusOptions = listOf("Todos", "Registrado", "Enviado", "Aceptado", "Observado", "Rechazado", "Anulado", "Por anular")

    val documents = remember(token, fqdn, searchQuery, selectedStatus) {
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            val stateTypeId = statusMap[selectedStatus]
            val searchNumber = if (searchQuery.isNotBlank()) searchQuery.trim() else null

            documentViewModel.RecordsDocuments(
                token = token,
                fqdn = fqdn,
                stateTypeId = stateTypeId,
                number = searchNumber
            )
        } else {
            flowOf(PagingData.empty())
        }
    }.collectAsLazyPagingItems()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)), // Espacio alrededor del contenido principal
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
        // Lista de documentos con paginación
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (isLoadings && documents.itemCount == 0) {
                item {
                    LoadingDataCard()
                }
            }

            error?.let { errorMessage ->
                item {
                    ErrorViewSin(errorMessage = errorMessage)
                }
            }

            if (!isLoadings && documents.itemCount == 0 && error == null) {
                item {
                    EmptyListMessage(itemName = "Comprobantes de Pago")
                }
            }

            items(documents.itemCount) { index ->
                val doc = documents[index]
                doc?.let {
                    DocumentCard(
                        doc = it,
                        documentViewModel = documentViewModel,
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
fun DocumentCard(
    doc: Documents,
    documentViewModel: DocumentViewModel,
    fqdn: String,
    token: String? = null,
    onPrintClick: () -> Unit // Nuevo parámetro
) {

    var showOptionsDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Observar el estado de pdfResponse para resetear isProcessing
    val pdfResponse by documentViewModel.pdfResponse.observeAsState()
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
            // Header con estado y número de documento
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(status = doc.state_type_description)

                Text(
                    text = doc.full_number,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Row principal
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Información del cliente
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    CustomerInfoSection(doc = doc)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Acciones - Ahora con altura definida
                ActionButtonsSection(
                    onPdfClick = {
                        if (!isProcessing) {
                            isProcessing = true
                            documentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                        }
                    },
                    onOptionsClick = { showOptionsDialog = true },
                    onWhatsAppClick = { /* Implementar */ },
                    onPrintClick = onPrintClick
                )
            }
        }
    }

    // Mostrar diálogo de opciones si el estado es true
    if (showOptionsDialog) {
        OptionsDialog(
            doc = doc,
            onDismiss = { showOptionsDialog = false },
            onOptionSelected = { option ->
                // Manejar la opción seleccionada
                when (option) {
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
        "Rechazado" -> Pair(Color(0xFFE53E3E), Color.White)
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
private fun CustomerInfoSection(doc: Documents) {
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
                // Total (lado izquierdo)
                InfoItem(
                    icon = ImageVector.vectorResource(id = R.drawable.sol), // Asegúrate de tener este icono en tu proyecto
                    label = "Total",
                    value = "${doc.total} ",
                )

                // Fecha (lado derecho)
                InfoItem(
                    icon = Icons.Default.Schedule,
                    label = "Fecha",
                    value = "${doc.date_of_issue} ${doc.time_of_issue}"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vendedor (fila separada)
            InfoItem(
                icon = Icons.Default.Person,
                label = "Usuario",
                value = doc.user_name
            )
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
    doc: Documents,
    onDismiss: () -> Unit,
    onOptionSelected: (String) -> Unit
) {
    val baseOptions = listOf(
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