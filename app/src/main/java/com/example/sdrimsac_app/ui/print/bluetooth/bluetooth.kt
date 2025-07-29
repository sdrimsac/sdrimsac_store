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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.sdrimsac_app.viewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.viewModel.PaperWidth
import com.example.sdrimsac_app.viewModel.PrinterDevice

@Composable
fun BluetoothConfiguration(viewModel: BluetoothPrintViewModel) {
    val isBluetoothEnabled by viewModel.isBluetoothEnabled.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val availableDevices by viewModel.availableDevices.collectAsState()
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val permissionStatus by viewModel.permissionStatus.collectAsState()
    val paperWidth by viewModel.paperWidth.collectAsState()

    val isReconnecting = remember { mutableStateOf(false) }

    // Nuevos estados
    val showReconnectDialog by viewModel.showReconnectDialog.collectAsState()
    val reconnectCancelled by viewModel.reconnectCancelled.collectAsState()

    // Observar el estado de conexión
    LaunchedEffect(connectionStatus) {
        isReconnecting.value = connectionStatus.contains("Intento") ||
                connectionStatus.contains("reconexión")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Mostrar estado de permisos si hay error
        if (permissionStatus.isNotEmpty()) {
            PermissionStatusCard(permissionStatus = permissionStatus)
        }

        // Estado del Bluetooth
        BluetoothStatusCard(
            isBluetoothEnabled = isBluetoothEnabled,
            onBluetoothToggle = { viewModel.enableBluetooth() }
        )

        // Mostrar estado de conexión
        if (connectionStatus.isNotEmpty()) {
            ConnectionStatusCard(connectionStatus = connectionStatus)
        }

        // Contenido principal según estado Bluetooth
        if (isBluetoothEnabled) {
            BluetoothEnabledContent(
                viewModel = viewModel,
                isScanning = isScanning,
                availableDevices = availableDevices,
                selectedDevice = selectedDevice,
                paperWidth = paperWidth,
                isReconnecting = isReconnecting.value
            )
        } else {
            BluetoothDisabledContent()
        }
    }

    // Diálogo de reconexión
    if (showReconnectDialog) {
        ReconnectingDialog(
            onCancel = { viewModel.cancelReconnect() }
        )
    }
}

@Composable
fun ReconnectingDialog(onCancel: () -> Unit) {
    AlertDialog(
        onDismissRequest = { /* Impedir cierre accidental */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Reconectando impresora",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center // Añadido centrado de texto
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Contenedor sutil con efecto de profundidad
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            shape = CircleShape
                        )
                        .border(
                            width = 0.5.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = CircleShape
                        )
                        .padding(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        strokeCap = StrokeCap.Round
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Texto principal con énfasis sutil
                Text(
                    text = "Estamos intentando reconectar con tu impresora",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center, // Centrado explícito
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Texto secundario más ligero
                Text(
                    text = "Por favor, espera un momento...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center // Centrado explícito
                )
            }
        },
        confirmButton = {
            // Botón minimalista con efecto hover
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .widthIn(min = 200.dp, max = 300.dp) // Ancho controlado
                        .padding(vertical = 4.dp)
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Cancelar reconexión",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        containerColor = Color.White, // Fondo blanco sólido
        tonalElevation = 8.dp, // Mayor elevación para mejor contraste
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun PermissionStatusCard(permissionStatus: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Advertencia",
                tint = Color(0xFFD32F2F)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = permissionStatus,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFD32F2F)
            )
        }
    }
}

@Composable
private fun BluetoothStatusCard(
    isBluetoothEnabled: Boolean,
    onBluetoothToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth",
                        tint = if (isBluetoothEnabled) Color(0xFF2196F3) else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bluetooth",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = isBluetoothEnabled,
                    onCheckedChange = {
                        // Siempre llamar a la función de toggle
                        onBluetoothToggle()
                    }
                )
            }

            Text(
                text = if (isBluetoothEnabled) "Activado" else "Desactivado",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.padding(start = 32.dp)
            )
        }
    }
}

@Composable
private fun ConnectionStatusCard(connectionStatus: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Información",
                tint = Color(0xFF7B1FA2)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = connectionStatus,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2)
            )
        }
    }
}

@Composable
private fun BluetoothEnabledContent(
    viewModel: BluetoothPrintViewModel,
    isScanning: Boolean,
    availableDevices: List<PrinterDevice>,
    selectedDevice: PrinterDevice?,
    paperWidth: PaperWidth,
    isReconnecting: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Botón de verificación de permisos
        Button(
            onClick = { viewModel.checkPermissions() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50)
            )
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Verificar permisos"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Verificar permisos")
        }

        // Botón de escaneo
        ScanButton(
            isScanning = isScanning,
            onStartScan = { viewModel.startDiscovery() },
            onStopScan = { viewModel.stopDiscovery() }
        )

        // Indicador de búsqueda
        if (isScanning) {
            ScanningIndicator()
        }

        // Mostrar indicador de reconexión
        if (isReconnecting) {
            ReconnectingIndicator()
        }

        // Lista de dispositivos
        DevicesList(
            availableDevices = availableDevices,
            selectedDevice = selectedDevice,
            onDeviceSelect = { viewModel.selectDevice(it) },
            onDeviceConnect = { device ->
                if (device.isConnected) {
                    viewModel.disconnectDevice(device)
                } else {
                    viewModel.connectToDevice(device)
                }
            }
        )

        // Selector de ancho de papel
        PaperWidthSelector(
            paperWidth = paperWidth,
            onPaperWidthChange = { viewModel.setPaperWidth(it) }
        )

        // Botón de prueba de impresión
        selectedDevice?.let { device ->
            if (device.isConnected) {
                TestPrintButton(onTestPrint = { viewModel.printTestTicket() })
            }
        }
    }
}

@Composable
private fun ReconnectingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = Color(0xFF003366)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Reconectando...",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF003366)
        )
    }
}

@Composable
private fun ScanButton(
    isScanning: Boolean,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit
) {
    Button(
        onClick = {
            if (isScanning) {
                onStopScan()
            } else {
                onStartScan()
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isScanning) Color(0xFFF44336) else Color(0xFF003366)
        )
    ) {
        Icon(
            imageVector = if (isScanning) Icons.Default.Stop else Icons.Default.Search,
            contentDescription = if (isScanning) "Detener" else "Buscar"
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (isScanning) "Detener búsqueda" else "Buscar impresoras")
    }
}

@Composable
private fun ScanningIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = Color(0xFF003366)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Buscando dispositivos...",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF003366)
        )
    }
}

@Composable
private fun DevicesList(
    availableDevices: List<PrinterDevice>,
    selectedDevice: PrinterDevice?,
    onDeviceSelect: (PrinterDevice) -> Unit,
    onDeviceConnect: (PrinterDevice) -> Unit
) {
    Text(
        text = "Dispositivos disponibles (${availableDevices.size}):",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    if (availableDevices.isEmpty()) {
        EmptyDevicesCard()
    } else {
        LazyColumn {
            items(availableDevices) { device ->
                BluetoothDeviceItem(
                    device = device,
                    isSelected = selectedDevice == device,
                    onDeviceClick = { onDeviceSelect(device) },
                    onConnectClick = { onDeviceConnect(device) }
                )
            }
        }
    }
}

@Composable
private fun EmptyDevicesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Sin dispositivos",
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No se encontraron impresoras",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Text(
                text = "Presiona 'Buscar impresoras' para escanear",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun PaperWidthSelector(
    paperWidth: PaperWidth,
    onPaperWidthChange: (PaperWidth) -> Unit
) {
    Text(
        text = "Ancho de papel:",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Botón para 80mm
        Button(
            onClick = { onPaperWidthChange(PaperWidth.WIDTH_80MM) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (paperWidth == PaperWidth.WIDTH_80MM)
                    Color(0xFF003366) else Color.Gray
            )
        ) {
            Text("80mm")
        }

        // Botón para 57mm
        Button(
            onClick = { onPaperWidthChange(PaperWidth.WIDTH_57MM) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (paperWidth == PaperWidth.WIDTH_57MM)
                    Color(0xFF003366) else Color.Gray
            )
        ) {
            Text("57mm")
        }
    }
}

@Composable
private fun TestPrintButton(onTestPrint: () -> Unit) {
    Button(
        onClick = onTestPrint,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF4CAF50)
        )
    ) {
        Icon(
            imageVector = Icons.Default.Print,
            contentDescription = "Probar impresión"
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Probar impresión")
    }
}

@Composable
private fun BluetoothDisabledContent() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.BluetoothDisabled,
                contentDescription = "Bluetooth desactivado",
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bluetooth desactivado",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Activa el Bluetooth para buscar impresoras",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun BluetoothDeviceItem(
    device: PrinterDevice,
    isSelected: Boolean,
    onDeviceClick: () -> Unit,
    onConnectClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onDeviceClick() }
            .then(
                if (isSelected) Modifier.border(
                    2.dp,
                    Color(0xFF2196F3),
                    RoundedCornerShape(8.dp)
                ) else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE3F2FD) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "Impresora",
                        tint = if (device.isConnected) Color(0xFF4CAF50) else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = device.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Row {
                    if (device.isPaired) {
                        Text(
                            text = "Emparejado",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4CAF50)
                        )
                    }
                    if (device.isConnected) {
                        if (device.isPaired) Text(" • ", color = Color.Gray)
                        Text(
                            text = "Conectado",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2196F3),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Button(
                onClick = onConnectClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        device.isConnected -> Color(0xFFE30000)
                        device.isPaired -> Color(0xFF2196F3)
                        else -> Color(0xFFFF9800)
                    }
                ),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = when {
                        device.isConnected -> "Desconectar"
                        device.isPaired -> "Conectar"
                        else -> "Emparejar"
                    },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}