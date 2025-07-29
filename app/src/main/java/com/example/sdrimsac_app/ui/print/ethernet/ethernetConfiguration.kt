package com.example.sdrimsac_app.ui.print.ethernet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sdrimsac_app.viewModel.EthernetPrintViewModel
import com.example.sdrimsac_app.factory.EthernetPrintViewModelFactory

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


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Configuración de Impresora Ethernet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Card de configuración IP y Puerto con fondo blanco
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Campo de dirección IP
                OutlinedTextField(
                    value = ipAddress,
                    onValueChange = viewModel::updateIpAddress,
                    label = { Text("Dirección IP") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = !isIpValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = "Dirección IP"
                        )
                    },
                    trailingIcon = {
                        if (!isIpValid) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "IP inválida",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )

                if (!isIpValid) {
                    Text(
                        text = "Dirección IP inválida",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Campo de puerto
                OutlinedTextField(
                    value = port,
                    onValueChange = viewModel::updatePort,
                    label = { Text("Puerto") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Numbers,
                            contentDescription = "Puerto"
                        )
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Botones de acción
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = viewModel::saveConfiguration,
                        enabled = isIpValid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF003366)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar")
                        Spacer(Modifier.width(8.dp))
                        Text("Guardar")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Button(
                        onClick = viewModel::testConnection,
                        enabled = isIpValid && connectionStatus != EthernetPrintViewModel.ConnectionStatus.Testing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        when (connectionStatus) {
                            EthernetPrintViewModel.ConnectionStatus.Testing -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                            else -> {
                                Icon(Icons.Default.Wifi, contentDescription = "Probar")
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Probar")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                when (val status = connectionStatus) {
                    EthernetPrintViewModel.ConnectionStatus.Testing -> {
                        ConnectionStatusCard(
                            message = "Probando conexión...",
                            icon = Icons.Default.HourglassEmpty,
                            color = Color(0xFF1976D2),
                            backgroundColor = Color(0xFFE3F2FD)
                        )
                    }
                    EthernetPrintViewModel.ConnectionStatus.Success -> {
                        ConnectionStatusCard(
                            message = "¡Conectado a la impresora!",
                            icon = Icons.Default.Check,
                            color = Color(0xFF388E3C),
                            backgroundColor = Color(0xFFE8F5E9)
                        )
                    }
                    is EthernetPrintViewModel.ConnectionStatus.Error -> {
                        ConnectionStatusCard(
                            message = status.message,  // Mensaje específico del error
                            icon = Icons.Default.Error,
                            color = Color(0xFFD32F2F),
                            backgroundColor = Color(0xFFFFEBEE)
                        )
                    }
                    else -> {} // Estado Idle no muestra nada
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Card de prueba de impresión con fondo blanco
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Prueba de Impresión",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Botón mejorado con indicador de estado
                Button(
                    onClick = {
                        viewModel.printTicket(viewModel.generateTestTicket())
                    },
                    enabled = printStatus != EthernetPrintViewModel.PrintStatus.Printing,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    when (printStatus) {
                        is EthernetPrintViewModel.PrintStatus.Printing -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Imprimiendo...")
                            }
                        }
                        else -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Print, contentDescription = "Imprimir")
                                Spacer(Modifier.width(8.dp))
                                Text("Imprimir Ticket de Prueba")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Mostrar estado de la impresión
                when (printStatus) {
                    is EthernetPrintViewModel.PrintStatus.Printing -> {
                        ConnectionStatusCard(
                            message = "Imprimiendo ticket...",
                            icon = Icons.Default.HourglassEmpty,
                            color = Color(0xFF1976D2),
                            backgroundColor = Color(0xFFE3F2FD)
                        )
                    }
                    is EthernetPrintViewModel.PrintStatus.Success -> {
                        ConnectionStatusCard(
                            message = "Ticket impreso correctamente",
                            icon = Icons.Default.Check,
                            color = Color(0xFF388E3C),
                            backgroundColor = Color(0xFFE8F5E9)
                        )
                    }
                    is EthernetPrintViewModel.PrintStatus.Error -> {
                        ConnectionStatusCard(
                            message = "Error: ${printStatus.message}",
                            icon = Icons.Default.Error,
                            color = Color(0xFFD32F2F),
                            backgroundColor = Color(0xFFFFEBEE)
                        )
                    }
                    else -> {}
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mostrar estado del guardado
        when (saveStatus) {
            EthernetPrintViewModel.SaveStatus.Success -> {
                ConnectionStatusCard(
                    message = "Configuración guardada con éxito",
                    icon = Icons.Default.Check,
                    color = Color(0xFF388E3C),
                    backgroundColor = Color(0xFFE8F5E9)
                )
            }
            else -> {}
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Información adicional
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F5F5)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Información de Configuración",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text("- Formato IP: 192.168.1.100")
                Text("- Puerto común: 9100 (estándar para impresoras)")
                Text("- Puerto alternativo: 5000")
                Text("- Tiempo de prueba: 3 segundos")
            }
        }
    }
}

@Composable
fun ConnectionStatusCard(
    message: String,
    icon: ImageVector,
    color: Color,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Estado de conexión",
                tint = color
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                color = color,
                fontWeight = FontWeight.Medium
            )
        }
    }
}