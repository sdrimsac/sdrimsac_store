package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Persons
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class SearchCustomerViewModel : ViewModel() {

    private var apiService: ApiService? = null
    internal var isApiInitialized = false

    private val _clientes = MutableStateFlow<List<Persons>>(emptyList())
    val clientes: StateFlow<List<Persons>> = _clientes

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun initializeApiService(fqdn: String) {
        if (!isApiInitialized) {
            try {
                apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                isApiInitialized = true
                Log.d("SearchCustomerViewModel", "API inicializada correctamente")
            } catch (e: Exception) {
                Log.e("SearchCustomerViewModel", "Error al inicializar API: ${e.message}")
            }
        }
    }

    fun searchClientes(token: String, query: String) {
        if (query.length < 3) {
            Log.d("SearchCustomerViewModel", "Consulta demasiado corta: $query")
            return
        }

        Log.d("SearchCustomerViewModel", "Iniciando búsqueda con query: $query")

        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("SearchCustomerViewModel", "Realizando petición a la API...")
                val service = apiService
                if (service == null) {
                    Log.e("SearchCustomerViewModel", "API Service no está inicializado")
                    _clientes.value = emptyList()
                    _isLoading.value = false
                    return@launch
                }
                val response = service.searchCustomers("Bearer $token", query)

                Log.d("SearchCustomerViewModel", "Respuesta recibida - Código: ${response?.code()}")

                if (response?.isSuccessful == true) {
                    val customer = response.body()?.data?.customers ?: emptyList()
                    Log.d("SearchCustomerViewModel", "Búsqueda exitosa. Cantidad de resultados: ${customer.size}")
                    _clientes.value = customer
                } else {
                    Log.e("SearchCustomerViewModel", "Error en la respuesta: ${response?.errorBody()?.string()}")
                    _clientes.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("SearchCustomerViewModel", "Error en búsqueda: ${e.message}")
                Log.e("SearchCustomerViewModel", "StackTrace: ${e.stackTraceToString()}")
                _clientes.value = emptyList()
            } finally {
                _isLoading.value = false
                Log.d("SearchCustomerViewModel", "Búsqueda finalizada")
            }
        }
    }

    fun clearClientes() {
        _clientes.value = emptyList()
    }
}




