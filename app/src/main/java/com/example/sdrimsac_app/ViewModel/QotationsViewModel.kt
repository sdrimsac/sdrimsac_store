package com.example.sdrimsac_app.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.Documents
import com.example.sdrimsac_app.models.Qotations
import kotlinx.coroutines.launch
import okhttp3.ResponseBody


class QotationsViewModel : ViewModel() {
    private val _qotations = MutableLiveData<List<Qotations>>()
    val qotations: LiveData<List<Qotations>> get() = _qotations

    fun RecordQotations(token: String, fqdn: String) {
        Log.d("QotationsViewModel", "Token recibido: $token")
        Log.d("QotationsViewModel", "Subdominio usado: $fqdn")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                val response = apiService.getQotations("Bearer $token")
                if (response.isSuccessful) {
                    //_items.value = response.body()?.data ?: emptyList()
                    //_items.value = response.body() ?: emptyList()
                    //_items.value = response.body()?.let { listOf(it) } ?: emptyList()
                    _qotations.value = response.body()?.data ?: emptyList()
                    Log.d("DocumentsViewModel", "Respuesta exitosa: ${response.body()}")
                } else {
                    Log.e("DocumentsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("DocumentsViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }

    private val _pdfResponse = MutableLiveData<ResponseBody?>()
    val pdfResponse: LiveData<ResponseBody?> get() = _pdfResponse

    fun obtenerPdf(token: String, fqdn: String, external_id: String) {
        Log.d("DocumentsViewModel", "Token recibido: $token")
        Log.d("DocumentsViewModel", "Subdominio usado: $fqdn")
        Log.d("PDF_REQUEST", "URL: $fqdn/quotations/download/$external_id/ticket")
        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
        viewModelScope.launch {
            try {
                //val response = apiService.downloadFile("Bearer $token", external_id)
                val response = apiService.downloadFileQo(
                    token = "Bearer $token",
                    externalId = external_id,
                    format = "ticket"
                )
                if (response.isSuccessful && response.body() != null) {
                    val pdfBody = response.body() // Aquí tienes el PDF como ResponseBody
                    _pdfResponse.value = pdfBody  // Notifica a la UI para mostrar o guardar el PDF
                } else {
                    Log.d("PDF_REQUEST", "URL: $fqdn")
                    Log.e("QotationsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("DocumentsViewModel", "Excepción al llamar API: ${e.message}", e)
            }
        }
    }

    fun resetPdfState() {
        _pdfResponse.value = null
    }
}