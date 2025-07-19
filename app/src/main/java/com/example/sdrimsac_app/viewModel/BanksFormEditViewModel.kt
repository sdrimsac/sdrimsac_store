package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.BanksFormEdit
import kotlinx.coroutines.launch

class BanksFormEditViewModel : ViewModel() {
    private val _bancos = MutableLiveData<List<BanksFormEdit>>()
    val bancos: LiveData<List<BanksFormEdit>> get() = _bancos
    private val _selectedBank = MutableLiveData<BanksFormEdit?>()
    val selectedBank: LiveData<BanksFormEdit?> get() = _selectedBank
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error
    fun EditBanks(token: String, fqdn: String, bankId: String) {
        Log.d("BanksFormEditViewModel", "Token recibido: $token")
        Log.d("BanksFormEditViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getBanksEdit("Bearer $token", bankId)
                Log.d("BanksFormEditViewModel", "Resuesta de la API: $response")
                if (response.isSuccessful) {
                    val banksData = response.body()?.data
                    Log.d("BanksFormEditViewModel", "Datos de banco: $banksData")
                    if (banksData != null) {
                        _bancos.value = listOf(banksData)
                        _selectedBank.value = banksData
                        Log.d("BanksFormEditViewModel", "Banco cargado: $banksData")
                    } else {
                        _error.value = "No se encontraron datos del banco"
                        Log.e("BanksFormEditViewModel", "Datos del banco nulos")
                    }
                } else {
                    _error.value = "Error al cargar categoria: ${response.code()}"
                    Log.e(
                        "BanksFormEditViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("BanksFormEditViewModel", "Exception al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearSelectedBanks() {
        _selectedBank.value = null
        Log.d("BanksFormEditViewModel", "Banco seleccionado limpio")
    }
}