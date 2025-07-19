package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Unit_type
import kotlinx.coroutines.launch


class UnitViewModel : ViewModel() {
    private val _unitType = MutableLiveData<List<Unit_type>>()
    val unitType: LiveData<List<Unit_type>> get() = _unitType
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordUnit(token: String, fqdn: String) {
        Log.d("PersonViewModel", "Token recibido: $token")
        Log.d("PersonViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getUnitTypes("Bearer $token")
                if (response.isSuccessful) {
                    _unitType.value = response.body()?.data ?: emptyList()
                    Log.d("PersonViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar Unidad de medida: ${response.code()}"
                    Log.e("PersonViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("PersonViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}