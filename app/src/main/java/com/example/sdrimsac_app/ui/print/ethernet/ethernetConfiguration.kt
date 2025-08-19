package com.example.sdrimsac_app.ui.print.ethernet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory
import com.example.sdrimsac_app.repository.printRepository.PrinterRepository
import kotlinx.coroutines.launch

@Composable
fun EthernetConfiguration() {
    val context = LocalContext.current
    val viewModel: EthernetPrintViewModel = viewModel(
        factory = EthernetPrintViewModelFactory(context)
    )

    val ipAddress = viewModel.ipAddress
    val port = viewModel.port
    val connectionStatus = viewModel.connectionStatus
    val isIpValid = viewModel.isIpValid
    val saveStatus = viewModel.saveStatus
    val printStatus = viewModel.printStatus

    val surfaceColor = Color(0xFFF8F9FA)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header compacto
        item {
            EthernetHeader(
                isConnected = connectionStatus is EthernetPrintViewModel.ConnectionStatus.Success,
                ipAddress = if (isIpValid && ipAddress.isNotEmpty()) ipAddress else null
            )
        }

        // Panel de configuración
        item {
            ConfigurationPanel(
                ipAddress = ipAddress,
                port = port,
                isIpValid = isIpValid,
                onIpChange = viewModel::updateIpAddress,
                onPortChange = viewModel::updatePort,
                onSave = { viewModel.saveConfiguration() },
                onTest = { viewModel.testConnection() },
                connectionStatus = connectionStatus
            )
        }

        // Panel de prueba de impresión
        item {
            PrintTestPanel(
                isEnabled = connectionStatus is EthernetPrintViewModel.ConnectionStatus.Success,
                printStatus = printStatus,
                onPrintTest = {
                    val testTicket = viewModel.generateTestTicket()
                    viewModel.printTicket(testTicket)
                }
            )
        }

        // Estado de guardado
        if (saveStatus == EthernetPrintViewModel.SaveStatus.Success) {
            item {
                StatusCard(
                    message = "Configuración guardada con éxito",
                    icon = Icons.Default.Check,
                    color = Color(0xFF4CAF50),
                    backgroundColor = Color(0xFFE8F5E9)
                )
            }
        }

        item {
            ListPrinter()
        }

        // Información adicional
        item {
            InfoPanel()
        }
    }
}

@Composable
private fun EthernetHeader(
    isConnected: Boolean,
    ipAddress: String?
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isConnected) Color(0xFF4CAF50) else Color(0xFF9E9E9E)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Default.Wifi else Icons.Outlined.WifiOff,
                    contentDescription = "Ethernet Status",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Impresora Ethernet",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = when {
                        isConnected && ipAddress != null -> "Conectada a $ipAddress"
                        isConnected -> "Conectada"
                        else -> "Desconectada"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isConnected) Color(0xFF4CAF50) else Color(0xFF757575)
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        if (isConnected) Color(0xFF4CAF50) else Color(0xFFFF5722)
                    )
            )
        }
    }
}

@Composable
private fun ConfigurationPanel(
    ipAddress: String,
    port: String,
    isIpValid: Boolean,
    onIpChange: (String) -> Unit,
    onPortChange: (String) -> Unit,
    onSave: () -> Unit,
    onTest: () -> Unit,
    connectionStatus: EthernetPrintViewModel.ConnectionStatus
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Configuración de Red",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )

            // Campo IP
            OutlinedTextField(
                value = ipAddress,
                onValueChange = onIpChange,
                label = { Text("Dirección IP") },
                modifier = Modifier.fillMaxWidth(),
                isError = !isIpValid,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = "IP",
                        tint = Color(0xFF003366)
                    )
                },
                trailingIcon = {
                    if (!isIpValid && ipAddress.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "IP inválida",
                            tint = Color(0xFFD32F2F)
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )

            if (!isIpValid && ipAddress.isNotEmpty()) {
                Text(
                    text = "Formato: 192.168.1.100",
                    color = Color(0xFFD32F2F),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // Campo Puerto
            OutlinedTextField(
                value = port,
                onValueChange = onPortChange,
                label = { Text("Puerto") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Numbers,
                        contentDescription = "Puerto",
                        tint = Color(0xFF003366)
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = "Guardar",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar", fontWeight = FontWeight.Medium)
                }

                Button(
                    onClick = onTest,
                    enabled = isIpValid && ipAddress.isNotEmpty() && port.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    when (connectionStatus) {
                        EthernetPrintViewModel.ConnectionStatus.Testing -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Default.NetworkCheck,
                                contentDescription = "Probar",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Probar", fontWeight = FontWeight.Medium)
                }
            }

            // Estado de conexión
            when (val status = connectionStatus) {
                EthernetPrintViewModel.ConnectionStatus.Testing -> {
                    StatusCard(
                        message = "Probando conexión...",
                        icon = Icons.Default.HourglassEmpty,
                        color = Color(0xFF1976D2),
                        backgroundColor = Color(0xFFE3F2FD)
                    )
                }
                EthernetPrintViewModel.ConnectionStatus.Success -> {
                    StatusCard(
                        message = "¡Conectado a la impresora!",
                        icon = Icons.Default.Check,
                        color = Color(0xFF4CAF50),
                        backgroundColor = Color(0xFFE8F5E9)
                    )
                }
                is EthernetPrintViewModel.ConnectionStatus.Error -> {
                    StatusCard(
                        message = status.message,
                        icon = Icons.Default.Error,
                        color = Color(0xFFD32F2F),
                        backgroundColor = Color(0xFFFFEBEE)
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun PrintTestPanel(
    isEnabled: Boolean,
    printStatus: EthernetPrintViewModel.PrintStatus,
    onPrintTest: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Prueba de Impresión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )

            Button(
                onClick = onPrintTest,
                enabled = isEnabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    disabledContainerColor = Color(0xFFE0E0E0)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                when (printStatus) {
                    EthernetPrintViewModel.PrintStatus.Printing -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = "Imprimir",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Imprimir Prueba", fontWeight = FontWeight.Medium)
            }

            // Estado de impresión
            when (printStatus) {
                EthernetPrintViewModel.PrintStatus.Printing -> {
                    StatusCard(
                        message = "Imprimiendo...",
                        icon = Icons.Default.Print,
                        color = Color(0xFF1976D2),
                        backgroundColor = Color(0xFFE3F2FD)
                    )
                }
                EthernetPrintViewModel.PrintStatus.Success -> {
                    StatusCard(
                        message = "Impresión completada",
                        icon = Icons.Default.Check,
                        color = Color(0xFF4CAF50),
                        backgroundColor = Color(0xFFE8F5E9)
                    )
                }
                is EthernetPrintViewModel.PrintStatus.Error -> {
                    StatusCard(
                        message = printStatus.message,
                        icon = Icons.Default.Error,
                        color = Color(0xFFD32F2F),
                        backgroundColor = Color(0xFFFFEBEE)
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun ListPrinter() {
    val context = LocalContext.current
    val repository = PrinterRepository(context)
    val viewModel: EthernetPrintViewModel = viewModel(
        factory = EthernetPrintViewModelFactory(context)
    )
    val scope = rememberCoroutineScope()
    val printers by viewModel.printers.collectAsState(initial = emptyList())

    var showDialog by remember { mutableStateOf(false) }
    var printerName by remember { mutableStateOf("") }
    var currentIp by remember { mutableStateOf("") }
    var currentPort by remember { mutableStateOf("") }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                printerName = ""
            },
            title = {
                Text("Cambiar nombre de impresora",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = printerName,
                        onValueChange = { printerName = it },
                        label = { Text("Nuevo nombre") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = "Nombre",
                                tint = Color(0xFF003366)
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "IP: $currentIp",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF757575)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (printerName.isNotEmpty()) {
                            scope.launch {
                                repository.savePrinter(printerName, currentIp, currentPort)
                                showDialog = false
                                printerName = ""
                            }
                            //viewModel.saveConfiguration(printerName, currentIp, currentPort)

                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF003366)
                    )
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDialog = false
                        printerName = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalPrintshop,
                    contentDescription = "Impresoras",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lista de Impresoras",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
            }

            Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (printers.isEmpty()) {
                    Text(
                        text = "No hay impresoras guardadas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF757575),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    printers.forEach { printer ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = printer.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1A1A1A)
                                    )
                                    Text(
                                        text = "${printer.ip}:${printer.port}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF757575)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        currentIp = printer.ip
                                        currentPort = printer.port
                                        printerName = printer.name
                                        showDialog = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar Impresora",
                                        tint = Color(0xFF073F68)

                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            repository.deletePrinter(printer.ip)
                                            //viewModel.loadPrinters() // Recargar la lista después de eliminar
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar Impresora",
                                        tint = Color(0xFFD32F2F)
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

@Composable
private fun InfoPanel() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFFF8F9FA)
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Información",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Información de Configuración",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
            }

            Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)

            InfoItem("Formato IP:", "192.168.1.100")
            InfoItem("Puerto común:", "9100 (estándar)")
            InfoItem("Puerto alternativo:", "5000")
            InfoItem("Tiempo de prueba:", "3 segundos")
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF757575),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun StatusCard(
    message: String,
    icon: ImageVector,
    color: Color,
    backgroundColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Estado",
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                modifier = Modifier.weight(1f)
            )
        }
    }
}