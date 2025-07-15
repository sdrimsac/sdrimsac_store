package com.example.sdrimsac_app.ui.dispatches

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.DispatchesViewModel
import com.example.sdrimsac_app.ViewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.Dispatches
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.components.AutoScrollingTextSimple
import com.example.sdrimsac_app.ui.components.EmptyListMessage
import com.example.sdrimsac_app.ui.components.LoadingTimeoutCard
import com.example.sdrimsac_app.ui.invoice.PdfTicketDialog
import com.example.sdrimsac_app.ui.invoice.receipts_invoices.PrintErrorDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.ResponseBody
import java.io.File


@Composable
fun DispatchesScreen(navController: NavHostController, DispatchesViewModel: DispatchesViewModel) {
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
                    text = "Guía de Remisión",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = "guias de remision",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            // Espacio para alinear el icono a la derecha
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color.White)
                    .weight(0.2f)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        navController.navigate("createDispatches") // Navegar a la pantalla de creación de guías de remisión
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "dispatches",
                        tint = Color(0xFF003366),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        DispatchesCardScreen(DispatchesViewModel = DispatchesViewModel, navController = navController)
    }

}

@Composable
fun DispatchesCardScreen (
    DispatchesViewModel: DispatchesViewModel, navController: NavController
) {
    var serarchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by DispatchesViewModel.pdfResponse.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) }
    var lastProcessedPdf by remember { mutableStateOf<ResponseBody?>(null) }

    val dispatches by DispatchesViewModel.dispatches.observeAsState(emptyList())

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
        DispatchesViewModel.resetPdfState()
        printAfterDownload = true

        if (isBluetoothConnected) {
            DispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isEthernetConfigured) {
            // Llamar dentro de una corrutina
            coroutineScope.launch {
                try {
                    val isReachable = withContext(Dispatchers.IO) {
                        ethernetViewModel.testBasicConnection()
                    }

                    if (isReachable) {
                        DispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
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

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("dispatches", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            DispatchesViewModel.RecordDispatches(token, fqdn)
        } else {
            Log.e("DispatchesScreen", "Token o FQDN no disponibles")
        }
    }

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
                    if (isBluetoothConnected) {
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
                DispatchesViewModel.resetPdfState()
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
                DispatchesViewModel.resetPdfState()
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
            DispatchesViewModel.resetPdfState()
        }
    }

    // Nuevo estado para controlar el tiempo de carga
    var isLoading by remember { mutableStateOf(true) }
    var isDataLoaded by remember { mutableStateOf(false) }
    var retryTrigger by remember { mutableStateOf(0) }

    // Efecto para manejar la carga y reintentos
    LaunchedEffect(retryTrigger) {
        isLoading = true
        isDataLoaded = false

        try {
            token?.let { t ->
                DispatchesViewModel.RecordDispatches(t, fqdn)
            }

            // Esperar mientras la lista esté vacía (hasta 3 segundos)
            withTimeoutOrNull(3000) {
                while(dispatches.isEmpty()) {
                    delay(100)
                }
            }

            // Marcar como cargado INDEPENDIENTEMENTE de si hay datos o no
            isDataLoaded = true
        } catch (e: Exception) {
            Log.e("DispatchesScreen", "Error: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            LoadingDataCard()
        } else {
            when {
                // 1. Si hay datos: mostrar lista
                dispatches.isNotEmpty() -> {
                    LazyColumn {
                        items(dispatches) { doc ->
                            DispatchesCard(
                                doc = doc,
                                DispatchesViewModel = DispatchesViewModel,
                                fqdn = fqdn,
                                token = token,
                                onPrintClick = { handlePrint(doc) }
                            )
                        }
                    }
                }

                // 2. Si no hay datos PERO la carga fue exitosa: mostrar mensaje vacío
                isDataLoaded && dispatches.isEmpty() -> {
                    EmptyListMessage(itemName = "Guía de Remisión")
                }

                // 3. Si hubo error o timeout: mostrar opción de reintento
                else -> {
                    LoadingTimeoutCard(onRetry = { retryTrigger++ })
                }
            }
        }
    }
}

@Composable
fun DispatchesCard(
    doc: Dispatches,
    DispatchesViewModel: DispatchesViewModel,
    fqdn: String,
    token: String? = null,
    onPrintClick: () -> Unit
) {

    var showOptionsDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Observar el estado de pdfResponse para resetear isProcessing
    val pdfResponse by DispatchesViewModel.pdfResponse.observeAsState()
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
                StatusChip(status = doc.state_type_description ?: "Desconocido")

                Text(
                    text = doc.number,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row principal: Información a la izquierda, Iconos a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Información completa (lado izquierdo)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // Información del cliente
                    CustomerInfoSection(doc = doc)

                    Spacer(modifier = Modifier.height(10.dp))

                    // Información del documento
                    DocumentInfoSection(doc = doc)
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Acciones (lado derecho)
                ActionButtonsSection(
                    onPdfClick = {
                        if (!isProcessing) {
                            isProcessing = true
                            DispatchesViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFf0f6ff),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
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
                text = doc.customer_name ?: "Cliente no especificado",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
        }

        if (!doc.customer_number.isNullOrEmpty()) {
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
                    text = "${doc.customer_number}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6a6a6a), // Color azul oscuro
                )
            }
        }
    }
}

@Composable
private fun DocumentInfoSection(doc: Dispatches) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFFf8fbff),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        // Total y Fecha en la misma fila
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Total (lado izquierdo)
            /*InfoItem(
                icon = ImageVector.vectorResource(id = R.drawable.sol), // Asegúrate de tener este icono en tu proyecto
                label = "Total",
                value = "${doc.total ?: "0.00"} ",
                isHighlighted = true
            )*/

            // Fecha (lado derecho)
            InfoItem(
                icon = Icons.Default.Schedule,
                label = "Fecha de Emisión",
                value = doc.created_at?.take(16) ?: ""
            )

            // Fecha (lado derecho)
            InfoItem(
                icon = Icons.Default.Schedule,
                label = "Fecha de Envío",
                value = "${doc.date_of_shipping ?: ""}"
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
                value = doc.user_name ?: "No especificado"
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
private fun ActionButtonsSection(
    onPdfClick: () -> Unit,
    onOptionsClick : () -> Unit,
    onWhatsAppClick: () -> Unit,
    onPrintClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ActionButton(
            icon = Icons.Default.PictureAsPdf,
            contentDescription = "PDF",
            tint = Color(0xFFE53E3E),
            onClick = onPdfClick
        )

        ActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.whatsapp), // Asegúrate de tener este icono en tu proyecto
            contentDescription = "WhatsApp",
            tint = Color(0xFF25D366),
            onClick = onWhatsAppClick
        )

        ActionButton(
            icon = Icons.Default.Print,
            contentDescription = "Imprimir",
            tint = Color(0xFF848484),
            onClick = onPrintClick // Usar el callback aquí
        )

        ActionButton(
            icon = ImageVector.vectorResource(id = R.drawable.puntos), // Asegúrate de tener este icono en tu proyecto
            contentDescription = "Puntos",
            tint = Color(0xFF003366),
            onClick = onOptionsClick
        )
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

@Composable
private fun ActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.1f),
        modifier = Modifier
            .size(44.dp)
            .clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}