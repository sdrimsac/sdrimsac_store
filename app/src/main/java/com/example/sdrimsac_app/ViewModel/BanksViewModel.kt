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

    fun RecordBanks(token: String, fqdn: String) {
        Log.d("BanksViewModel", "Token recibido: $token")
        Log.d("BanksViewModel", "Subdominio recibido: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getBanks("Bearer $token")
                if (response.isSuccessful) {
                    _banks.value = response.body()?.data ?: emptyList()
                    Log.d("BanksViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.d("BanksViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("BanksViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}