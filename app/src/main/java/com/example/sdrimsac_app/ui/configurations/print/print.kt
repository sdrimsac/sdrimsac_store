package com.example.sdrimsac_app.ui.configurations.print

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.activity.ComponentActivity
import com.example.sdrimsac_app.ViewModel.BluetoothPrintViewModel
import com.example.sdrimsac_app.ViewModel.PaperWidth
import com.example.sdrimsac_app.ViewModel.PrinterDevice
import com.example.sdrimsac_app.factory.BluetoothPrintViewModelFactory
import com.example.sdrimsac_app.ui.configurations.print.bluetooth.BluetoothConfiguration
import com.example.sdrimsac_app.ui.configurations.print.ethernet.EthernetConfiguration

@Composable
fun PrintScreen(navController: NavController) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val activity = context as ComponentActivity

    // Obtener el ViewModel con alcance de Activity
    val viewModel: BluetoothPrintViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = BluetoothPrintViewModelFactory(context) // Solo contexto
    )

    val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    } else {
        listOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    // Observar el dispositivo seleccionado
    val selectedDevice by viewModel.selectedDevice.collectAsState()

    // Guardar estado de conexión cuando se sale de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            // Guardar estado de conexión cuando el usuario sale de la pantalla
            viewModel.saveConnectionState(selectedDevice?.isConnected == true)
        }
    }

    // UI de configuración Bluetooth
    BluetoothConfiguration(viewModel = viewModel)

    PermissionHandler(
        permissions = bluetoothPermissions,
        onPermissionsGranted = {
            viewModel.onPermissionsGranted()
        },
        onPermissionsDenied = {
            viewModel.onPermissionsDenied()
        }
    ) {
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

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Impresora",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "Impresora",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Tabs
            TabRow(selectedTabIndex = selectedTabIndex) {
                val tabs = listOf("Bluetooth", "Ethernet")
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(text = title) }
                    )
                }
            }

            // Contenido según la pestaña seleccionada
            when (selectedTabIndex) {
                0 -> {
                    BluetoothConfiguration(viewModel = viewModel)
                }
                1 -> {
                    EthernetConfiguration()
                }
            }
        }
    }
}


@Composable
fun PermissionHandler(
    permissions: List<String>,
    onPermissionsGranted: () -> Unit,
    onPermissionsDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    var permissionsGranted by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        permissionsGranted = permissionsMap.values.all { it }
        if (permissionsGranted) {
            onPermissionsGranted()
        } else {
            onPermissionsDenied()
        }
    }

    LaunchedEffect(Unit) {
        val allPermissionsGranted = permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }

        if (allPermissionsGranted) {
            permissionsGranted = true
            onPermissionsGranted()
        } else {
            launcher.launch(permissions.toTypedArray())
        }
    }

    content()
}