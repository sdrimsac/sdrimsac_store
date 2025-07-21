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

//    // Método para obtener un cliente específico por ID
//    fun getClientById(token: String, fqdn: String, clientId: String) {
//        Log.d("PersonFormEditViewModel", "Obteniendo cliente ID: $clientId")
//        Log.d("PersonFormEditViewModel", "Token: $token")
//        Log.d("PersonFormEditViewModel", "FQDN: $fqdn")
//
//        _isLoading.value = true
//        _error.value = null
//        _selectedClient.value = null
//
//        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
//        viewModelScope.launch {
//            try {
//                val response = apiService.getPersonEdit("Bearer $token", clientId)
//                Log.d("PersonFormEditViewModel", "Respuesta HTTP: ${response.code()}")
//
//                if (response.isSuccessful) {
//                    val responseBody = response.body()
//                    Log.d("PersonFormEditViewModel", "Respuesta completa: $responseBody")
//
//                    if (responseBody?.data != null && responseBody.data.isNotEmpty()) {
//                        // Tomar el primer elemento de la lista (debería ser solo uno)
//                        val clientData = responseBody.data.firstOrNull()
//                        _selectedClient.value = clientData
//                        Log.d("PersonFormEditViewModel", "Cliente obtenido exitosamente: $clientData")
//                    } else {
//                        _error.value = "No se encontraron datos del cliente"
//                        Log.e("PersonFormEditViewModel", "Respuesta sin datos del cliente")
//                    }
//                } else {
//                    val errorMsg = "Error HTTP: ${response.code()}"
//                    val errorBody = response.errorBody()?.string()
//                    _error.value = "$errorMsg - $errorBody"
//                    Log.e("PersonFormEditViewModel", "$errorMsg - $errorBody")
//                }
//            } catch (e: Exception) {
//                val errorMsg = "Error de conexión: ${e.message}"
//                _error.value = errorMsg
//                Log.e("PersonFormEditViewModel", errorMsg, e)
//
//                // Si el error es de parsing JSON, intentar manejar como objeto único
//                if (e.message?.contains("Expected BEGIN_ARRAY but was BEGIN_OBJECT") == true) {
//                    Log.d("PersonFormEditViewModel", "Intentando parsear como objeto único...")
//                    handleSingleObjectResponse(token, fqdn, clientId)
//                }
//            } finally {
//                _isLoading.value = false
//            }
//        }
//    }
//
//    // Método para manejar respuesta como objeto único
//    private suspend fun handleSingleObjectResponse(token: String, fqdn: String, clientId: String) {
//        try {
//            // Usar una llamada raw para obtener el JSON como string
//            val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
//            val response = apiService.getPersonEditRaw("Bearer $token", clientId)
//
//            if (response.isSuccessful) {
//                val responseBody = response.body()?.string()
//                Log.d("PersonFormEditViewModel", "Respuesta raw: $responseBody")
//
//                if (responseBody != null) {
//                    try {
//                        // Parsear manualmente
//                        val gson = com.google.gson.Gson()
//                        val jsonObject = gson.fromJson(responseBody, com.google.gson.JsonObject::class.java)
//                        val dataElement = jsonObject.get("data")
//
//                        if (dataElement != null && dataElement.isJsonObject) {
//                            // Si es un objeto, parsearlo como PersonForm
//                            val clientData = gson.fromJson(dataElement, PersonFormEdit::class.java)
//                            _selectedClient.value = clientData
//                            Log.d("PersonFormEditViewModel", "Cliente parseado como objeto: $clientData")
//                        } else {
//                            _error.value = "Formato de respuesta no válido"
//                        }
//                    } catch (e: Exception) {
//                        _error.value = "Error al parsear respuesta: ${e.message}"
//                        Log.e("PersonFormEditViewModel", "Error parsing manual", e)
//                    }
//                }
//            }
//        } catch (e: Exception) {
//            Log.e("PersonFormEditViewModel", "Error en handleSingleObjectResponse", e)
//        }
//    }
//
//    // Limpiar el cliente seleccionado
//    fun clearSelectedClient() {
//        _selectedClient.value = null
//        _error.value = null
//        _isLoading.value = false
//    }
//
//    // Método para reintentar la carga
//    fun retry(token: String, fqdn: String, clientId: String) {
//        getClientById(token, fqdn, clientId)
//    }


//// Método original para obtener todos los clientes (si lo necesitas)
