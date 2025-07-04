package com.example.sdrimsac_app.repository.printRepository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "printer_settings")

class PrinterRepository(private val context: Context) {

    companion object {
        val ETHERNET_IP = stringPreferencesKey("ethernet_ip")
        val ETHERNET_PORT = stringPreferencesKey("ethernet_port")
    }

    // Guardar configuración Ethernet
    suspend fun saveEthernetConfig(ip: String, port: String) {
        context.dataStore.edit { preferences ->
            preferences[ETHERNET_IP] = ip
            preferences[ETHERNET_PORT] = port
        }
    }

    // Obtener configuración Ethernet
    val ethernetConfig: Flow<EthernetConfig> = context.dataStore.data.map { preferences ->
        EthernetConfig(
            ip = preferences[ETHERNET_IP] ?: "",
            port = preferences[ETHERNET_PORT] ?: "9100"
        )
    }
}

data class EthernetConfig(val ip: String, val port: String)