package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Companies
import kotlinx.coroutines.launch

class CompaniesViewModel : ViewModel() {
    private val _company = MutableLiveData<Companies>()
    val company: LiveData<Companies> get() = _company

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun recordCompanies(token: String, fqdn: String) {
        Log.d("CompaniesViewModel", "Token recibido: $token")
        Log.d("CompaniesViewModel", "Subdominio recibido: $fqdn")
        _isLoading.value = true
        _error.value = null

        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getCompany("Bearer $token")
                if (response.isSuccessful) {
                    _company.value = response.body()?.data
                    Log.d("CompaniesViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar empresa: ${response.code()}"
                    Log.d("CompaniesViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
                Log.e("CompaniesViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}