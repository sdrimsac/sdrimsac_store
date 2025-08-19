package com.example.sdrimsac_app.ui.print.bluetooth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.PaperWidth
import com.example.sdrimsac_app.models.PrinterDevice
import androidx.compose.foundation.BorderStroke

@Composable
fun BluetoothConfiguration(viewModel: BluetoothPrintViewModel) {
    val isBluetoothEnabled by viewModel.isBluetoothEnabled.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val availableDevices by viewModel.availableDevices.collectAsState()
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val permissionStatus by viewModel.permissionStatus.collectAsState()
    val paperWidth by viewModel.paperWidth.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header compacto
        item {
            BluetoothHeader(
                isBluetoothEnabled = isBluetoothEnabled,
                isConnected = connectionStatus.contains("Conectado"),
                deviceName = selectedDevice?.name
            )
        }

        // Panel de estado y controles principales
        item {
            BluetoothControlPanel(
                isBluetoothEnabled = isBluetoothEnabled,
                isScanning = isScanning,
                hasSelectedDevice = selectedDevice != null,
                connectionStatus = connectionStatus,
                onToggleBluetooth = { viewModel.enableBluetooth() },
                onScan = { viewModel.startDiscovery() }, // CORREGIDO
                onConnect = { selectedDevice?.let { viewModel.connectToDevice(it) } },
                onDisconnect = { selectedDevice?.let { viewModel.disconnectDevice(it) } }, // CORREGIDO
                onTestPrint = { viewModel.printTestTicket() } // CORREGIDO
            )
        }

        // Panel de configuración de papel
        item {
            PaperConfigPanel(
                paperWidth = paperWidth,
                onPaperWidthChange = { viewModel.setPaperWidth(it) }
            )
        }

        // Lista de dispositivos
        item {
            DeviceListPanel(
                devices = availableDevices,
                selectedDevice = selectedDevice,
                isScanning = isScanning,
                isBluetoothEnabled = isBluetoothEnabled,
                onDeviceSelect = { viewModel.selectDevice(it) },
                viewModel = viewModel
            )
        }

        // Estado de permisos
        if (permissionStatus.isNotEmpty()) {
            item {
                StatusCard(
                    message = permissionStatus,
                    icon = Icons.Default.Warning,
                    color = Color(0xFFFF9800),
                    backgroundColor = Color(0xFFFFF3E0)
                )
            }
        }
    }
}

@Composable
private fun BluetoothHeader(
    isBluetoothEnabled: Boolean,
    isConnected: Boolean,
    deviceName: String?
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
                        when {
                            !isBluetoothEnabled -> Color(0xFF9E9E9E)
                            isConnected -> Color(0xFF4CAF50)
                            else -> Color(0xFF2196F3)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        !isBluetoothEnabled -> Icons.Outlined.BluetoothDisabled
                        isConnected -> Icons.Default.BluetoothConnected
                        else -> Icons.Default.Bluetooth
                    },
                    contentDescription = "Bluetooth Status",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bluetooth",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = when {
                        !isBluetoothEnabled -> "Bluetooth desactivado"
                        isConnected && deviceName != null -> "Conectado a $deviceName"
                        isConnected -> "Conectado"
                        else -> "Desconectado"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        !isBluetoothEnabled -> Color(0xFF757575)
                        isConnected -> Color(0xFF4CAF50)
                        else -> Color(0xFF757575)
                    }
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !isBluetoothEnabled -> Color(0xFF9E9E9E)
                            isConnected -> Color(0xFF4CAF50)
                            else -> Color(0xFFFF5722)
                        }
                    )
            )
        }
    }
}

@Composable
private fun BluetoothControlPanel(
    isBluetoothEnabled: Boolean,
    isScanning: Boolean,
    hasSelectedDevice: Boolean,
    connectionStatus: String,
    onToggleBluetooth: () -> Unit,
    onScan: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onTestPrint: () -> Unit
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
                text = "Controles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )

            if (!isBluetoothEnabled) {
                Button(
                    onClick = onToggleBluetooth,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Activar Bluetooth",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Activar Bluetooth", fontWeight = FontWeight.Medium)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botón escanear
                    OutlinedButton(
                        onClick = onScan,
                        enabled = !isScanning,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF003366)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF003366)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscar", fontWeight = FontWeight.Medium)
                    }

                    // Botón conectar/desconectar
                    Button(
                        onClick = if (connectionStatus.contains("Conectado")) onDisconnect else onConnect,
                        enabled = hasSelectedDevice && !isScanning,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (connectionStatus.contains("Conectado"))
                                Color(0xFFFF5722) else Color(0xFF003366)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (connectionStatus.contains("Conectado"))
                                Icons.Default.PowerOff else Icons.Default.Power,
                            contentDescription = if (connectionStatus.contains("Conectado"))
                                "Desconectar" else "Conectar",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (connectionStatus.contains("Conectado")) "Desconectar" else "Conectar",
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Botón imprimir prueba
                Button(
                    onClick = onTestPrint,
                    enabled = connectionStatus.contains("Conectado"),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50),
                        disabledContainerColor = Color(0xFFE0E0E0)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "Imprimir Prueba",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Imprimir Prueba", fontWeight = FontWeight.Medium)
                }
            }

            // Estado de conexión
            if (connectionStatus.isNotEmpty()) {
                StatusCard(
                    message = connectionStatus,
                    icon = when {
                        connectionStatus.contains("Conectado") -> Icons.Default.Check
                        connectionStatus.contains("Error") -> Icons.Default.Error
                        connectionStatus.contains("Conectando") -> Icons.Default.HourglassEmpty
                        else -> Icons.Default.Info
                    },
                    color = when {
                        connectionStatus.contains("Conectado") -> Color(0xFF4CAF50)
                        connectionStatus.contains("Error") -> Color(0xFFD32F2F)
                        else -> Color(0xFF1976D2)
                    },
                    backgroundColor = when {
                        connectionStatus.contains("Conectado") -> Color(0xFFE8F5E9)
                        connectionStatus.contains("Error") -> Color(0xFFFFEBEE)
                        else -> Color(0xFFE3F2FD)
                    }
                )
            }
        }
    }
}

@Composable
private fun PaperConfigPanel(
    paperWidth: PaperWidth,
    onPaperWidthChange: (PaperWidth) -> Unit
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
                text = "Configuración de Papel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperWidth.values().forEach { width ->
                    FilterChip(
                        selected = paperWidth == width,
                        onClick = { onPaperWidthChange(width) },
                        label = { Text("${width.displayName}mm") },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF003366),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceListPanel(
    devices: List<PrinterDevice>,
    selectedDevice: PrinterDevice?,
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    onDeviceSelect: (PrinterDevice) -> Unit,
    viewModel: BluetoothPrintViewModel
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Dispositivos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
                Spacer(modifier = Modifier.weight(1f))
                if (devices.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF003366)
                    ) {
                        Text(
                            text = "${devices.size}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                !isBluetoothEnabled -> {
                    EmptyStateCard(
                        icon = Icons.Outlined.BluetoothDisabled,
                        message = "Bluetooth desactivado"
                    )
                }
                isScanning -> {
                    ScanningCard()
                }
                devices.isEmpty() -> {
                    EmptyStateCard(
                        icon = Icons.Outlined.BluetoothSearching,
                        message = "No se encontraron dispositivos"
                    )
                }
                else -> {
                    /*Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        devices.forEach { device ->
                            DeviceItem(
                                device = device,
                                isSelected = device == selectedDevice,
                                onSelect = { onDeviceSelect(device) },
                                isScanning = isScanning,
                                isBluetoothEnabled = isBluetoothEnabled,
                                selectedDevice = selectedDevice,
                                onAliasChange = { newAlias ->
                                    viewModel.updateDeviceAlias(device, newAlias) // Usar la instancia del viewModel
                                },
                                onDeviceSelect = onDeviceSelect

                            )
                        }
                    }*/

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        devices.forEach { device ->
                            key(device.address + device.alias) { // Añadir key para forzar recomposición
                                DeviceItem(
                                    device = device,
                                    isSelected = device == selectedDevice,
                                    onSelect = { onDeviceSelect(device) },
                                    isScanning = isScanning,
                                    isBluetoothEnabled = isBluetoothEnabled,
                                    selectedDevice = selectedDevice,
                                    onAliasChange = { newAlias ->
                                        viewModel.updateDeviceAlias(device, newAlias)
                                    },
                                    onDeviceSelect = onDeviceSelect
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


//@Composable
/*fun DeviceItem(
    device: PrinterDevice,
    selectedDevice: PrinterDevice?,
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    isSelected: Boolean,
    onSelect: (PrinterDevice) -> Unit,
    onAliasChange: (String) -> Unit,
    onDeviceSelect: (PrinterDevice) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var newAlias by remember { mutableStateOf(device.alias) }

    Column(
        modifier = Modifier
            .clickable { onSelect(device) }
            .padding(8.dp)
    ) {
        Text(text = device.alias.ifEmpty { device.address })
        Text(text = "(${device.type})")

        Button(onClick = { showDialog = true }) {
            Text("Editar")
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Asignar nombre") },
            text = {
                TextField(
                    value = newAlias,
                    onValueChange = { newAlias = it },
                    label = { Text("Alias de impresora") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAliasChange(newAlias)
                    showDialog = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}*/

@Composable
fun DeviceItem(
    device: PrinterDevice,
    selectedDevice: PrinterDevice?,
    isScanning: Boolean,
    isBluetoothEnabled: Boolean,
    isSelected: Boolean,
    onSelect: (PrinterDevice) -> Unit,
    onAliasChange: (String) -> Unit,
    onDeviceSelect: (PrinterDevice) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    //var newAlias by remember { mutableStateOf(device.alias) }
    //var newAlias by remember(device.alias) { mutableStateOf(device.alias.ifEmpty { device.name }) }
    var newAlias by remember(device.alias) { mutableStateOf(device.alias) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(device) },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFF3E5F5) else Color(0xFFFAFAFA),
        border = if (isSelected) {
            BorderStroke(
                width = 2.dp,
                color = Color(0xFF003366)
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = { onSelect(device) },
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF003366)
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    // Usar el alias si existe, si no, usar el nombre
                    //text = device.alias.ifEmpty { device.name },
                    text = if (device.alias.isNotEmpty()) device.alias else device.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1A1A1A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = device.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF757575)
                )
            }

            IconButton(onClick = { showDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar alias",
                    tint = Color(0xFF003366)
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Asignar nombre") },
            text = {
                TextField(
                    value = newAlias,
                    onValueChange = { newAlias = it },
                    label = { Text("Alias de impresora") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onAliasChange(newAlias)
                    showDialog = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

//@Composable
/*private fun DeviceItem(
    device: PrinterDevice,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFF3E5F5) else Color(0xFFFAFAFA),
        border = if (isSelected) {
            androidx.compose.foundation.BorderStroke(
                width = 2.dp,
                color = Color(0xFF003366)
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF003366)
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name ?: "Dispositivo desconocido",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1A1A1A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                device.address?.let { address ->
                    Text(
                        text = address,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF757575)
                    )
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Seleccionado",
                    tint = Color(0xFF003366),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}*/

@Composable
private fun ScanningCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
            color = Color(0xFF003366)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            "Buscando dispositivos...",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF757575)
        )
    }
}

@Composable
private fun EmptyStateCard(
    icon: ImageVector,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Estado vacío",
            modifier = Modifier.size(32.dp),
            tint = Color(0xFFBDBDBD)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center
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