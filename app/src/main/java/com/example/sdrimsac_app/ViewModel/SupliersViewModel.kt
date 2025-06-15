package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Persons
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel

class SupliersViewModel : ViewModel() {

    private val _persons = MutableLiveData<List<Persons>>()
    val persons: LiveData<List<Persons>> get() = _persons

    fun RecordsSupliers(token: String, fqdn: String) {
        Log.d("SupliersViewModel", "Token recibido: $token")
        Log.d("SupliersViewModel", "Subdominio usado: $fqdn")//
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService.getCustomers("Bearer $token")
                val response = apiService.getCustomers("Bearer $token", "suppliers")
                if (response.isSuccessful) {
                    _persons.value = response.body()?.data ?: emptyList()
                    Log.d("SupliersViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("SupliersViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("SuplieresViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}