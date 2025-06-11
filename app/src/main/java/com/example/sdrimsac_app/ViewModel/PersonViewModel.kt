package com.example.sdrimsac_app.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.models.Persons
import kotlinx.coroutines.launch
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import android.util.Log



class PersonViewModel : ViewModel() {
    private val _clientes = MutableLiveData<List<Persons>>()
    val clientes: LiveData<List<Persons>> get() = _clientes

    fun RecordsClients(token: String, fqdn: String) {
        Log.d("PersonViewModel", "Token recibido: $token")
        Log.d("PersonViewModel", "Subdominio usado: $fqdn")// <-- Aquí validas el token
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getCustomers("Bearer $token")
                if (response.isSuccessful) {
                    //_clientes.value = response.body()
                    //_clientes.value = response.body()
                    _clientes.value = response.body()?.data ?: emptyList()
                    Log.d("PersonViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}
