package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.BrandFormEdit
import kotlinx.coroutines.launch

class BrandFormEditviewModel : ViewModel() {
    private val _selectedBrand = MutableLiveData<BrandFormEdit?>(null)
    val selectedBrand: LiveData<BrandFormEdit?> get() = _selectedBrand

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun loadBrand(token: String, fqdn: String, brandId: String) {
        Log.d("BrandVM", "Cargando marca ID: $brandId")
        _isLoading.value = true
        _error.value = null

        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)

        viewModelScope.launch {
            try {
                val response = apiService.getBrandEdit("Bearer $token", brandId)
                Log.d("BrandVM", "Respuesta HTTP: ${response.code()}")

                if (response.isSuccessful) {
                    val brandData = response.body()
                    if (brandData != null) {
                        _selectedBrand.value = brandData
                        Log.d("BrandVM", "Marca cargada: $brandData")
                    } else {
                        _error.value = "Datos de marca vacíos"
                        Log.e("BrandVM", "Respuesta exitosa pero sin datos")
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Sin detalles"
                    _error.value = "Error ${response.code()}: $errorBody"
                    Log.e("BrandVM", "Error HTTP: $errorBody")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
                Log.e("BrandVM", "Excepción: ${e.stackTraceToString()}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSelectedBrand() {
        _selectedBrand.value = null
        Log.d("BrandVM", "Marca seleccionada limpiada")
    }
}