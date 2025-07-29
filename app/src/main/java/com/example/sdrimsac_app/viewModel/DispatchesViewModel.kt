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
import com.example.sdrimsac_app.models.Dispatches
import com.example.sdrimsac_app.ui.components.BasePagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody


class DispatchesViewModel : ViewModel() {
    private val _dispatches = MutableLiveData<List<Dispatches>>()
    val dispatches: LiveData<List<Dispatches>> get() = _dispatches
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

//    fun RecordDispatches(token: String, fqdn: String) {
//        Log.d("DispatchesViewModel", "Token recibido: $token")
//        Log.d("DispachestViewModel", "Subdominio usado: $fqdn")
//        _isLoading.value = true
//        _error.value = null
//        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
//        viewModelScope.launch {
//            try {
//                val response = apiService.getDispatches("Bearer $token")
//                if (response.isSuccessful) {
//                    //_items.value = response.body()?.data ?: emptyList()
//                    //_items.value = response.body() ?: emptyList()
//                    //_items.value = response.body()?.let { listOf(it) } ?: emptyList()
//                    _dispatches.value = response.body()?.data ?: emptyList()
//                    Log.d("DocumentsViewModel", "Respuesta exitosa: ${response.body()}")
//                } else {
//                    _error.value = "Error al cargar notas de ventas: ${response.code()}"
//                    Log.e("DocumentsViewModel", "Error HTTP: ${response.code()} - ${response.errorBody()?.string()}")
//                }
//            } catch (e: Exception) {
//                _error.value = "Error de conexion: ${e.message}"
//                Log.e("DocumentsViewModel", "Excepción al llamar API: ${e.message}", e)
//            } finally {
//                _isLoading.value = false
//            }
//        }
//    }

    fun RecordsDispatches(
        token: String,
        fqdn: String,
        number: String? = null
    ): Flow<PagingData<Dispatches>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                BasePagingSource<Dispatches>(
                    fetchData = { page: Int, size: Int ->
                        val apiService = DynamicRetrofit.getInstance(fqdn).create(ApiService::class.java)
                        val response = apiService.getDispatchess(
                            token = "Bearer $token",
                            page = page,
                            number = number
                        )
                        response.body()?.data ?: emptyList<Dispatches>()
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
                val response = apiService.downloadFile(
                    token = "Bearer $token",
                    model = "dispatch",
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

    fun resetPdfState() {
        _pdfResponse.value = null
    }
}