package com.example.sdrimsac_app.ViewModel

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.models.PrinterDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.*
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.delay
import com.example.sdrimsac_app.ui.print.pdf.PdfPrintHelper
import com.example.sdrimsac_app.ui.print.pdf.PdfPrintHelper.PaperWidth as PdfPaperWidth

/*data class PrinterDevice(
    val name: String,
    val address: String,
    val isConnected: Boolean = false,
    val isPaired: Boolean = false,
    val bluetoothDevice: BluetoothDevice? = null
)*/
/*val printerDevice = PrinterDevice.create(
    name = deviceName,
    address = device.address,
    isPaired = device.bondState == BluetoothDevice.BOND_BONDED,
    bluetoothDevice = device,
    type = PrinterDevice.PrinterType.BLUETOOTH,
    sharedPreferences = sharedPreferences
)*/

// Agregar enum para los anchos de papel
enum class PaperWidth(val displayName: String, val key: String) {
    WIDTH_80MM("80mm", "80mm"),
    WIDTH_57MM("57mm", "57mm");

    companion object {
        fun fromKey(key: String): PaperWidth {
            return values().find { it.key == key } ?: WIDTH_80MM
        }
    }
}

class BluetoothPrintViewModel(
    private val context: Context
) : ViewModel() {

    // SharedPreferences para persistencia
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "printer_settings",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PAPER_WIDTH_KEY = "paper_width"
        private const val SELECTED_DEVICE_ADDRESS_KEY = "selected_device_address"
        private const val SELECTED_DEVICE_NAME_KEY = "selected_device_name"
        private const val IS_CONNECTED_KEY = "is_connected"
    }

    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter = bluetoothManager.adapter

    private val _isBluetoothEnabled = MutableStateFlow(false)
    val isBluetoothEnabled: StateFlow<Boolean> = _isBluetoothEnabled.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _availableDevices = MutableStateFlow<List<PrinterDevice>>(emptyList())
    val availableDevices: StateFlow<List<PrinterDevice>> = _availableDevices.asStateFlow()

    private val _selectedDevice = MutableStateFlow<PrinterDevice?>(null)
    val selectedDevice: StateFlow<PrinterDevice?> = _selectedDevice.asStateFlow()

    private val _connectionStatus = MutableStateFlow("")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    private val _permissionStatus = MutableStateFlow("")
    val permissionStatus: StateFlow<String> = _permissionStatus.asStateFlow()

    private val _permissionsGranted = MutableStateFlow(false)
    val permissionsGranted: StateFlow<Boolean> = _permissionsGranted.asStateFlow()

    private var bluetoothSocket: BluetoothSocket? = null
    private val printerUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    // Agregar nuevos estados en la clase BluetoothPrintViewModel
    private val _showReconnectDialog = MutableStateFlow(false)
    val showReconnectDialog: StateFlow<Boolean> = _showReconnectDialog.asStateFlow()

    private val _reconnectCancelled = MutableStateFlow(false)
    val reconnectCancelled: StateFlow<Boolean> = _reconnectCancelled.asStateFlow()

    // MODIFICADO: Cargar configuración guardada al inicializar
    private val _paperWidth = MutableStateFlow(loadSavedPaperWidth())
    val paperWidth: StateFlow<PaperWidth> = _paperWidth.asStateFlow()

    // En BluetoothPrintViewModel
    fun saveConnectionState(isConnected: Boolean) {
        sharedPreferences.edit()
            .putBoolean(IS_CONNECTED_KEY, isConnected)
            .apply()
    }

    private fun loadConnectionState(): Boolean {
        return sharedPreferences.getBoolean(IS_CONNECTED_KEY, false)
    }

    // NUEVO: Función para cargar la configuración guardada
    private fun loadSavedPaperWidth(): PaperWidth {
        val savedWidth = sharedPreferences.getString(PAPER_WIDTH_KEY, PaperWidth.WIDTH_80MM.key)
        return PaperWidth.fromKey(savedWidth ?: PaperWidth.WIDTH_80MM.key)
    }

    // MODIFICADO: Función para cambiar el ancho y guardarlo
    fun setPaperWidth(width: PaperWidth) {
        _paperWidth.value = width
        // Guardar en SharedPreferences
        sharedPreferences.edit()
            .putString(PAPER_WIDTH_KEY, width.key)
            .apply()

        setConnectionStatus("Ancho de papel configurado: ${width.displayName}")
    }

    // NUEVO: Función para guardar dispositivo seleccionado
    private fun saveSelectedDevice(device: PrinterDevice?) {
        val editor = sharedPreferences.edit()
        if (device != null) {
            editor.putString(SELECTED_DEVICE_ADDRESS_KEY, device.address)
            editor.putString(SELECTED_DEVICE_NAME_KEY, device.name)
        } else {
            editor.remove(SELECTED_DEVICE_ADDRESS_KEY)
            editor.remove(SELECTED_DEVICE_NAME_KEY)
        }
        editor.apply()
    }

    // NUEVO: Función para cargar dispositivo seleccionado
    private fun loadSavedSelectedDevice() {
        val savedAddress = sharedPreferences.getString(SELECTED_DEVICE_ADDRESS_KEY, null)
        val savedName = sharedPreferences.getString(SELECTED_DEVICE_NAME_KEY, null)

        if (savedAddress != null && savedName != null) {
            // Buscar el dispositivo en la lista de disponibles
            val savedDevice = _availableDevices.value.find { it.address == savedAddress }
            if (savedDevice != null) {
                _selectedDevice.value = savedDevice
                setConnectionStatus("Dispositivo previamente seleccionado: $savedName")
            }
        }
    }

    // NUEVO: Función para obtener configuraciones guardadas como texto
    fun getSavedSettings(): String {
        val paperWidth = _paperWidth.value.displayName
        val selectedDevice = _selectedDevice.value?.name ?: "Ninguno"
        return "Ancho: $paperWidth | Dispositivo: $selectedDevice"
    }

    // NUEVO: Función para resetear configuraciones
    fun resetSettings() {
        sharedPreferences.edit().clear().apply()
        _paperWidth.value = PaperWidth.WIDTH_80MM
        _selectedDevice.value = null
        setConnectionStatus("Configuraciones restablecidas")
    }

    fun updateDeviceAlias(device: PrinterDevice, newAlias: String) {
        // Actualizar el alias del dispositivo
        _availableDevices.value = _availableDevices.value.map {
            if (it.address == device.address) it.copy(alias = newAlias) else it
        }

        if (_selectedDevice.value?.address == device.address) {
            _selectedDevice.value = _selectedDevice.value?.copy(alias = newAlias)
        }

        sharedPreferences.edit()
            .putString("alias_${device.address}", newAlias)
            .apply()

        setConnectionStatus("Alias actualizado: $newAlias")
    }

    private fun createPrinterDevice(device: BluetoothDevice): PrinterDevice {
        try {
            val deviceName = device.name ?: "Dispositivo desconocido"
            val savedAlias = sharedPreferences.getString(
                "alias_${device.address}",
                deviceName
            )

            return PrinterDevice(
                name = deviceName,
                address = device.address,
                isPaired = device.bondState == BluetoothDevice.BOND_BONDED,
                bluetoothDevice = device,
                type = PrinterDevice.PrinterType.BLUETOOTH,
                alias = savedAlias ?: deviceName // Usar el alias guardado o el nombre por defecto
            )
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al crear dispositivo")
            return PrinterDevice(
                name = "Dispositivo desconocido",
                address = device.address,
                isPaired = false,
                bluetoothDevice = device,
                type = PrinterDevice.PrinterType.BLUETOOTH,
                alias = "Dispositivo desconocido"
            )
        }
    }


    /*private fun addDiscoveredDevice(device: BluetoothDevice) {
        if (!hasBluetoothPermissions()) return

        try {
            val deviceName = device.name ?: "Dispositivo desconocido"
            if (isPrinterDevice(deviceName)) {
                val printerDevice = createPrinterDevice(device)

                val currentDevices = _availableDevices.value.toMutableList()
                if (!currentDevices.any { it.address == device.address }) {
                    currentDevices.add(printerDevice)
                    _availableDevices.value = currentDevices
                    setConnectionStatus("Dispositivo encontrado: $deviceName")
                }
            }
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al procesar dispositivo: ${e.message}")
        }
    }*/

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!hasBluetoothPermissions()) return

            try {
                when (intent.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        device?.let { addDiscoveredDevice(it) }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        _isScanning.value = false
                        setConnectionStatus("Búsqueda completada")
                        // Intentar cargar dispositivo guardado después de la búsqueda
                        loadSavedSelectedDevice()
                    }
                    BluetoothAdapter.ACTION_STATE_CHANGED -> {
                        val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                        _isBluetoothEnabled.value = state == BluetoothAdapter.STATE_ON
                    }
                }
            } catch (e: SecurityException) {
                setPermissionStatus("Error de permisos: ${e.message}")
            }
        }
    }

    init {
        checkBluetoothState()
        registerBluetoothReceiver()
        loadPairedDevices()
        loadSavedSelectedDevice()

        // Esperar antes de intentar reconexión
        viewModelScope.launch {
            delay(1500) // Esperar 2 segundos para inicialización completa

            if (loadConnectionState()) {
                tryAutoReconnect()
            }

            startConnectionMonitor()
        }
    }

    private fun startConnectionMonitor() {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(10000) // Verificar cada 10 segundos

                if (loadConnectionState()) {
                    _selectedDevice.value?.let { device ->
                        if (bluetoothSocket?.isConnected != true) {
                            setConnectionStatus("Conexión perdida, intentando reconectar...")
                            tryAutoReconnect()
                        }
                    }
                }
            }
        }
    }

    // MODIFICADO: Guardar dispositivo seleccionado
    fun selectDevice(device: PrinterDevice) {
        _selectedDevice.value = device
        saveSelectedDevice(device)
        setConnectionStatus("Dispositivo seleccionado: ${device.name}")
    }

    // MODIFICADO: Actualizar estado de conexión y guardar
    private fun updateDeviceConnectionStatus(device: PrinterDevice, isConnected: Boolean) {
        _availableDevices.value = _availableDevices.value.map {
            if (it.address == device.address) {
                it.copy(isConnected = isConnected)
            } else {
                it.copy(isConnected = false)  // Desconectar otros dispositivos
            }
        }

        if (isConnected) {
            val connectedDevice = device.copy(isConnected = true)
            _selectedDevice.value = connectedDevice
            saveSelectedDevice(connectedDevice)
        } else if (_selectedDevice.value?.address == device.address) {
            val disconnectedDevice = device.copy(isConnected = false)
            _selectedDevice.value = disconnectedDevice
            saveSelectedDevice(disconnectedDevice)
        }
    }

    private fun hasBluetoothPermissions(): Boolean {
        return _permissionsGranted.value && if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.BLUETOOTH_SCAN
                    ) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.BLUETOOTH_ADMIN
                    ) == PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun onPermissionsGranted() {
        _permissionsGranted.value = true
        setPermissionStatus("")
        checkBluetoothState()
        loadPairedDevices()
    }

    fun onPermissionsDenied() {
        _permissionsGranted.value = false
        setPermissionStatus("Se requieren permisos de Bluetooth para usar esta funcionalidad")
    }

    private fun checkBluetoothState() {
        if (hasBluetoothPermissions()) {
            try {
                _isBluetoothEnabled.value = bluetoothAdapter?.isEnabled == true
            } catch (e: SecurityException) {
                setPermissionStatus("No se pueden verificar permisos de Bluetooth")
                _isBluetoothEnabled.value = false
            }
        } else {
            setPermissionStatus("Permisos de Bluetooth requeridos")
            _isBluetoothEnabled.value = false
        }
    }

    private fun registerBluetoothReceiver() {
        try {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            }
            context.registerReceiver(bluetoothReceiver, filter)
        } catch (e: Exception) {
            setPermissionStatus("Error al registrar receptor Bluetooth")
        }
    }

    private fun loadPairedDevices() {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos requeridos para cargar dispositivos emparejados")
            return
        }

        try {
            bluetoothAdapter?.bondedDevices?.let { pairedDevices ->
                val devices = pairedDevices.mapNotNull { device ->
                    try {
                        val deviceName = device.name ?: "Dispositivo desconocido"
                        if (isPrinterDevice(deviceName)) {
                            PrinterDevice(
                                name = deviceName,
                                address = device.address,
                                isPaired = true,
                                bluetoothDevice = device,
                                type = PrinterDevice.PrinterType.BLUETOOTH, // Asignar tipo Bluetooth
                                alias = deviceName
                            )
                        } else null
                    } catch (e: SecurityException) {
                        null
                    }
                }
                _availableDevices.value = devices
                // Cargar dispositivo seleccionado después de cargar la lista
                loadSavedSelectedDevice()
            }
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al cargar dispositivos: ${e.message}")
        }
    }

    fun enableBluetooth() {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos de Bluetooth requeridos para activar")
            return
        }

        try {
            if (bluetoothAdapter?.isEnabled == false) {
                // Lanzar intent para activar Bluetooth
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                enableBtIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(enableBtIntent)
                setConnectionStatus("Solicitando activación de Bluetooth...")
            } else {
                _isBluetoothEnabled.value = true
                setConnectionStatus("Bluetooth ya está activado")
            }
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al activar Bluetooth: ${e.message}")
        } catch (e: Exception) {
            setConnectionStatus("Error al activar Bluetooth: ${e.message}")
        }
    }

    fun startDiscovery() {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos de Bluetooth requeridos para buscar dispositivos")
            return
        }

        try {
            if (bluetoothAdapter?.isDiscovering == true) {
                bluetoothAdapter.cancelDiscovery()
            }

            _isScanning.value = true
            setConnectionStatus("Buscando dispositivos...")
            setPermissionStatus("")

            if (bluetoothAdapter?.startDiscovery() == true) {
                setConnectionStatus("Búsqueda iniciada correctamente")
            } else {
                _isScanning.value = false
                setConnectionStatus("Error al iniciar búsqueda")
            }
        } catch (e: SecurityException) {
            _isScanning.value = false
            setPermissionStatus("Error de permisos al buscar: ${e.message}")
        }
    }

    fun stopDiscovery() {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos requeridos para detener búsqueda")
            return
        }

        try {
            bluetoothAdapter?.cancelDiscovery()
            _isScanning.value = false
            setConnectionStatus("Búsqueda detenida")
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al detener búsqueda: ${e.message}")
        }
    }

    private fun addDiscoveredDevice(device: BluetoothDevice) {
        if (!hasBluetoothPermissions()) return

        try {
            val deviceName = device.name ?: "Dispositivo desconocido"
            if (isPrinterDevice(deviceName)) {
                val printerDevice = createPrinterDevice(device)
                /*val printerDevice = PrinterDevice(
                    name = deviceName,
                    address = device.address,
                    isPaired = device.bondState == BluetoothDevice.BOND_BONDED,
                    bluetoothDevice = device,
                    type = PrinterDevice.PrinterType.BLUETOOTH,
                    alias = deviceName
                )*/

                val currentDevices = _availableDevices.value.toMutableList()
                if (!currentDevices.any { it.address == device.address }) {
                    currentDevices.add(printerDevice)
                    _availableDevices.value = currentDevices
                    setConnectionStatus("Dispositivo encontrado: ${printerDevice.name}")
                }
            }
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al procesar dispositivo: ${e.message}")
        }
    }

    /*private fun loadPairedDevices() {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos requeridos para cargar dispositivos emparejados")
            return
        }

        try {
            bluetoothAdapter?.bondedDevices?.let { pairedDevices ->
                val devices = pairedDevices.mapNotNull { device ->
                    try {
                        if (isPrinterDevice(device.name ?: "Dispositivo desconocido")) {
                            createPrinterDevice(device)
                        } else null
                    } catch (e: SecurityException) {
                        null
                    }
                }
                _availableDevices.value = devices
                loadSavedSelectedDevice()
            }
        } catch (e: SecurityException) {
            setPermissionStatus("Error de permisos al cargar dispositivos: ${e.message}")
        }
    }*/

    private fun isPrinterDevice(deviceName: String): Boolean {
        val printerKeywords = listOf(
            "printer", "impresora", "pos", "thermal", "receipt",
            "epson", "star", "citizen", "bixolon", "zebra", "tm-"
        )
        return printerKeywords.any { keyword ->
            deviceName.lowercase().contains(keyword)
        }
    }

    // Función para imprimir solo el contenido del PDF
    fun printPdfContent(pdfFilePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Convertir nuestro enum al enum del helper
                val width = when (paperWidth.value) {
                    PaperWidth.WIDTH_80MM -> PdfPaperWidth.WIDTH_80MM
                    PaperWidth.WIDTH_57MM -> PdfPaperWidth.WIDTH_57MM
                }

                // Generar datos de impresión
                val printPages = PdfPrintHelper.generatePrintDataFromPdf(pdfFilePath, width)

                // Enviar cada página a la impresora
                printPages.forEach { pageData ->
                    printRawData(pageData)
                }

                // Avanzar papel y cortar
                printRawData(PdfPrintHelper.getPaperFeedCommands(5))
                printRawData(PdfPrintHelper.getCutCommand())
            } catch (e: Exception) {
                setConnectionStatus("Error: ${e.message}")
            }
        }
    }

    // Imprimir contenido de texto
    fun printTextContent(text: String, size: Int = 1, center: Boolean = false) {
        val commands = ByteArrayOutputStream()

        // Comandos iniciales
        commands.write(byteArrayOf(0x1B, 0x40)) // Reset printer

        // Configurar tamaño de texto
        val sizeCommand = when (size) {
            2 -> byteArrayOf(0x1B, 0x21, 0x30) // Double size
            else -> byteArrayOf(0x1B, 0x21, 0x00) // Normal size
        }
        commands.write(sizeCommand)

        // Configurar alineación
        val alignCommand = if (center) {
            byteArrayOf(0x1B, 0x61, 0x01) // Center
        } else {
            byteArrayOf(0x1B, 0x61, 0x00) // Left
        }
        commands.write(alignCommand)

        // Añadir texto
        commands.write(text.toByteArray(Charsets.UTF_8))

        // Nueva línea
        commands.write(byteArrayOf(0x0A))

        printRawData(commands.toByteArray())
    }

    // Imprimir ticket de prueba
    fun printTestTicket() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                printTextContent("=== TICKET DE PRUEBA ===", 2, true)
                printTextContent("Fecha: ${java.util.Date()}")
                printTextContent("----------------------------")
                printTextContent("Producto 1      \$10.00")
                printTextContent("Producto 2      \$15.50")
                printTextContent("----------------------------")
                printTextContent("TOTAL:          \$25.50", 1, false)
                printTextContent("============================")
                printTextContent("¡Gracias por su compra!", 1, true)

                // Avanzar y cortar papel
                printRawData(byteArrayOf(0x0A, 0x0A, 0x0A)) // 3 líneas en blanco
                printRawData(byteArrayOf(0x1D, 0x56, 0x42, 0x00)) // Cortar papel

                setConnectionStatus("Ticket de prueba impreso")
            } catch (e: Exception) {
                setConnectionStatus("Error: ${e.message}")
            }
        }
    }

    // Enviar datos RAW a la impresora
    fun printRawData(data: ByteArray) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                bluetoothSocket?.outputStream?.apply {
                    write(data)
                    flush()
                }
                setConnectionStatus("Datos RAW enviados")
            } catch (e: IOException) {
                setConnectionStatus("Error RAW: ${e.message}")
            }
        }
    }

    fun connectToDevice(device: PrinterDevice) {
        if (!hasBluetoothPermissions()) {
            setPermissionStatus("Permisos de Bluetooth requeridos para conectar")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                setConnectionStatus("Conectando a ${device.name}...")

                device.bluetoothDevice?.let { bluetoothDevice ->
                    try {
                        bluetoothAdapter?.cancelDiscovery()
                    } catch (e: SecurityException) {
                        Log.e("Bluetooth", "Error al cancelar discovery: ${e.message}")
                    }

                    try {
                        // Cerrar socket existente si hay uno
                        bluetoothSocket?.close()

                        // Crear nuevo socket
                        bluetoothSocket = bluetoothDevice.createRfcommSocketToServiceRecord(printerUUID)

                        withContext(Dispatchers.IO) {
                            bluetoothSocket?.connect()
                        }

                        // Verificar conexión exitosa
                        if (bluetoothSocket?.isConnected == true) {
                            updateDeviceConnectionStatus(device, true)
                            saveConnectionState(true)  // Guardar estado
                            setConnectionStatus("Conectado exitosamente a ${device.name}")
                        } else {
                            setConnectionStatus("Error: No se pudo establecer conexión")
                            updateDeviceConnectionStatus(device, false)
                            saveConnectionState(false)  // Guardar estado
                        }
                    } catch (e: IOException) {
                        Log.e("Bluetooth", "Error de E/S: ${e.message}")
                        setConnectionStatus("Error de conexión: ${e.message}")
                        updateDeviceConnectionStatus(device, false)
                        saveConnectionState(false)
                    } catch (e: SecurityException) {
                        Log.e("Bluetooth", "Error de permisos: ${e.message}")
                        setPermissionStatus("Error de permisos: ${e.message}")
                        updateDeviceConnectionStatus(device, false)
                        saveConnectionState(false)
                    } catch (e: Exception) {
                        Log.e("Bluetooth", "Error inesperado: ${e.message}")
                        setConnectionStatus("Error: ${e.message}")
                        updateDeviceConnectionStatus(device, false)
                        saveConnectionState(false)
                    }
                }
            } catch (e: Exception) {
                Log.e("Bluetooth", "Error general: ${e.message}")
                setConnectionStatus("Error crítico: ${e.message}")
                saveConnectionState(false)
            }
        }
        // Al final, si se conecta exitosamente, cerrar el diálogo
        if (bluetoothSocket?.isConnected == true) {
            _showReconnectDialog.value = false
        }
    }

    fun disconnectDevice(device: PrinterDevice) {
        try {
            bluetoothSocket?.close()
            bluetoothSocket = null
            updateDeviceConnectionStatus(device, false)
            setConnectionStatus("Desconectado de ${device.name}")
            saveConnectionState(false)
        } catch (e: IOException) {
            setConnectionStatus("Error al desconectar: ${e.message}")
        }
    }

    fun savePrinterAlias(context: Context, alias: String, address: String) {
        val prefs = context.getSharedPreferences("printers", Context.MODE_PRIVATE)
        prefs.edit().putString(alias, address).apply()
    }

    fun getPrinterAddress(context: Context, alias: String): String? {
        val prefs = context.getSharedPreferences("printers", Context.MODE_PRIVATE)
        return prefs.getString(alias, null)
    }


    // Modificar la función tryAutoReconnect
    fun tryAutoReconnect() {
        if (!shouldAttemptReconnect()) {
            setConnectionStatus("No se cumplen las condiciones para reconexión automática")
            return
        }

        _showReconnectDialog.value = true
        _reconnectCancelled.value = false

        viewModelScope.launch(Dispatchers.IO) {
            val device = _selectedDevice.value ?: run {
                setConnectionStatus("Error: No hay dispositivo seleccionado para reconectar")
                _showReconnectDialog.value = false
                return@launch
            }

            var connectedSuccessfully = false
            var attempts = 0
            val maxAttempts = 3

            setConnectionStatus("Iniciando reconexión automática...")

            while (attempts < maxAttempts && !connectedSuccessfully && !_reconnectCancelled.value) {
                attempts++
                setConnectionStatus("Intento $attempts de reconexión...")

                try {
                    // Intentar conectar
                    connectToDevice(device)

                    // Esperar para verificar conexión
                    delay(1500)

                    // Verificar si realmente está conectado
                    connectedSuccessfully = bluetoothSocket?.isConnected == true

                    if (connectedSuccessfully) {
                        setConnectionStatus("Reconexión automática exitosa!")
                        _showReconnectDialog.value = false
                        return@launch
                    }
                } catch (e: Exception) {
                    setConnectionStatus("Error en intento $attempts: ${e.message}")
                }

                delay(3000) // Esperar 3 segundos entre intentos
            }

            if (!connectedSuccessfully) {
                setConnectionStatus("No se pudo reconectar después de $maxAttempts intentos")
                saveConnectionState(false)
            }

            _showReconnectDialog.value = false
        }
    }

    // Función para cancelar la reconexión
    fun cancelReconnect() {
        _reconnectCancelled.value = true
        _showReconnectDialog.value = false
        setConnectionStatus("Reconexión cancelada")
    }

    private fun shouldAttemptReconnect(): Boolean {
        val shouldReconnect = sharedPreferences.getBoolean(IS_CONNECTED_KEY, false) &&
                _permissionsGranted.value &&
                _isBluetoothEnabled.value &&
                _selectedDevice.value != null

        // Verificar adicionalmente si el dispositivo está disponible
        if (shouldReconnect) {
            val deviceAvailable = _availableDevices.value.any {
                it.address == _selectedDevice.value?.address
            }

            if (!deviceAvailable) {
                setConnectionStatus("Dispositivo guardado no está disponible")
                return false
            }
        }

        return shouldReconnect
    }

    fun checkPermissions(): Boolean {
        val hasPermissions = hasBluetoothPermissions()
        if (!hasPermissions) {
            setPermissionStatus("Se requieren permisos de Bluetooth para continuar")
        } else {
            setPermissionStatus("")
        }
        return hasPermissions
    }

    private fun setConnectionStatus(status: String) {
        _connectionStatus.value = status
    }

    private fun setPermissionStatus(status: String) {
        _permissionStatus.value = status
    }

    override fun onCleared() {
        super.onCleared()
        try {
            context.unregisterReceiver(bluetoothReceiver)
            bluetoothSocket?.close()
        } catch (e: Exception) {}
    }
}