package com.example.sdrimsac_app.Printer

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.sdrimsac_app.repository.printRepository.PrinterRepository
import com.example.sdrimsac_app.repository.printRepository.dataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first
import java.net.InetSocketAddress
import java.net.Socket


data class PrinterInfo(
    val id: String,
    val name: String,
    val address: String,
    val type: String,
    val status: Boolean = true
)

class PrinterDiscoveryManager(private val context: Context) {

    /*fun getAllPrinters(): List<PrinterInfo> {
        val printers = mutableListOf<PrinterInfo>()

        printers.addAll(getBluetoothPrinters())
        printers.addAll(getUsbPrinters())
        printers.addAll(getEthernetPrinters())

        return printers
    }*/

    suspend fun getAllPrinters(): List<PrinterInfo> {
        val printers = mutableListOf<PrinterInfo>()

        printers.addAll(getBluetoothPrinters())
        printers.addAll(getUsbPrinters())
        printers.addAll(getEthernetPrinters()) // Ahora es válido llamar a la función suspend

        return printers
    }

    private fun getBluetoothPrinters(): List<PrinterInfo> {
        val list = mutableListOf<PrinterInfo>()
        val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

        Log.d("PrinterDiscovery", "Iniciando búsqueda Bluetooth")

        if (bluetoothAdapter == null) {
            Log.d("PrinterDiscovery", "Bluetooth no soportado en este dispositivo")
            return list
        }

        if (!bluetoothAdapter.isEnabled) {
            Log.d("PrinterDiscovery", "Bluetooth está desactivado")
            return list
        }

        // Verificar si el permiso está concedido
        if (bluetoothAdapter != null &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            bluetoothAdapter.bondedDevices.forEach { device ->
                //val alias = getPrintersFromPreferences(device.address)
                list.add(
                    PrinterInfo(
                        name = device.name,
                        address = device.address,
                        type = "Bluetooth",
                        id = device.address,
                    )
                )
            }
        } else {
            // Aquí puedes pedir el permiso si no está concedido
            ActivityCompat.requestPermissions(
                context as Activity,
                arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                1001
            )
        }

        return list
    }

    private fun getUsbPrinters(): List<PrinterInfo> {
        val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
        val list = mutableListOf<PrinterInfo>()

        for (device in usbManager.deviceList.values) {
            list.add(
                PrinterInfo(
                    name = device.deviceName,
                    address = "${device.vendorId}:${device.productId}",
                    type = "USB",
                    id = "${device.vendorId}:${device.productId}" // Usar vendorId y productId como ID
                )
            )
        }

        return list
    }

    /*private fun getEthernetPrinters(): List<PrinterInfo> {
        
        // Aquí debes poner las IPs conocidas o escanear
        val knownPrinters = listOf("192.168.0.100", "192.168.0.101")
        val list = mutableListOf<PrinterInfo>()

        knownPrinters.forEach { ip ->
            if (checkPrinterAt(ip)) {
                list.add(
                    PrinterInfo(
                        name = "Ethernet Printer ($ip)",
                        address = ip,
                        type = "Ethernet",
                        id = ip, // Usar la IP como ID
                    )
                )
            }
        }

        return list
    }*/
    companion object {
        private val PRINTERS = stringPreferencesKey("printers")
    }

    private suspend fun getEthernetPrinters(): List<PrinterInfo> {

        Log.d("PrinterDiscovery", "Buscando impresoras Ethernet guardadas")
        // Leer impresoras guardadas de DataStore
        val preferences = context.dataStore.data.first()
        val json = preferences[PRINTERS] ?: "[]"

        Log.d("PrinterDiscovery", "JSON recuperado: $json")

        val savedPrinters: List<PrinterRepository.PrinterConfig> = Gson().fromJson(
            json,
            object : TypeToken<List<PrinterRepository.PrinterConfig>>() {}.type
        )

        Log.d("PrinterDiscovery", "Impresoras guardadas: ${savedPrinters.size}")

        val list = mutableListOf<PrinterInfo>()

        savedPrinters.forEach { config ->
            if (checkPrinterAt(config.ip)) {
                list.add(
                    PrinterInfo(
                        name = config.name,
                        address = config.ip,
                        type = "Ethernet",
                        id = config.ip
                    )
                )
            }
        }

        return list
    }

    private fun checkPrinterAt(ip: String, port: Int = 9100): Boolean {
        return try {
            Log.d("PrinterDiscovery", "Verificando impresora en $ip")
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, port), 1000) // Aumentar timeout
                Log.d("PrinterDiscovery", "Conexión exitosa a $ip")
                true
            }
        } catch (e: Exception) {
            Log.d("PrinterDiscovery", "Error conectando a $ip: ${e.message}")
            false
        }
    }



    /*private fun checkPrinterAt(ip: String, port: Int = 9100): Boolean {
        return try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, port), 200)
                true
            }
        } catch (_: Exception) {
            false
        }
    }*/
}