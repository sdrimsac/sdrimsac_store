package com.example.sdrimsac_app.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.sdrimsac_app.interfaces.ApiService
import com.example.sdrimsac_app.interfaces.DynamicRetrofit
import com.example.sdrimsac_app.models.SaleNotes
import com.example.sdrimsac_app.ui.components.BasePagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

class SaleNoteViewModel : ViewModel() {
    private val _salenotes = MutableLiveData<List<SaleNotes>>()
    val saleNotes: LiveData<List<SaleNotes>> get() = _salenotes
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

//    fun RecordSaleNotes(token: String, fqdn: String) {
//        Log.d("SalenoteViewModel", "Token recibido: $token")
//        Log.d("SalenoteViewModel", "Subdominio usado: $fqdn")
//        _isLoading.value = true
//        _error.value = null
//        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
//        viewModelScope.launch {
//            try {
//                val response = apiService.getSaleNotes("Bearer $token")
//                if (response.isSuccessful) {
//                    _salenotes.value = response.body()?.data ?: emptyList()
//                    Log.d("SalenoteViewModel", "Respuesta exitosa: ${response.body()}")
//                } else {
//                    _error.value = "Error al cargar notas de ventas: ${response.code()}"
//                    Log.e("SalenoteViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                _error.value = "Error de conexion: ${e.message}"
//                Log.e("DocumentsViewModel", "Excepción al llamar API: ${e.message}", e)
//            } finally {
//                _isLoading.value = false
//            }
//        }
//    }

    fun RecordsSaleNotes(
        token: String,
        fqdn: String,
        stateTypeId: String? = null,
        number: String? = null
    ): Flow<PagingData<SaleNotes>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                BasePagingSource<SaleNotes>(
                    fetchData = { page: Int, size: Int ->
                        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                        val response = apiService.getSaleNotess(
                            token = "Bearer $token",
                            page = page,
                            stateTypeId = stateTypeId,
                            number = number
                        )
                        response.body()?.data ?: emptyList<SaleNotes>()
                    },
                    onLoadingChanged = { isLoading -> _isLoading.postValue(isLoading) },
                    onError = { error -> _error.postValue(error) }
                )
            }
        ).flow.cachedIn(viewModelScope)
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
                val response = apiService.downloadFileSN(
                    token = "Bearer $token",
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

    fun resetPdfState() {
        _pdfResponse.value = null
    }
}