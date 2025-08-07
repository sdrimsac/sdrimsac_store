package com.example.sdrimsac_app.ui.print.usb

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.usb.UsbDevice
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.ViewModel.USBViewModel
import com.example.sdrimsac_app.factory.USBViewModelFactory
import com.example.sdrimsac_app.repository.printRepository.USBConnectionService

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun USBConfiguration() {
    val context = LocalContext.current
    val viewModel: USBViewModel = viewModel(
        factory = USBViewModelFactory(context)
    )

    val serviceIsConnected by USBConnectionService.isConnected.collectAsState()
    val serviceConnectedDevice by USBConnectionService.connectedDevice.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.discoverDevices()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header compacto
        item {
            CompactHeader(
                isConnected = serviceIsConnected,
                deviceName = serviceConnectedDevice?.deviceName ?: viewModel.selectedDevice.value?.deviceName
            )
        }

        // Estado y controles principales
        item {
            MainControlPanel(
                isConnected = serviceIsConnected,
                hasSelectedDevice = viewModel.selectedDevice.value != null,
                isScanning = viewModel.isScanning.value,
                onScan = { viewModel.discoverDevices() },
                onConnect = { viewModel.connect() },
                onDisconnect = { viewModel.disconnect() },
                onPrintTest = { viewModel.printTest() }
            )
        }

        // Lista de dispositivos compacta
        item {
            CompactDeviceList(
                devices = viewModel.devices,
                selectedDevice = viewModel.selectedDevice.value,
                isScanning = viewModel.isScanning.value,
                onDeviceSelect = { viewModel.selectDevice(it) }
            )
        }

        // Mensaje de error
        item {
            viewModel.errorMessage.value?.let { message ->
                CompactErrorCard(message)
            }
        }
    }
}

@Composable
private fun CompactHeader(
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
                        if (isConnected) Color(0xFF4CAF50) else Color(0xFF9E9E9E)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Default.Usb else Icons.Outlined.UsbOff,
                    contentDescription = "USB Status",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Puerto USB",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = when {
                        isConnected && deviceName != null -> "Conectado a $deviceName"
                        isConnected -> "Conectado"
                        else -> "Desconectado"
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
private fun MainControlPanel(
    isConnected: Boolean,
    hasSelectedDevice: Boolean,
    isScanning: Boolean,
    onScan: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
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
                text = "Controles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )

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
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = Color(0xFF003366)
                    )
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
                    onClick = if (isConnected) onDisconnect else onConnect,
                    enabled = hasSelectedDevice && !isScanning,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isConnected) Color(0xFFFF5722) else Color(0xFF003366)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = if (isConnected) Icons.Default.PowerOff else Icons.Default.Power,
                        contentDescription = if (isConnected) "Desconectar" else "Conectar",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isConnected) "Desconectar" else "Conectar",
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Botón imprimir
            Button(
                onClick = onPrintTest,
                enabled = isConnected,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50),
                    disabledContainerColor = Color(0xFFE0E0E0)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Print,
                    contentDescription = "Imprimir",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Imprimir Prueba", fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CompactDeviceList(
    devices: List<UsbDevice>,
    selectedDevice: UsbDevice?,
    isScanning: Boolean,
    onDeviceSelect: (UsbDevice) -> Unit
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
                isScanning -> {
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
                devices.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeviceUnknown,
                            contentDescription = "Sin dispositivos",
                            modifier = Modifier.size(32.dp),
                            tint = Color(0xFFBDBDBD)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No se encontraron dispositivos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF757575),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        devices.forEach { device ->
                            CompactDeviceItem(
                                device = device,
                                isSelected = device == selectedDevice,
                                onSelect = { onDeviceSelect(device) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDeviceItem(
    device: UsbDevice,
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
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF003366)
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.deviceName ?: "Dispositivo USB",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF1A1A1A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "ID: ${device.deviceId} • ${device.vendorId}:${device.productId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF757575)
                )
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
}

@Composable
private fun CompactErrorCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFEBEE)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "Error",
                tint = Color(0xFFD32F2F),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD32F2F),
                modifier = Modifier.weight(1f)
            )
        }
    }
}