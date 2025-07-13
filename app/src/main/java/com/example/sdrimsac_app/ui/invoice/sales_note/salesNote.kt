package com.example.sdrimsac_app.ui.invoice.sales_note

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.ViewModel.SaleNoteViewModel
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import com.example.sdrimsac_app.getSavedFqdn
import com.example.sdrimsac_app.models.SaleNotes
import com.example.sdrimsac_app.ui.components.LoadingDataCard
import com.example.sdrimsac_app.ui.invoice.PdfTicketDialog
import com.example.sdrimsac_app.ui.invoice.PrintErrorDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File

@Composable
fun SalesNoteScreen(navController: NavController) {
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
                    text = "Nota de Venta",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.Description, // Asegúrate de tener un recurso vectorial para el icono
                    contentDescription = "Nota de Crédito",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        SalesNoteCardScreen(SaleNoteViewModel = SaleNoteViewModel(), navController = navController)
    }
}

@Composable
fun SalesNoteCardScreen (
    SaleNoteViewModel: SaleNoteViewModel, navController: NavController
) {
    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by SaleNoteViewModel.pdfResponse.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) } // Nuevo estado
    var lastProcessedPdf by remember { mutableStateOf<ResponseBody?>(null) }

    val saleNotes by SaleNoteViewModel.saleNotes.observeAsState(emptyList())

    // Obtener ViewModel es impresión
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
    fun handlePrint(doc: SaleNotes) {
        SaleNoteViewModel.resetPdfState() // Resetear antes de la solicitud
        printAfterDownload = true

        if (isBluetoothConnected) {
            SaleNoteViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isEthernetConfigured) {
            //Llamar dentro de una corrutina
            coroutineScope.launch {
                try {
                    val isReachable = withContext(Dispatchers.IO) {
                        ethernetViewModel.testBasicConnection()
                    }

                    if (isReachable) {
                        SaleNoteViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                    } else {
                        printErrorMessage = "No se puede conectar a la impresora Ethernet."
                        showPrintErrorDialog = true
                    }
                } catch (e: Exception) {
                    Log.e("SalesNoteScreen", "Error al verificar la impresora Ethernet: ${e.message}")
                    printErrorMessage = "Error al conectar a la impresora Ethernet: ${e.message}"
                    showPrintErrorDialog = true
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("documents", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            SaleNoteViewModel.RecordSaleNotes(token, fqdn)
        } else {
            Log.e("SalesNoteScreen", "Token o fqdn no están disponibles")
        }
    }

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
                Log.e("SalesNoteScreen", "Error procesando PDF: ${e.message}")
            } finally {
                SaleNoteViewModel.resetPdfState() // Resetear el estado del PDF después de procesarlo
            }
        }
    }

    // Resetear al cerrar es diálogo
    if (showPdfDialog && pdfFilePath != null) {
        PdfTicketDialog(
            pdfFilePath = pdfFilePath!!,
            onDismiss = {
                showPdfDialog = false
                pdfFilePath = null
                SaleNoteViewModel.resetPdfState()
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
            SaleNoteViewModel.resetPdfState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)), // Espacio alrededor del contenido principal
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val fqdn = getSavedFqdn(context) ?: ""
        if (saleNotes.isEmpty()) {
            // Indicador de carga
            LoadingDataCard()
        } else {
            LazyColumn {
                items(saleNotes) { doc ->
                    SalesNoteCard(
                        doc = doc,
                        SaleNoteViewModel = SaleNoteViewModel,
                        fqdn = fqdn,
                        token = token,
                        onPrintClick = {
                            handlePrint(doc)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AutoScrollingTextSimple(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF003366),
    fontWeight: FontWeight? = FontWeight.Medium,
    fontSize: TextUnit = 11.sp  // Parámetro para tamaño personalizado
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(text) {
        while (true) {
            scrollState.animateScrollTo(
                scrollState.maxValue,
                animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
            )
            delay(500)
            scrollState.animateScrollTo(
                0,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )
            delay(500)
        }
    }

    Box(modifier = modifier.clipToBounds()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = fontWeight,
            color = color,
            fontSize = fontSize,  // Usamos el tamaño personalizado
            maxLines = 1,
            overflow = TextOverflow.Visible,
            modifier = Modifier.horizontalScroll(scrollState, enabled = false)
        )
    }
}

@Composable
fun SalesNoteCard(
    doc: SaleNotes,
    SaleNoteViewModel: SaleNoteViewModel,
    fqdn: String,
    token: String?,
    onPrintClick: () -> Unit
) {
    var showOptionsDialog by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    // Observar el estado de pdfResponse para resetear isProcessing
    val pdfResponse by SaleNoteViewModel.pdfResponse.observeAsState()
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
                StatusChip(status = doc.state_type_description ?: "Desconocido")

                Text(
                    text = doc.full_number ?: "Número de documento desconocido",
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
                            SaleNoteViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
                        }
                    },
                    onOptionsClick  = { showOptionsDialog = true },
                    onWhatsAppClick = { /* Implementar */ },
                    onPrintClick = onPrintClick // Pasamos el callback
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
private fun CustomerInfoSection(doc: SaleNotes) {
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
private fun DocumentInfoSection(doc: SaleNotes) {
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
            InfoItem(
                icon = ImageVector.vectorResource(id = R.drawable.sol), // Asegúrate de tener este icono en tu proyecto
                label = "Total",
                value = "${doc.total ?: "0.00"} ",
                isHighlighted = true
            )

            // Fecha (lado derecho)
            InfoItem(
                icon = Icons.Default.Schedule,
                label = "Fecha",
                value = "${doc.date_of_issue ?: ""} ${doc.time_of_issue ?: ""}"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Vendedor (fila separada)
        InfoItem(
            icon = Icons.Default.Person,
            label = "Usuario",
            value = doc.user_name ?: "No especificado"
        )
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
    doc: SaleNotes,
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

@Composable
fun PrintErrorDialog(
    message: String,
    onDismiss: () -> Unit,
    onConfigure: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            color = Color(0xFFD32F2F).copy(alpha = 0.1f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error",
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Error de Impresión",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD32F2F)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onConfigure,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF003366)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Configurar",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reconfigurar",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Cancelar",
                    color = Color(0xFF003366),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}