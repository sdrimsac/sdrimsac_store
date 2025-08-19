package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Brands
import kotlinx.coroutines.launch


class BrandViewModel : ViewModel() {
    private val _brands = MutableLiveData<List<Brands>>()
    val brands: LiveData<List<Brands>> get() = _brands
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordBrands(token: String, fqdn: String) {
        Log.d("PersonViewModel", "Token recibido: $token")
        Log.d("PersonViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getBrands("Bearer $token")
                if (response.isSuccessful) {
                    _brands.value = response.body()?.data ?: emptyList()
                    Log.d("PersonViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar notas de ventas: ${response.code()}"
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
