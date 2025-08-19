package com.example.sdrimsac_app.repository.printRepository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "printer_settings")

class PrinterRepository(private val context: Context) {


    companion object {
        val PRINTERS = stringPreferencesKey("ethernet_printers")
    }
    data class PrinterConfig(val name: String, val ip: String, val port: String)

    suspend fun savePrinter(name: String, ip: String, port: String) {
        context.dataStore.edit { preferences ->
            val currentList = getPrintersFromPreferences(preferences)
            val updatedList = currentList.toMutableList()

            val index = updatedList.indexOfFirst { it.ip == ip }

            if (index >= 0) {
                // Actualizar la impresora existente
                updatedList[index] = PrinterConfig(name, ip, port)
            } else {
                // Verificar que la IP no exista antes de agregar
                if (!updatedList.any { it.ip == ip }) {
                    updatedList.add(PrinterConfig(name, ip, port))
                }
            }

            preferences[PRINTERS] = Gson().toJson(updatedList)
        }
    }

    /*suspend fun deletePrinter(name: String) {
        context.dataStore.edit { preferences ->
            val currentList = getPrintersFromPreferences(preferences)
            val updatedList = currentList.filter { it.name != name }
            preferences[PRINTERS] = Gson().toJson(updatedList)
        }
    }*/

    suspend fun deletePrinter(ip: String) {
        context.dataStore.edit { preferences ->
            val currentList = getPrintersFromPreferences(preferences)
            val updatedList = currentList.filter { it.ip != ip }
            preferences[PRINTERS] = Gson().toJson(updatedList)
        }
    }

    val printersFlow: Flow<List<PrinterConfig>> = context.dataStore.data.map { preferences ->
        getPrintersFromPreferences(preferences)
    }

    private fun getPrintersFromPreferences(preferences: Preferences): List<PrinterConfig> {
        val json = preferences[PRINTERS] ?: "[]"
        return try {
            val type = object : TypeToken<List<PrinterConfig>>() {}.type
            Gson().fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }


}
