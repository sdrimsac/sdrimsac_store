package com.example.sdrimsac_app.ViewModel

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.*
import android.os.Build
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.repository.printRepository.USBConnectionManager
import com.example.sdrimsac_app.repository.printRepository.USBConnectionService
import com.example.sdrimsac_app.ui.print.pdf.PdfPrintHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.IOException
import kotlin.apply

class USBViewModel(private val context: Context) : ViewModel() {

    private val usbManager: UsbManager by lazy {
        context.getSystemService(Context.USB_SERVICE) as UsbManager
    }

    val devices = mutableStateListOf<UsbDevice>()
    val selectedDevice = mutableStateOf<UsbDevice?>(null)
    val errorMessage = mutableStateOf<String?>(null)
    val isScanning = mutableStateOf(false)


    // Usar MutableStateOf para exponer el estado en el ViewModel
    val isConnected = mutableStateOf(false)
    val connectedDevice = mutableStateOf<UsbDevice?>(null)

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                    }
                    device?.let { addDevice(it) }
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                    }
                    device?.let { removeDevice(it) }
                }
                ACTION_USB_PERMISSION -> {
                    val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
                    }
                    val permissionGranted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    if (permissionGranted && device != null) {
                        viewModelScope.launch(Dispatchers.IO) {
                            openConnection(device)
                        }
                    } else {
                        errorMessage.value = "Permiso denegado para el dispositivo ${device?.deviceName ?: "desconocido"}"
                    }
                }
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            addAction(ACTION_USB_PERMISSION)
        }

        // SOLUCIÓN: Especificar el flag de exportación explícitamente
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(
                context,
                usbReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Para versiones anteriores (Oreo+)
            context.registerReceiver(usbReceiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            // Para versiones muy antiguas
            context.registerReceiver(usbReceiver, filter)
        }

        discoverDevices()

        // Sincronizar dispositivo seleccionado con el conectado
        viewModelScope.launch {
            USBConnectionService.connectedDevice.collect { device ->
                if (device != null && selectedDevice.value?.deviceId != device.deviceId) {
                    selectedDevice.value = device
                }
            }
        }
    }

    override fun onCleared() {
        try {
            context.unregisterReceiver(usbReceiver)
        } catch (e: Exception) {
            // Ignorar si ya está desregistrado
        }
        super.onCleared()
    }

    private fun addDevice(device: UsbDevice) {
        if (!devices.any { it.deviceId == device.deviceId }) {
            devices.add(device)
        }
    }

    private fun removeDevice(device: UsbDevice) {
        devices.removeAll { it.deviceId == device.deviceId }
        if (selectedDevice.value?.deviceId == device.deviceId) {
            disconnect()
        }
    }

    fun discoverDevices() {
        isScanning.value = true
        errorMessage.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                devices.clear()
                val deviceList = usbManager.deviceList.values.toList()

                // Filtrar dispositivos que podrían ser impresoras
                val printerDevices = deviceList.filter { device ->
                    isPotentialPrinter(device)
                }

                devices.addAll(printerDevices)

                if (printerDevices.isEmpty()) {
                    errorMessage.value = "No se encontraron dispositivos de impresión USB"
                } else {
                    errorMessage.value = null
                }
            } catch (e: Exception) {
                errorMessage.value = "Error al buscar dispositivos: ${e.message}"
            } finally {
                isScanning.value = false
            }
        }
    }

    private fun isPotentialPrinter(device: UsbDevice): Boolean {
        // Clases USB comunes para impresoras
        return when (device.deviceClass) {
            UsbConstants.USB_CLASS_PRINTER -> true
            UsbConstants.USB_CLASS_VENDOR_SPEC -> true
            7 -> true // Clase de impresora
            else -> {
                // Verificar interfaces
                for (i in 0 until device.interfaceCount) {
                    val usbInterface = device.getInterface(i)
                    if (usbInterface.interfaceClass == UsbConstants.USB_CLASS_PRINTER ||
                        usbInterface.interfaceClass == 7) {
                        return true
                    }
                }
                false
            }
        }
    }

    fun selectDevice(device: UsbDevice) {
        selectedDevice.value = device
        errorMessage.value = null
    }

    fun connect() {
        val device = selectedDevice.value ?: return
        errorMessage.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (usbManager.hasPermission(device)) {
                    openConnection(device)
                } else {
                    requestUSBPermission(device)
                }
            } catch (e: Exception) {
                errorMessage.value = "Error al conectar: ${e.message}"
            }
        }
    }

    private fun requestUSBPermission(device: UsbDevice) {
        try {
            // Para Android 14+ (API 34+), usar enfoque más directo
            if (Build.VERSION.SDK_INT >= 34) { // API 34 = Android 14
                // Intentar conexión directa para Android 14+
                try {
                    val testConnection = usbManager.openDevice(device)
                    if (testConnection != null) {
                        testConnection.close()
                        openConnection(device)
                        return
                    }
                } catch (e: SecurityException) {
                    // Si falla, continuar con el método tradicional
                }
            }

            // Método tradicional para todas las versiones
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            val permissionIntent = PendingIntent.getBroadcast(
                context,
                device.deviceId,
                Intent(ACTION_USB_PERMISSION),
                flags
            )
            usbManager.requestPermission(device, permissionIntent)

        } catch (e: Exception) {
            errorMessage.value = "Error al solicitar permisos: ${e.message}"
        }
    }

    private fun openConnection(device: UsbDevice) {
        try {
            USBConnectionService.disconnect()

            Log.d("USBViewModel", "Intentando abrir conexión con: ${device.deviceName}")
            val connection = usbManager.openDevice(device)

            if (connection == null) {
                errorMessage.value = "No se pudo obtener conexión USB - Verifica permisos y que el dispositivo esté conectado"
                return
            }

            var found = false
            var usbInterface: UsbInterface? = null
            var usbEndpoint: UsbEndpoint? = null

            // Buscar interfaz compatible
            for (i in 0 until device.interfaceCount) {
                val usbinterface = device.getInterface(i)

                Log.d("USBViewModel", "Interfaz $i: clase=${usbinterface.interfaceClass}")

                // Buscar endpoint de salida
                for (j in 0 until usbinterface.endpointCount) {
                    val endpoint = usbinterface.getEndpoint(j)

                    if (endpoint.direction == UsbConstants.USB_DIR_OUT) {
                        Log.d("USBViewModel", "Endpoint $j: dirección=${endpoint.direction}, tipo=${endpoint.type}")

                        try {
                            if (connection.claimInterface(usbinterface, true)) {
                                usbInterface = usbinterface
                                usbEndpoint = endpoint
                                found = true
                                Log.d("USBViewModel", "Interfaz reclamada exitosamente")
                                break
                            }
                        } catch (e: Exception) {
                            Log.e("USBViewModel", "Error al reclamar interfaz: ${e.message}")
                        }
                    }
                }
                if (found) break
            }

            if (found) {
                USBConnectionService.updateConnectionState(
                    device = device,
                    connection = connection,
                    usbInterface = usbInterface,
                    endpoint = usbEndpoint,
                    status = "Conectado exitosamente a ${device.deviceName ?: "dispositivo USB"}"
                )
                errorMessage.value = "Conectado exitosamente a ${device.deviceName ?: "dispositivo USB"}"
            } else {
                connection.close()
                errorMessage.value = "No se encontró endpoint de salida compatible. El dispositivo puede no ser una impresora."
            }

        } catch (e: SecurityException) {
            errorMessage.value = "Permisos insuficientes: ${e.message}"
            USBConnectionService.disconnect()
        } catch (e: Exception) {
            errorMessage.value = "Error de conexión: ${e.message}"
            USBConnectionService.disconnect()
        }
    }

    fun disconnect() {
        USBConnectionManager.closeResources()
        errorMessage.value = "Desconectado"
    }

    fun printPdfContent(pdfPath: String) {
        val connectionData = USBConnectionService.getConnectionManager()
        if (connectionData == null) {
            errorMessage.value = "No hay conexión USB activa"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                errorMessage.value = "Procesando e imprimiendo documento..."

                // Usar PdfPrintHelper para convertir PDF a datos de impresión
                val printPages = PdfPrintHelper.generatePrintDataFromPdf(
                    pdfPath,
                    PdfPrintHelper.PaperWidth.WIDTH_80MM
                )

                if (printPages.isEmpty()) {
                    errorMessage.value = "El documento PDF no contiene páginas válidas para imprimir"
                    return@launch
                }

                // Enviar comandos iniciales
                sendPrintData(getInitCommands())

                // Imprimir cada página
                printPages.forEachIndexed { index, pageData ->
                    if (index > 0) {
                        // Separador entre páginas
                        sendPrintData(PdfPrintHelper.getPaperFeedCommands(2))
                    }
                    sendPrintData(pageData)
                }

                // Comandos finales
                sendPrintData(PdfPrintHelper.getPaperFeedCommands(3))
                sendPrintData(PdfPrintHelper.getCutCommand())

                errorMessage.value = "Documento impreso correctamente por USB"

            } catch (e: Exception) {
                errorMessage.value = "Error al imprimir documento: ${e.message}"
                Log.e("USBViewModel", "Error imprimiendo PDF", e)
            }
        }
    }

    private fun getInitCommands(): ByteArray {
        return byteArrayOf(
            0x1B, 0x40, // Inicializar impresora
            0x1B, 0x61, 0x00 // Alinear a la izquierda
        )
    }

    fun printTest() {
        val connectionData = USBConnectionService.getConnectionManager()
        if (connectionData == null) {
            errorMessage.value = "No hay conexión USB activa"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val testData = buildString {
                    append("\u001B@") // Inicializar impresora
                    append("\u001Ba\u0001") // Centrar texto
                    append("PRUEBA DE IMPRESIÓN USB\n")
                    append("Dispositivo: ${connectionData.device.deviceName}\n")
                    append("ID: ${connectionData.device.deviceId}\n")
                    append("VID:PID: ${connectionData.device.vendorId}:${connectionData.device.productId}\n")
                    append("\n\n")
                    append("\u001Bd\u0003") // Alimentar papel
                }.toByteArray(Charsets.UTF_8)

                sendPrintData(testData, connectionData)
                errorMessage.value = "Datos enviados a la impresora"
            } catch (e: Exception) {
                errorMessage.value = "Error de impresión: ${e.message}"
            }
        }
    }

    private fun sendPrintData(data: ByteArray, connectionData: USBConnectionManager.ConnectionData? = null) {
        val connection = connectionData ?: USBConnectionService.getConnectionManager()
        ?: throw IOException("Conexión no disponible")

        try {
            var offset = 0
            val packetSize = connection.endpoint.maxPacketSize

            while (offset < data.size) {
                val length = minOf(packetSize, data.size - offset)
                val bytesWritten = connection.connection.bulkTransfer(
                    connection.endpoint,
                    data,
                    offset,
                    length,
                    10000 // Timeout más largo
                )

                if (bytesWritten < 0) {
                    throw IOException("Error en transferencia USB: código $bytesWritten")
                }

                offset += length
            }
        } catch (e: Exception) {
            throw IOException("Error al enviar datos: ${e.message}")
        }
    }

    companion object {
        const val ACTION_USB_PERMISSION = "com.example.sdrimsac_app.USB_PERMISSION"
    }
}