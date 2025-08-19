package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Banks
import kotlinx.coroutines.launch

class BanksViewModel : ViewModel() {
    private val _banks = MutableLiveData<List<Banks>>()
    val banks: LiveData<List<Banks>> get() = _banks
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordBanks(token: String, fqdn: String) {
        Log.d("BanksViewModel", "Token recibido: $token")
        Log.d("BanksViewModel", "Subdominio recibido: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getBanks("Bearer $token")
                if (response.isSuccessful) {
                    _banks.value = response.body()?.data ?: emptyList()
                    Log.d("BanksViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar categoria: ${response.code()}"
                    Log.d("BanksViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("BanksViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}