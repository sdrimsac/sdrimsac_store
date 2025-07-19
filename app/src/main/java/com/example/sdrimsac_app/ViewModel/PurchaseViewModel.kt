package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Purchases
import kotlinx.coroutines.launch
import okhttp3.ResponseBody


class PurchaseViewModel : ViewModel() {
    private val _purchases = MutableLiveData<List<Purchases>>()
    val purchases: LiveData<List<Purchases>> get() = _purchases
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    fun RecordPurchases(token: String, fqdn: String) {
        Log.d("PurchasesViewModel", "Token recibido: $token")
        Log.d("PurchasesViewModel", "Subdominio usado: $fqdn")
        _isLoading.value = true
        _error.value = null
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getPurchases("Bearer $token")
                if (response.isSuccessful) {
                    //_items.value = response.body()?.data ?: emptyList()
                    //_items.value = response.body() ?: emptyList()
                    //_items.value = response.body()?.let { listOf(it) } ?: emptyList()
                    _purchases.value = response.body()?.data ?: emptyList()
                    Log.d("PurchasesViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    _error.value = "Error al cargar Compras: ${response.code()}"
                    Log.e("PurchasesViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                _error.value = "Error de conexion: ${e.message}"
                Log.e("PurchasesViewModel", "Excepción al llamar API: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _pdfResponse = MutableLiveData<ResponseBody?>()
    val pdfResponse: LiveData<ResponseBody?> get() = _pdfResponse

    fun obtenerPdf(token: String, fqdn: String, external_id: String) {
        Log.d("DocumentsViewModel", "Token recibido: $token")
        Log.d("DocumentsViewModel", "Subdominio usado: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService.downloadFile("Bearer $token", external_id)
                val response = apiService.downloadFile(
                    token = "Bearer $token",
                    model = "document",
                    type = "pdf",
                    externalId = external_id,
                    format = "ticket"
                )
                if (response.isSuccessful && response.body() != null) {
                    val pdfBody = response.body() // Aquí tienes el PDF como ResponseBody
                    _pdfResponse.value = pdfBody  // Notifica a la UI para mostrar o guardar el PDF
                } else {
                    Log.e("DocumentsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("DocumentsViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }
}