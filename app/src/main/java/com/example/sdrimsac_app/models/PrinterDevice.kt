package com.example.sdrimsac_app.models

import android.bluetooth.BluetoothDevice


data class PrinterDevice(
    val name: String,
    val address: String,
    val isConnected: Boolean = false,
    val type: PrinterType,
    val isPaired: Boolean = false,
    val bluetoothDevice: BluetoothDevice? = null,
    var alias: String = name
    //var alias: String
    //val alias: String = sharedPreferences?.getString("alias_$address", name) ?: name
) {
    enum class PrinterType {
        BLUETOOTH,
        ETHERNET,
        USB
    }

    companion object {
        fun create(
            name: String,
            address: String,
            isConnected: Boolean = false,
            type: PrinterType,
            isPaired: Boolean = false,
            bluetoothDevice: BluetoothDevice? = null,
            sharedPreferences: android.content.SharedPreferences,
            alias: String = name
        ): PrinterDevice {
            val savedAlias = sharedPreferences.getString("alias_$address", name) ?: name
            return PrinterDevice(
                name = name,
                address = address,
                isConnected = isConnected,
                type = type,
                isPaired = isPaired,
                bluetoothDevice = bluetoothDevice,
                alias = savedAlias
            )
        }
    }
}



