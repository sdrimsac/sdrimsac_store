package com.example.sdrimsac_app.ui.invoice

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.compose.material3.Card
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.sdrimsac_app.ViewModel.DocumentViewModel
import com.example.sdrimsac_app.getSavedFqdn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.*
import com.example.sdrimsac_app.models.Documents
import androidx.compose.material3.CardDefaults
import java.io.File
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.R
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring

@Composable
fun InvoiceScreen(navController: NavHostController, DocumentViewModel: DocumentViewModel) {

    var searchText by remember { mutableStateOf("") }
    val context = LocalContext.current
    var openForm by remember { mutableStateOf(false) }
    var formKey by remember { mutableStateOf(0) }
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val token = prefs.getString("token", null)

    val pdfResponse by DocumentViewModel.pdfResponse.observeAsState()
    var showPdfDialog by remember { mutableStateOf(false) }
    var pdfFilePath by remember { mutableStateOf<String?>(null) }
    var printAfterDownload by remember { mutableStateOf(false) } // Nuevo estado

    val documents by DocumentViewModel.documents.observeAsState(emptyList())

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
        printAfterDownload = true

        if (isBluetoothConnected) {
            DocumentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
        } else if (isEthernetConfigured) {
            // Llamar dentro de una corrutina
            coroutineScope.launch {
                try {
                    val isReachable = withContext(Dispatchers.IO) {
                        ethernetViewModel.testBasicConnection()
                    }

                    if (isReachable) {
                        DocumentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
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

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val fqdn = getSavedFqdn(context)
        Log.d("documents", "Token obtenido en LaunchedEffect: $token")
        if (!token.isNullOrEmpty() && !fqdn.isNullOrEmpty()) {
            DocumentViewModel.RecordDocuments(token, fqdn)
        } else {
            Log.e("PersonsScreen", "Token o FQDN no encontrado o vacío en LaunchedEffect")
        }
    }

    LaunchedEffect(pdfResponse) {
        pdfResponse?.let { body ->
            val file = File(context.cacheDir, "temp.pdf")
            file.outputStream().use { output -> body.byteStream().copyTo(output) }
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
        }
    }

    if (showPdfDialog && pdfFilePath != null) {
        PdfTicketDialog(
            pdfFilePath = pdfFilePath!!,
            onDismiss = { showPdfDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFC4C3B9)) // Espacio alrededor del contenido principal
    ) {
        // Encabezado mejorado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF003366))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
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
                    text = "LISTADO CPE",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp)) // Espacio reducido entre texto e icono
                Icon(
                    imageVector = Icons.Default.AutoAwesomeMotion,
                    contentDescription = "Listado CPE",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Contenido principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 0.dp, horizontal = 0.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            //Spacer(modifier = Modifier.height(48.dp))

            // Header con tabs mejorado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp, vertical = 0.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF003366)),
                shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(listOf("CP", "NV", "COT", "GR", "GT")) { tab ->
                        ModernTabButton(
                            text = tab,
                            isSelected = false, // Aquí puedes manejar el estado seleccionado
                            onClick = { /* Manejar clic en el tab */ }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            val fqdn = getSavedFqdn(context) ?: ""
            LazyColumn {
                items(documents) { doc ->
                    DocumentCard(
                        doc = doc,
                        DocumentViewModel = DocumentViewModel,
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
fun InvoiceOption(icon: ImageVector, text: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Contenedor circular para el icono
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color(0xFF003366),
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF003366),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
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
fun DocumentCard(
    doc: Documents,
    DocumentViewModel: DocumentViewModel,
    fqdn: String,
    token: String? = null,
    onPrintClick: () -> Unit // Nuevo parámetro
) {

    var showOptionsDialog by remember { mutableStateOf(false) }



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
                    text = doc.full_number,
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
                        DocumentViewModel.obtenerPdf(token ?: "", fqdn, doc.external_id)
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
private fun CustomerInfoSection(doc: Documents) {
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
private fun DocumentInfoSection(doc: Documents) {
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
    doc: Documents,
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

@Composable
fun ModernTabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedElevation by animateDpAsState(
        targetValue = if (isSelected) 8.dp else 4.dp,
        animationSpec = tween(300),
        label = "elevation"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Card(
        modifier = modifier
            .scale(animatedScale)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = animatedElevation),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF4A90E2) else Color.White
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .defaultMinSize(minWidth = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (isSelected) Color.White else Color(0xFF003366),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}