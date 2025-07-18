package com.example.sdrimsac_app.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Configurations
import com.example.sdrimsac_app.models.ItemCash
import kotlinx.coroutines.launch


class ConfigurationViewModel : ViewModel() {
    private var apiService: ApiService? = null

    private val _configurations = mutableStateOf<Configurations?>(null)
    val configurations: State<Configurations?> = _configurations


    fun fetchConfigurations(token: String, fqdn: String) {
        Log.d("ItemsCashViewModel", "Token recibido: $token")
        Log.d("ItemsCashViewModel", "Subdominio usado: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService?.getConfiguration("Bearer $token")
                val response = apiService.getConfiguration("Bearer $token")
                /*if (response?.isSuccessful == true) {
                    _configurations.value = response.body()?.configurations
                } else {
                    Log.e("ConfigurationViewModel", "Respuesta inválida")
                }*/
                if (response.isSuccessful) {
                    _configurations.value = response.body()?.configurations
                    Log.d("ItemsViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("ItemsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }

            } catch (e: Exception) {
                Log.e("ConfigurationViewModel", "Error: ${e.message}")
            }
        }
    }
    // Funciones auxiliares para acceder a las configuraciones
    fun getConfig(key: String): Any? {
        return when (key) {
            "send_auto" -> configurations.value?.send_auto
            "formats" -> configurations.value?.formats
            "enable_whatsapp" -> configurations.value?.enable_whatsapp
            // Añade más casos según necesites
            else -> null
        }
    }

    fun isEnabled(key: String): Boolean {
        return when (key) {
            "quotation" -> configurations.value?.quotation ?: false
            "show_stock_cash" -> configurations.value?.show_stock_cash ?: false
            "sales_stock" -> configurations.value?.sales_stock ?: false
            else -> false
        }
    }
}
