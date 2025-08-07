package com.example.sdrimsac_app.repository.printRepository

import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.util.Log

object USBConnectionManager {

    data class ConnectionData(
        val connection: UsbDeviceConnection,
        val usbInterface: UsbInterface?,
        val endpoint: UsbEndpoint,
        val device: UsbDevice
    )

    // Propiedades deprecated - mantener por compatibilidad
    @Deprecated("Usar USBConnectionService en su lugar")
    var usbConnection: UsbDeviceConnection?
        get() = USBConnectionService.usbConnection
        set(value) {
            if (value != USBConnectionService.usbConnection) {
                val currentDevice = USBConnectionService.connectedDevice.value
                val currentInterface = USBConnectionService.usbInterface
                val currentEndpoint = USBConnectionService.usbEndpoint
                USBConnectionService.updateConnectionState(
                    currentDevice, value, currentInterface, currentEndpoint,
                    if (value != null) "Conectado" else "Desconectado"
                )
            }
        }

    @Deprecated("Usar USBConnectionService en su lugar")
    var usbInterface: UsbInterface?
        get() = USBConnectionService.usbInterface
        set(value) {
            val currentDevice = USBConnectionService.connectedDevice.value
            val currentConnection = USBConnectionService.usbConnection
            val currentEndpoint = USBConnectionService.usbEndpoint
            USBConnectionService.updateConnectionState(
                currentDevice, currentConnection, value, currentEndpoint, null
            )
        }

    @Deprecated("Usar USBConnectionService en su lugar")
    var usbEndpoint: UsbEndpoint?
        get() = USBConnectionService.usbEndpoint
        set(value) {
            val currentDevice = USBConnectionService.connectedDevice.value
            val currentConnection = USBConnectionService.usbConnection
            val currentInterface = USBConnectionService.usbInterface
            USBConnectionService.updateConnectionState(
                currentDevice, currentConnection, currentInterface, value, null
            )
        }

    @Deprecated("Usar USBConnectionService en su lugar")
    var currentDevice: UsbDevice?
        get() = USBConnectionService.connectedDevice.value
        set(value) {
            val currentConnection = USBConnectionService.usbConnection
            val currentInterface = USBConnectionService.usbInterface
            val currentEndpoint = USBConnectionService.usbEndpoint
            USBConnectionService.updateConnectionState(
                value, currentConnection, currentInterface, currentEndpoint, null
            )
        }

    fun closeResources() {
        USBConnectionService.disconnect()
    }
}