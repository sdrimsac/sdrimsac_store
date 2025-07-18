package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.PersonFormEdit
import kotlinx.coroutines.launch

class PersonFormEditViewModel : ViewModel() {
    private val _clientes = MutableLiveData<List<PersonFormEdit>>()
    val clientes: LiveData<List<PersonFormEdit>> get() = _clientes
    private val _selectedClient = MutableLiveData<PersonFormEdit?>()
    val selectedClient: LiveData<PersonFormEdit?> get() = _selectedClient
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error
    fun EditClients(token: String, fqdn: String, clienteId: String) {
        Log.d("PersonFormEditViewModel", "Token recibido: $token")
        Log.d("PersonFormEditViewModel", "Subdominio usado: $fqdn")
        // IMPORTANTE: Inicializar el estado de loading
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getPersonEdit("Bearer $token", clienteId)
                if (response.isSuccessful) {
                    val clientData = response.body()?.data
                    if (clientData != null) {
                        _clientes.value = listOf(clientData)
                        _selectedClient.value =
                            clientData // IMPORTANTE: Establecer el cliente seleccionado
                        Log.d("PersonFormEditViewModel", "Cliente cargado: $clientData")
                    } else {
                        _error.value = "No se encontraron datos del cliente"
                        Log.e("PersonFormEditViewModel", "Datos del cliente nulos")
                    }
                } else {
                    _error.value = "Error al cargar cliente: ${response.code()}"
                    Log.e(
                        "PersonFormEditViewModel",
                        "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
                Log.e("PersonFormEditViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                // IMPORTANTE: Finalizar el estado de loading
                _isLoading.value = false
            }
        }
    }

    // Función para limpiar el cliente seleccionado
    fun clearSelectedClient() {
        _selectedClient.value = null
        _clientes.value = emptyList()
        _error.value = null
        _isLoading.value = false
    }
}
