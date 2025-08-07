package com.example.sdrimsac_app.repository.printRepository

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object USBConnectionService {
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _connectedDevice = MutableStateFlow<UsbDevice?>(null)
    val connectedDevice: StateFlow<UsbDevice?> = _connectedDevice.asStateFlow()

    private val _connectionStatus = MutableStateFlow<String?>(null)
    val connectionStatus: StateFlow<String?> = _connectionStatus.asStateFlow()

    var usbConnection: UsbDeviceConnection? = null
        private set
    var usbInterface: UsbInterface? = null
        private set
    var usbEndpoint: UsbEndpoint? = null
        private set

    fun updateConnectionState(
        device: UsbDevice?,
        connection: UsbDeviceConnection?,
        usbInterface: UsbInterface?,
        endpoint: UsbEndpoint?,
        status: String?
    ) {
        _connectedDevice.value = device
        this.usbConnection = connection
        this.usbInterface = usbInterface
        this.usbEndpoint = endpoint
        _isConnected.value = (connection != null && device != null && endpoint != null)
        _connectionStatus.value = status
    }

    fun disconnect() {
        try {
            usbInterface?.let {
                usbConnection?.releaseInterface(it)
            }
            usbConnection?.close()
        } catch (e: Exception) {
            // Ignorar errores al desconectar
        } finally {
            updateConnectionState(null, null, null, null, "Desconectado")
        }
    }

    fun getConnectionManager(): USBConnectionManager.ConnectionData? {
        return if (_isConnected.value && usbConnection != null && usbEndpoint != null) {
            USBConnectionManager.ConnectionData(
                connection = usbConnection!!,
                usbInterface = usbInterface,
                endpoint = usbEndpoint!!,
                device = _connectedDevice.value!!
            )
        } else null
    }
}