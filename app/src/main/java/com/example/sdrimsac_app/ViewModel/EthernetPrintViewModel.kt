package com.example.sdrimsac_app.ViewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.repository.printRepository.PrinterRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetSocketAddress
import java.net.Socket
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.tcp.TcpConnection
import com.example.sdrimsac_app.ui.print.pdf.PdfPrintHelper
import java.io.OutputStream
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.text.toIntOrNull
import java.text.SimpleDateFormat
import java.util.Date
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class EthernetPrintViewModel(private val context: Context) : ViewModel() {


    private val repository = PrinterRepository(context)

    val printers = repository.printersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Estados para la configuración
    var ipAddress by mutableStateOf("192.168.1.100")
        private set
    var port by mutableStateOf("9100")
        private set
    var printerName by mutableStateOf("Impresora Ethernet")

    // Estados para la prueba de conexión
    var connectionStatus by mutableStateOf<ConnectionStatus>(ConnectionStatus.Idle)
        private set

    // Estados para validación
    var isIpValid by mutableStateOf(true)
        private set

    // Estados para feedback de guardado
    var saveStatus by mutableStateOf(SaveStatus.Idle)
        private set



    var printStatus by mutableStateOf<PrintStatus>(PrintStatus.Idle)
        private set

    /*init {
        // Cargar configuración guardada al iniciar
        viewModelScope.launch {
            repository.ethernetConfig.collect { config ->
                if (config.ip.isNotEmpty()) {
                    ipAddress = config.ip
                    port = config.port
                    printerName = config.name
                    isIpValid = validateIpAddress(ipAddress)
                }
            }
        }
    }*/

    init {
        // Cargar configuración guardada al iniciar
        viewModelScope.launch {
            repository.printersFlow.collect { printers ->
                // Tomar la primera impresora si existe
                printers.firstOrNull()?.let { printer ->
                    ipAddress = printer.ip
                    port = printer.port
                    printerName = printer.name
                    isIpValid = validateIpAddress(ipAddress)
                }
            }
        }
    }

    // Función mejorada para imprimir tickets con reintentos
    fun printTicket(ticketContent: String) {
        printStatus = PrintStatus.Printing

        viewModelScope.launch(Dispatchers.IO) {
            var connection: TcpConnection? = null
            var attempts = 0
            val maxAttempts = 3

            while (attempts < maxAttempts) {
                try {
                    // 1. Verificar conectividad básica primero
                    if (!testBasicConnection()) {
                        throw Exception("No se puede alcanzar la impresora")
                    }

                    // 2. Crear conexión TCP
                    connection = TcpConnection(ipAddress, port.toIntOrNull() ?: 9100)

                    // 3. Conectar con timeout extendido (10 segundos)
                    val isConnected = withTimeoutOrNull(10000) {
                        try {
                            connection.connect()
                            true
                        } catch (e: Exception) {
                            false
                        }
                    }

                    if (isConnected != true) {
                        throw Exception("Timeout de conexión")
                    }

                    // 4. Crear instancia de impresora
                    val printer = EscPosPrinter(
                        connection,
                        203, // DPI
                        48f, // Ancho papel en mm
                        32   // Columnas
                    )

                    // 5. Añadir delay de estabilización (500ms)
                    delay(500)

                    // 6. Imprimir con timeout
                    withTimeoutOrNull(10000) {
                        printer.printFormattedTextAndCut(ticketContent)
                    } ?: throw Exception("Timeout de impresión")

                    // 7. Añadir delay para cortar papel (1 segundo)
                    delay(1000)

                    withContext(Dispatchers.Main) {
                        printStatus = PrintStatus.Success
                    }
                    return@launch // Salir del bucle si fue exitoso

                } catch (e: Exception) {
                    attempts++
                    Log.e("PrintAttempt", "Intento $attempts fallido: ${e.message}")

                    // Esperar un poco antes de reintentar (aumentando el delay)
                    delay(1000L * attempts)

                    if (attempts >= maxAttempts) {
                        withContext(Dispatchers.Main) {
                            printStatus = PrintStatus.Error(
                                "${e.message} (después de $maxAttempts intentos)"
                            )
                        }
                    }
                } finally {
                    // Cerrar conexión siempre
                    try {
                        connection?.disconnect()
                    } catch (e: Exception) {
                        Log.e("ConnectionClose", "Error al cerrar conexión", e)
                    }
                }
            }

            // Resetear estado después de 3 segundos
            withContext(Dispatchers.Main) {
                delay(3000)
                printStatus = PrintStatus.Idle
            }
        }
    }

    suspend fun testBasicConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                withTimeoutOrNull(6000) {
                    val socket = Socket()
                    try {
                        socket.connect(
                            InetSocketAddress(ipAddress, port.toIntOrNull() ?: 9100),
                            6000
                        )
                        true
                    } finally {
                        socket.close()
                    }
                } ?: false
            } catch (e: Exception) {
                false
            }
        }
    }

    // Nueva función para imprimir PDF
    fun printPdfContent(pdfFilePath: String) {
        printStatus = PrintStatus.Printing

        viewModelScope.launch(Dispatchers.IO) {
            var socket: Socket? = null
            var outputStream: OutputStream? = null

            try {
                // 1. Verificar conectividad básica
                if (!testBasicConnection()) {
                    throw Exception("No se puede alcanzar la impresora Ethernet")
                }

                // 2. Crear socket TCP
                val portNumber = port.toIntOrNull() ?: 9100 // Usa 9100 como valor por defecto
                socket = Socket().apply {
                    connect(InetSocketAddress(ipAddress, portNumber), 7500)
                    soTimeout = 7500
                }

                // 3. Obtener output stream
                outputStream = socket.getOutputStream()

                // 4. Generar datos de impresión
                val paperWidth = PdfPrintHelper.PaperWidth.WIDTH_80MM
                val printPages = PdfPrintHelper.generatePrintDataFromPdf(pdfFilePath, paperWidth)

                // 5. Enviar cada página
                printPages.forEach { pageData ->
                    outputStream.write(pageData)
                    outputStream.flush()
                }

                // 6. Enviar comandos finales
                outputStream.write(PdfPrintHelper.getPaperFeedCommands(3))
                outputStream.write(PdfPrintHelper.getCutCommand())
                outputStream.flush()

                withContext(Dispatchers.Main) {
                    printStatus = PrintStatus.Success
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    printStatus = PrintStatus.Error(
                        "Error Ethernet: ${e.message ?: "Error desconocido"}"
                    )
                    Log.e("ErrorPrint", "Error al imprimir PDF", e)
                }
            } finally {
                try {
                    outputStream?.close()
                } catch (e: Exception) {
                    Log.e("EthernetPrint", "Error al cerrar output stream", e)
                }
                try {
                    socket?.close()
                } catch (e: Exception) {
                    Log.e("EthernetPrint", "Error al cerrar socket", e)
                }
            }
            delay(3000)
            printStatus = PrintStatus.Idle
        }
    }

    fun generateTestTicket(): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm")
        val now = Date()

        return """
            [C]<u>COMPROBANTE DE PRUEBA</u>
            [L]
            [C]================================
            [L]Fecha: [R]${dateFormat.format(now)}
            [C]--------------------------------
            [L]Producto 1       [R]10.00
            [L]Producto 2       [R]15.50
            [C]--------------------------------
            [R]TOTAL: 25.50
            [L]
            [C]<b>¡Gracias por su preferencia!</b>
            [L]
            [C]<qrcode size='20'>https://tu-empresa.com</qrcode>
            [L]
            [C]${SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(now)}
            [L]
            [L]  <!-- Espacio extra para corte -->
        """.trimIndent()
    }

    // Estado de impresión
    sealed class PrintStatus {
        object Idle : PrintStatus()
        object Printing : PrintStatus()
        object Success : PrintStatus()
        data class Error(val message: String) : PrintStatus()
    }

    fun updateIpAddress(newIp: String) {
        ipAddress = newIp
        isIpValid = validateIpAddress(newIp)
    }

    fun updatePort(newPort: String) {
        port = newPort
    }

    fun saveConfiguration() {
        viewModelScope.launch {
            repository.savePrinter(printerName, ipAddress, port) // ahora con nombre
            saveStatus = SaveStatus.Success
            delay(2000)
            saveStatus = SaveStatus.Idle
        }
    }

    fun DeleteConfiguration() {
        viewModelScope.launch {
            repository.deletePrinter(printerName) // ahora con nombre
            saveStatus = SaveStatus.Success
            delay(2000)
            saveStatus = SaveStatus.Idle
        }
    }

    // EN VIEWMODEL
    private suspend fun testRealPrinterConnection(): Boolean {
        return withContext(Dispatchers.IO) {
            var socket: Socket? = null
            try {
                val portNumber = port.toIntOrNull() ?: 9100
                socket = Socket().apply {
                    connect(InetSocketAddress(ipAddress, portNumber), 5000)
                    soTimeout = 3000  // Timeout para lectura
                }

                val outputStream = socket.getOutputStream()
                outputStream.write(byteArrayOf(0x1B, 0x76)) // Comando alternativo más compatible
                outputStream.flush()

                val inputStream = socket.getInputStream()
                val response = ByteArray(1)
                val bytesRead = try {
                    inputStream.read(response)
                } catch (e: java.net.SocketTimeoutException) {
                    0 // Timeout de lectura no es fatal
                }

                // Considerar éxito si al menos se pudo conectar
                return@withContext true

            } catch (e: Exception) {
                false
            } finally {
                try {
                    socket?.close()
                } catch (e: Exception) {
                    Log.e("SocketClose", "Error closing socket", e)
                }
            }
        }
    }

    // ACTUALIZAR testConnection()
    fun testConnection() {
        connectionStatus = ConnectionStatus.Testing

        viewModelScope.launch {
            try {
                // Validar configuración primero
                val portInt = port.toIntOrNull()
                if (!isIpValid || portInt == null || portInt !in 1..65535) {
                    throw Exception("Configuración inválida")
                }

                val isConnected = testRealPrinterConnection()

                connectionStatus = if (isConnected) {
                    ConnectionStatus.Success
                } else {
                    ConnectionStatus.Error("No se pudo conectar a la impresora")
                }
            } catch (e: Exception) {
                connectionStatus = when (e) {
                    is SocketTimeoutException -> ConnectionStatus.Error("Timeout: Impresora inalcanzable")
                    is ConnectException -> ConnectionStatus.Error("Puerto bloqueado o IP incorrecta")
                    is UnknownHostException -> ConnectionStatus.Error("Dirección IP inválida")
                    else -> ConnectionStatus.Error(e.message ?: "Error desconocido")
                }
            } finally {
                delay(3000)
                connectionStatus = ConnectionStatus.Idle
            }
        }
    }

    private fun validateIpAddress(ip: String): Boolean {
        val pattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
        return ip.matches(pattern.toRegex())
    }

    // 2. Modifica la definición de ConnectionStatus
    sealed class ConnectionStatus {
        object Idle : ConnectionStatus()
        object Testing : ConnectionStatus()
        object Success : ConnectionStatus()
        data class Error(val message: String) : ConnectionStatus()  // Ahora con parámetro
    }

    enum class SaveStatus {
        Idle, Success
    }
}
